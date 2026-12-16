package com.example.siaga.data.security

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.siaga.data.siagaDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.security.SecureRandom

/**
 * Identitas instalasi S!GAP, pengganti ANDROID_ID.
 *
 * Token acak 32 byte (64 karakter hex) dibuat sekali di HP, disimpan
 * terenkripsi, dan dikirim ke server sebagai `Authorization: Bearer`.
 * Server hanya menyimpan hash-nya, jadi riwayat laporan cuma bisa dibaca
 * oleh HP yang memegang token ini. Dibuat ulang setelah "Hapus semua data".
 */
object InstallToken {

    private val key = stringPreferencesKey("install_token")
    private val lock = Mutex()

    suspend fun get(context: Context): String = lock.withLock {
        val store = context.siagaDataStore
        val existing = SecureBox.decrypt(store.data.first()[key])
        if (existing != null && existing.length == 64) return existing

        val bytes = ByteArray(32).also { SecureRandom().nextBytes(it) }
        val token = bytes.joinToString("") { "%02x".format(it) }
        store.edit { it[key] = SecureBox.encrypt(token) }
        token
    }
}
