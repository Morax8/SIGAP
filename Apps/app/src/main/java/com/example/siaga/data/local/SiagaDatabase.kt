package com.example.siaga.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/** Database lokal S!GAP. Saat ini hanya berisi riwayat laporan darurat. */
@Database(entities = [IncidentEntity::class], version = 1, exportSchema = false)
abstract class SiagaDatabase : RoomDatabase() {

    abstract fun incidentDao(): IncidentDao

    companion object {
        @Volatile private var instance: SiagaDatabase? = null

        fun get(context: Context): SiagaDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SiagaDatabase::class.java,
                    "siaga.db",
                ).build().also { instance = it }
            }
    }
}
