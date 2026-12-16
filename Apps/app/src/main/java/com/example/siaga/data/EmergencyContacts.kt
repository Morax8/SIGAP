package com.example.siaga.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.siaga.data.security.SecureBox
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/** Orang yang dikabari saat pemilik HP dalam keadaan darurat. */
data class EmergencyContact(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val relation: String,
    val phone: String,
)

/** Maksimal 3 kontak darurat, terenkripsi dengan [SecureBox]. */
class EmergencyContactsPreferences(private val context: Context) {

    private val key = stringPreferencesKey("emergency_contacts")

    val contacts: Flow<List<EmergencyContact>> =
        context.siagaDataStore.data.map { prefs -> parse(SecureBox.decrypt(prefs[key])) }

    suspend fun save(contacts: List<EmergencyContact>) {
        context.siagaDataStore.edit {
            it[key] = SecureBox.encrypt(serialize(contacts.take(MAX_CONTACTS)))
        }
    }

    private fun serialize(list: List<EmergencyContact>): String = JSONArray().apply {
        list.forEach {
            put(
                JSONObject().apply {
                    put("id", it.id)
                    put("name", it.name)
                    put("relation", it.relation)
                    put("phone", it.phone)
                }
            )
        }
    }.toString()

    private fun parse(raw: String?): List<EmergencyContact> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                EmergencyContact(
                    id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
                    name = o.getString("name"),
                    relation = o.optString("relation"),
                    phone = o.getString("phone"),
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    companion object {
        const val MAX_CONTACTS = 3
    }
}
