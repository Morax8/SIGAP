package com.example.siaga.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface IncidentDao {

    /** Laporan yang tampil di Riwayat, terbaru dulu. */
    @Query("SELECT * FROM incidents WHERE deleted = 0 ORDER BY created_at DESC")
    fun observeVisible(): Flow<List<IncidentEntity>>

    @Query("SELECT * FROM incidents WHERE id = :id AND deleted = 0")
    fun observe(id: String): Flow<IncidentEntity?>

    @Query("SELECT * FROM incidents WHERE id = :id")
    suspend fun get(id: String): IncidentEntity?

    @Query("SELECT * FROM incidents")
    suspend fun all(): List<IncidentEntity>

    /** Semua perubahan yang belum sampai ke server (termasuk hapus). */
    @Query("SELECT * FROM incidents WHERE sync_state != 'SYNCED' ORDER BY updated_at")
    suspend fun pending(): List<IncidentEntity>

    @Query("SELECT COUNT(*) FROM incidents WHERE sync_state = 'PENDING'")
    fun observePendingCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM incidents WHERE sync_state = 'FAILED'")
    fun observeFailedCount(): Flow<Int>

    @Upsert
    suspend fun upsert(entity: IncidentEntity)

    @Upsert
    suspend fun upsertAll(entities: List<IncidentEntity>)

    @Query("DELETE FROM incidents WHERE id = :id")
    suspend fun remove(id: String)

    @Query("DELETE FROM incidents")
    suspend fun clear()
}
