package com.example.siaga.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Satu laporan darurat di database HP (Room). Room adalah satu-satunya sumber
 * data layar Riwayat: UI hanya membaca tabel ini, server disamakan belakangan
 * oleh [com.example.siaga.data.sync.IncidentSyncWorker].
 *
 * Teks yang sensitif (laporan, instruksi, catatan) disimpan terenkripsi
 * dengan [com.example.siaga.data.security.SecureBox]; kolom lain dibutuhkan
 * untuk query (urutan, status sinkron) jadi disimpan biasa.
 */
@Entity(tableName = "incidents")
data class IncidentEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    /** Waktu perubahan terakhir di HP; dipakai aturan "yang paling baru menang". */
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "report_enc") val reportEnc: String,
    @ColumnInfo(name = "instruction_enc") val instructionEnc: String? = null,
    val state: String? = null,
    @ColumnInfo(name = "note_enc") val noteEnc: String? = null,
    /** ONGOING atau RESOLVED. */
    val status: String = STATUS_ONGOING,
    @ColumnInfo(name = "hospital_name") val hospitalName: String? = null,
    @ColumnInfo(name = "hospital_phone") val hospitalPhone: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    /** SYNCED, PENDING, atau FAILED. */
    @ColumnInfo(name = "sync_state") val syncState: String = SYNC_PENDING,
    /** Sudah pernah tersimpan di server: perubahan berikutnya dikirim sebagai PATCH. */
    @ColumnInfo(name = "on_server") val onServer: Boolean = false,
    /** Dihapus user tapi server belum konfirmasi (tombstone). Tidak tampil di UI. */
    val deleted: Boolean = false,
) {
    companion object {
        const val STATUS_ONGOING = "ONGOING"
        const val STATUS_RESOLVED = "RESOLVED"

        const val SYNC_SYNCED = "SYNCED"
        const val SYNC_PENDING = "PENDING"
        const val SYNC_FAILED = "FAILED"
    }
}
