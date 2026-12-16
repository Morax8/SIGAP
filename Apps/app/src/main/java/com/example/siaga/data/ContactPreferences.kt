package com.example.siaga.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.siaga.data.security.SecureBox
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Data diri user untuk keperluan darurat, diisi lewat layar Data Diri. */
data class ContactData(
    val fullName: String,
    val phone: String,
    val email: String,
    val address: String,
)

/**
 * Menyimpan data diri user (nama, HP, email, alamat) di HP, terenkripsi
 * dengan [SecureBox]. Data lama yang masih teks biasa tetap terbaca dan
 * otomatis terenkripsi saat disimpan berikutnya.
 *
 * [contact] memancarkan null kalau belum pernah diisi, supaya layar bisa
 * membedakan "field kosong" dari "belum ada data tersimpan".
 */
class ContactPreferences(private val context: Context) {

    private val nameKey = stringPreferencesKey("contact_name")
    private val phoneKey = stringPreferencesKey("contact_phone")
    private val emailKey = stringPreferencesKey("contact_email")
    private val addressKey = stringPreferencesKey("contact_address")

    val contact: Flow<ContactData?> =
        context.siagaDataStore.data.map { prefs ->
            // Belum pernah disimpan (atau tidak bisa dibuka) kalau nama tidak ada.
            val name = SecureBox.decrypt(prefs[nameKey]) ?: return@map null
            ContactData(
                fullName = name,
                phone = SecureBox.decrypt(prefs[phoneKey]).orEmpty(),
                email = SecureBox.decrypt(prefs[emailKey]).orEmpty(),
                address = SecureBox.decrypt(prefs[addressKey]).orEmpty(),
            )
        }

    suspend fun save(data: ContactData) {
        context.siagaDataStore.edit { prefs ->
            prefs[nameKey] = SecureBox.encrypt(data.fullName)
            prefs[phoneKey] = SecureBox.encrypt(data.phone)
            prefs[emailKey] = SecureBox.encrypt(data.email)
            prefs[addressKey] = SecureBox.encrypt(data.address)
        }
    }
}
