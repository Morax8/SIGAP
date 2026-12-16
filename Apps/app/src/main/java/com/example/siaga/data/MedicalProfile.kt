package com.example.siaga.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.siaga.data.security.SecureBox
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

/**
 * Profil medis pemilik HP. Dipakai AI saat laporan "Untuk saya", dan
 * ditampilkan di kartu kondisi kritis supaya bisa dibacakan ke petugas RS.
 */
data class MedicalProfile(
    val conditions: Set<String> = emptySet(),
    val otherConditions: String = "",
    val allergies: String = "",
    val medications: String = "",
    val bloodType: String = "",
    val pregnant: Boolean = false,
    /** Persetujuan eksplisit: profil boleh dikirim ke AI saat melapor. */
    val shareWithAi: Boolean = false,
) {
    val isEmpty: Boolean
        get() = conditions.isEmpty() && otherConditions.isBlank() && allergies.isBlank() &&
            medications.isBlank() && bloodType.isBlank() && !pregnant

    /**
     * Ringkasan satu baris, tanpa nama/HP/alamat. Contoh:
     * "Penyakit bawaan: Asma, Diabetes. Alergi: penisilin. Golongan darah: O."
     */
    fun summary(): String = buildList {
        val allConditions = conditions.sortedBy { CONDITION_OPTIONS.indexOf(it) } +
            listOfNotNull(otherConditions.trim().takeIf { it.isNotEmpty() })
        if (allConditions.isNotEmpty()) add("Penyakit bawaan: ${allConditions.joinToString(", ")}")
        allergies.trim().takeIf { it.isNotEmpty() }?.let { add("Alergi: $it") }
        medications.trim().takeIf { it.isNotEmpty() }?.let { add("Obat rutin: $it") }
        bloodType.takeIf { it.isNotBlank() && it != BLOOD_UNKNOWN }?.let { add("Golongan darah: $it") }
        if (pregnant) add("Sedang hamil")
    }.joinToString(". ", postfix = if (isEmpty) "" else ".")

    companion object {
        /** Pilihan cepat: kondisi yang paling sering mengubah pertolongan pertama. */
        val CONDITION_OPTIONS = listOf(
            "Asma",
            "Diabetes",
            "Hipertensi",
            "Penyakit jantung",
            "Epilepsi / kejang",
            "Riwayat stroke",
            "Gangguan pembekuan darah",
            "Penyakit ginjal",
        )
        const val BLOOD_UNKNOWN = "Tidak tahu"
        val BLOOD_OPTIONS = listOf("A", "B", "AB", "O", BLOOD_UNKNOWN)
    }
}

/** Penyimpanan profil medis, terenkripsi dengan [SecureBox]. */
class MedicalProfilePreferences(private val context: Context) {

    private val key = stringPreferencesKey("medical_profile")

    val profile: Flow<MedicalProfile> =
        context.siagaDataStore.data.map { prefs -> parse(SecureBox.decrypt(prefs[key])) }

    suspend fun save(profile: MedicalProfile) {
        context.siagaDataStore.edit { it[key] = SecureBox.encrypt(serialize(profile)) }
    }

    private fun serialize(p: MedicalProfile): String = JSONObject().apply {
        put("conditions", JSONArray(p.conditions.toList()))
        put("otherConditions", p.otherConditions)
        put("allergies", p.allergies)
        put("medications", p.medications)
        put("bloodType", p.bloodType)
        put("pregnant", p.pregnant)
        put("shareWithAi", p.shareWithAi)
    }.toString()

    private fun parse(raw: String?): MedicalProfile {
        if (raw.isNullOrBlank()) return MedicalProfile()
        return try {
            val o = JSONObject(raw)
            val arr = o.optJSONArray("conditions") ?: JSONArray()
            MedicalProfile(
                conditions = (0 until arr.length()).map { arr.getString(it) }.toSet(),
                otherConditions = o.optString("otherConditions"),
                allergies = o.optString("allergies"),
                medications = o.optString("medications"),
                bloodType = o.optString("bloodType"),
                pregnant = o.optBoolean("pregnant"),
                shareWithAi = o.optBoolean("shareWithAi"),
            )
        } catch (_: Exception) {
            MedicalProfile()
        }
    }
}
