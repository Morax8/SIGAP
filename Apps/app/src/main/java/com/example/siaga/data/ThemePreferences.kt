package com.example.siaga.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Pilihan tampilan app. Default GELAP, sama seperti sebelum ada pilihan ini. */
enum class ThemeMode(val label: String, val description: String) {
    DARK("Gelap", "Nyaman malam hari dan hemat baterai di layar AMOLED"),
    LIGHT("Terang", "Lebih mudah dibaca di bawah sinar matahari"),
    SYSTEM("Ikuti sistem", "Mengikuti mode gelap/terang di pengaturan HP"),
}

/**
 * Menyimpan pilihan tampilan. Tidak dienkripsi karena bukan data pribadi.
 * Ikut terhapus oleh "Hapus semua data saya" (kembali ke Gelap).
 */
class ThemePreferences(private val context: Context) {

    private val key = stringPreferencesKey("theme_mode")

    val mode: Flow<ThemeMode> = context.siagaDataStore.data.map { prefs ->
        prefs[key]?.let { saved -> ThemeMode.entries.firstOrNull { it.name == saved } } ?: ThemeMode.DARK
    }

    suspend fun setMode(mode: ThemeMode) {
        context.siagaDataStore.edit { it[key] = mode.name }
    }
}
