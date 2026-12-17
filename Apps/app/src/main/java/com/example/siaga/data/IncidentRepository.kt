package com.example.siaga.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.siaga.data.local.IncidentEntity
import com.example.siaga.data.local.SiagaDatabase
import com.example.siaga.data.model.EmergencyState
import com.example.siaga.data.remote.ApiResult
import com.example.siaga.data.remote.IncidentApi
import com.example.siaga.data.remote.ServerIncident
import com.example.siaga.data.security.SecureBox
import com.example.siaga.data.sync.IncidentSync
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONArray
import java.io.IOException

/**
 * Repository riwayat laporan darurat, offline-first.
 *
 * - Room ([SiagaDatabase]) adalah satu-satunya sumber data UI. Semua CRUD
 *   (buat, ubah catatan/status, hapus) langsung ditulis ke Room, jadi tetap
 *   jalan tanpa internet, lalu ditandai [SyncState.PENDING].
 * - [IncidentSync] menjadwalkan WorkManager yang memanggil [sync] begitu ada
 *   internet: kirim semua perubahan yang menunggu, lalu ambil data server.
 *
 * Strategi konflik dan duplikat:
 * - ID laporan dibuat di HP (UUID). POST ke server bersifat upsert per ID,
 *   jadi pengiriman ulang tidak membuat data dobel.
 * - Catatan & status: yang paling baru menang, berdasarkan [Incident.updatedAt]
 *   yang dicatat di HP saat user mengubahnya. Server menolak perubahan yang
 *   lebih lama dan mengembalikan versinya, yang lalu dipakai di HP.
 * - Hapus: baris ditandai `deleted` (tidak tampil), baru benar-benar dihapus
 *   setelah server mengonfirmasi.
 */
class IncidentRepository private constructor(private val context: Context) {

    private val dao = SiagaDatabase.get(context).incidentDao()
    private val api = IncidentApi(context)

    // ---------- READ ----------

    val incidents: Flow<List<Incident>> = flow {
        migrateLegacyHistory()
        emitAll(dao.observeVisible().map { list -> list.map { it.toIncident() } })
    }

    fun incident(id: String): Flow<Incident?> = flow {
        migrateLegacyHistory()
        emitAll(dao.observe(id).map { it?.toIncident() })
    }

    val syncSummary: Flow<SyncSummary> =
        combine(dao.observePendingCount(), dao.observeFailedCount()) { pending, failed ->
            SyncSummary(pending, failed)
        }

    // ---------- CREATE ----------

    /** Catat laporan begitu user mengirimnya, sebelum AI menjawab (bisa offline). */
    suspend fun startIncident(id: String, report: String, latitude: Double?, longitude: Double?) {
        val now = System.currentTimeMillis()
        dao.upsert(
            IncidentEntity(
                id = id,
                createdAt = now,
                updatedAt = now,
                reportEnc = SecureBox.encrypt(report),
                latitude = latitude,
                longitude = longitude,
            )
        )
        IncidentSync.request(context)
    }

    /** Lengkapi laporan dengan jawaban AI. Dikirim ulang ke server sebagai upsert. */
    suspend fun completeIncident(
        id: String,
        instruction: String,
        state: EmergencyState,
        hospitalName: String?,
        hospitalPhone: String?,
        latitude: Double?,
        longitude: Double?,
    ) {
        val current = dao.get(id) ?: return
        dao.upsert(
            current.copy(
                instructionEnc = SecureBox.encrypt(instruction),
                state = state.name,
                hospitalName = hospitalName,
                hospitalPhone = hospitalPhone,
                latitude = latitude ?: current.latitude,
                longitude = longitude ?: current.longitude,
                syncState = IncidentEntity.SYNC_PENDING,
                // Isi laporan berubah: kirim lagi lewat POST (upsert), bukan PATCH.
                onServer = false,
            )
        )
        IncidentSync.request(context)
    }

    // ---------- UPDATE ----------

    /** Ubah catatan tindak lanjut & status penanganan. */
    suspend fun updateFollowUp(id: String, note: String?, status: FollowUpStatus) {
        val current = dao.get(id) ?: return
        dao.upsert(
            current.copy(
                noteEnc = note?.trim()?.takeIf { it.isNotEmpty() }?.let(SecureBox::encrypt),
                status = status.name,
                updatedAt = maxOf(System.currentTimeMillis(), current.updatedAt + 1),
                syncState = IncidentEntity.SYNC_PENDING,
            )
        )
        IncidentSync.request(context)
    }

    // ---------- DELETE ----------

    suspend fun delete(id: String) {
        val current = dao.get(id) ?: return
        if (!current.onServer) {
            dao.remove(id)
        } else {
            dao.upsert(
                current.copy(
                    deleted = true,
                    updatedAt = System.currentTimeMillis(),
                    syncState = IncidentEntity.SYNC_PENDING,
                )
            )
            IncidentSync.request(context)
        }
    }

    /** Coba lagi laporan yang sempat ditolak server. */
    suspend fun retryFailed() {
        dao.pending()
            .filter { it.syncState == IncidentEntity.SYNC_FAILED }
            .forEach { dao.upsert(it.copy(syncState = IncidentEntity.SYNC_PENDING, onServer = false)) }
        IncidentSync.request(context)
    }

    /** "Hapus semua data saya": hapus di server. false kalau gagal (mis. offline). */
    suspend fun deleteAllRemote(): Boolean =
        runCatching { api.deleteAll() }.getOrNull() is ApiResult.Ok

    suspend fun clearLocal() = dao.clear()

    // ---------- SINKRON (dipanggil WorkManager) ----------

    /**
     * Kirim semua perubahan yang menunggu, lalu samakan dengan server.
     * @return false kalau ada gangguan jaringan/server dan perlu dicoba lagi.
     */
    suspend fun sync(): Boolean = syncLock.withLock {
        migrateLegacyHistory()
        try {
            for (entity in dao.pending()) {
                if (entity.syncState == IncidentEntity.SYNC_PENDING) push(entity)
            }
            pull()
            true
        } catch (_: IOException) {
            false
        }
    }

    private suspend fun push(entity: IncidentEntity) {
        when {
            entity.deleted -> when (val result = api.delete(entity.id)) {
                is ApiResult.Ok, ApiResult.NotFound -> dao.remove(entity.id)
                is ApiResult.Rejected -> markFailed(entity)
            }

            !entity.onServer -> when (val result = api.create(entity.toServer())) {
                is ApiResult.Ok -> markSynced(entity, result.value)
                ApiResult.NotFound, is ApiResult.Rejected -> markFailed(entity)
            }

            else -> {
                val note = SecureBox.decrypt(entity.noteEnc)
                when (val result = api.update(entity.id, note, entity.status, entity.updatedAt)) {
                    is ApiResult.Ok -> markSynced(entity, result.value.second)
                    // Hilang di server (mis. database diganti): buat ulang.
                    ApiResult.NotFound -> push(entity.copy(onServer = false))
                    is ApiResult.Rejected -> markFailed(entity)
                }
            }
        }
    }

    /** Ambil data server: laporan dari server yang belum ada di HP ikut masuk. */
    private suspend fun pull() {
        val rows = when (val result = api.list(PULL_LIMIT)) {
            is ApiResult.Ok -> result.value
            else -> return
        }
        val local = dao.all().associateBy { it.id }
        val updates = rows.mapNotNull { row ->
            val current = local[row.id]
            when {
                current == null -> row.toEntity()
                // Perubahan HP yang belum terkirim tidak ditimpa; dikirim di sinkron berikutnya.
                current.syncState != IncidentEntity.SYNC_SYNCED || current.deleted -> null
                row.updatedAt > current.updatedAt || current.instructionEnc == null && row.instruction != null ->
                    row.toEntity()
                else -> null
            }
        }
        if (updates.isNotEmpty()) dao.upsertAll(updates)

        // Daftar lengkap (di bawah batas): yang sudah tersinkron tapi tidak ada
        // lagi di server berarti dihapus dari perangkat/akses lain.
        if (rows.size < PULL_LIMIT) {
            val serverIds = rows.mapTo(HashSet()) { it.id }
            local.values
                .filter { it.onServer && it.syncState == IncidentEntity.SYNC_SYNCED && it.id !in serverIds }
                .forEach { dao.remove(it.id) }
        }
    }

    /**
     * Tandai tersinkron, kecuali user mengubahnya lagi selama request berjalan
     * (perubahan baru itu tetap PENDING dan dikirim berikutnya).
     */
    private suspend fun markSynced(sent: IncidentEntity, server: ServerIncident) {
        val latest = dao.get(sent.id) ?: return
        if (latest.updatedAt != sent.updatedAt || latest.instructionEnc != sent.instructionEnc || latest.deleted) {
            dao.upsert(latest.copy(onServer = true))
            return
        }
        // Server lebih baru (diubah dari tempat lain): versi server yang menang.
        val serverWins = server.updatedAt > sent.updatedAt
        dao.upsert(
            latest.copy(
                onServer = true,
                syncState = IncidentEntity.SYNC_SYNCED,
                noteEnc = if (serverWins) server.note?.let(SecureBox::encrypt) else latest.noteEnc,
                status = if (serverWins) server.status else latest.status,
                updatedAt = if (serverWins) server.updatedAt else latest.updatedAt,
            )
        )
    }

    private suspend fun markFailed(entity: IncidentEntity) {
        val latest = dao.get(entity.id) ?: return
        if (latest.updatedAt == entity.updatedAt) dao.upsert(latest.copy(syncState = IncidentEntity.SYNC_FAILED))
    }

    // ---------- Pindahan dari versi lama (riwayat di DataStore) ----------

    private suspend fun migrateLegacyHistory() {
        if (legacyMigrated) return
        migrationLock.withLock {
            if (legacyMigrated) return
            val key = stringPreferencesKey("incidents")
            val raw = SecureBox.decrypt(context.siagaDataStore.data.first()[key])
            if (!raw.isNullOrBlank()) {
                val entities = runCatching {
                    val array = JSONArray(raw)
                    (0 until array.length()).map { i ->
                        val o = array.getJSONObject(i)
                        val timestamp = o.getLong("timestamp")
                        IncidentEntity(
                            id = o.getString("id"),
                            createdAt = timestamp,
                            updatedAt = timestamp,
                            reportEnc = SecureBox.encrypt(o.getString("report")),
                            instructionEnc = o.optString("instruction").takeIf { it.isNotBlank() && it != "null" }
                                ?.let(SecureBox::encrypt),
                            state = o.optString("state").takeIf { it.isNotBlank() && it != "null" },
                            hospitalName = o.optString("hospitalName").takeIf { it.isNotBlank() && it != "null" },
                            hospitalPhone = o.optString("hospitalPhone").takeIf { it.isNotBlank() && it != "null" },
                            // Versi lama sudah mencoba mengirim; upsert memastikan ada di server.
                            syncState = IncidentEntity.SYNC_PENDING,
                        )
                    }
                }.getOrDefault(emptyList())
                val existing = dao.all().mapTo(HashSet()) { it.id }
                dao.upsertAll(entities.filter { it.id !in existing })
            }
            context.siagaDataStore.edit { it.remove(key) }
            legacyMigrated = true
        }
    }

    // ---------- Konversi ----------

    private fun IncidentEntity.toIncident() = Incident(
        id = id,
        timestamp = createdAt,
        report = SecureBox.decrypt(reportEnc).orEmpty(),
        instruction = SecureBox.decrypt(instructionEnc),
        state = state?.let { runCatching { EmergencyState.valueOf(it) }.getOrNull() },
        hospitalName = hospitalName,
        hospitalPhone = hospitalPhone,
        note = SecureBox.decrypt(noteEnc),
        status = runCatching { FollowUpStatus.valueOf(status) }.getOrDefault(FollowUpStatus.ONGOING),
        updatedAt = updatedAt,
        syncState = runCatching { SyncState.valueOf(syncState) }.getOrDefault(SyncState.PENDING),
    )

    private fun IncidentEntity.toServer() = ServerIncident(
        id = id,
        createdAt = createdAt,
        updatedAt = updatedAt,
        report = SecureBox.decrypt(reportEnc).orEmpty(),
        instruction = SecureBox.decrypt(instructionEnc),
        state = state,
        note = SecureBox.decrypt(noteEnc),
        status = status,
        hospitalName = hospitalName,
        hospitalPhone = hospitalPhone,
        latitude = latitude,
        longitude = longitude,
    )

    private fun ServerIncident.toEntity() = IncidentEntity(
        id = id,
        createdAt = createdAt,
        updatedAt = updatedAt,
        reportEnc = SecureBox.encrypt(report),
        instructionEnc = instruction?.let(SecureBox::encrypt),
        state = state,
        noteEnc = note?.let(SecureBox::encrypt),
        status = status,
        hospitalName = hospitalName,
        hospitalPhone = hospitalPhone,
        latitude = latitude,
        longitude = longitude,
        syncState = IncidentEntity.SYNC_SYNCED,
        onServer = true,
    )

    companion object {
        private const val PULL_LIMIT = 100
        private val syncLock = Mutex()
        private val migrationLock = Mutex()
        @Volatile private var legacyMigrated = false
        @Volatile private var instance: IncidentRepository? = null

        fun get(context: Context): IncidentRepository =
            instance ?: synchronized(this) {
                instance ?: IncidentRepository(context.applicationContext).also { instance = it }
            }
    }
}
