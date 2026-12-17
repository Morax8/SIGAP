package com.example.siaga.data.remote

import android.content.Context
import com.example.siaga.data.ServerConfig
import com.example.siaga.data.security.InstallToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Satu laporan seperti yang tersimpan di server (Supabase). */
data class ServerIncident(
    val id: String,
    val createdAt: Long,
    val updatedAt: Long,
    val report: String,
    val instruction: String?,
    val state: String?,
    val note: String?,
    val status: String,
    val hospitalName: String?,
    val hospitalPhone: String?,
    val latitude: Double?,
    val longitude: Double?,
)

/** Hasil satu request ke server, selain gangguan jaringan (itu dilempar sebagai [IOException]). */
sealed interface ApiResult<out T> {
    data class Ok<T>(val value: T) : ApiResult<T>
    /** 404: laporannya tidak ada di server. */
    data object NotFound : ApiResult<Nothing>
    /** 4xx lain: data ditolak server, mengirim ulang tidak akan membantu. */
    data class Rejected(val code: Int) : ApiResult<Nothing>
}

/**
 * Sumber data remote untuk laporan darurat: CRUD ke `/api/incidents`.
 *
 * Gangguan jaringan dan error 5xx dilempar sebagai [IOException] supaya
 * WorkManager mencoba lagi nanti. Semua request membawa token instalasi.
 */
class IncidentApi(private val context: Context) {

    suspend fun create(incident: ServerIncident): ApiResult<ServerIncident> {
        val body = JSONObject().apply {
            put("clientId", incident.id)
            put("report", incident.report)
            put("instruction", incident.instruction ?: JSONObject.NULL)
            put("state", incident.state ?: JSONObject.NULL)
            put("note", incident.note ?: JSONObject.NULL)
            put("status", incident.status)
            put("createdAt", toIso(incident.createdAt))
            put("updatedAt", toIso(incident.updatedAt))
            put("hospitalName", incident.hospitalName ?: JSONObject.NULL)
            put("hospitalPhone", incident.hospitalPhone ?: JSONObject.NULL)
            put("latitude", incident.latitude ?: JSONObject.NULL)
            put("longitude", incident.longitude ?: JSONObject.NULL)
        }
        return request("POST", "/api/incidents", body) { parseIncident(it.getJSONObject("data")) }
    }

    /** UPDATE catatan & status. `applied = false` berarti data server lebih baru. */
    suspend fun update(
        id: String,
        note: String?,
        status: String,
        updatedAt: Long,
    ): ApiResult<Pair<Boolean, ServerIncident>> {
        val body = JSONObject().apply {
            put("note", note ?: JSONObject.NULL)
            put("status", status)
            put("updatedAt", toIso(updatedAt))
        }
        return request("PATCH", "/api/incidents/${encode(id)}", body) {
            it.optBoolean("applied", true) to parseIncident(it.getJSONObject("data"))
        }
    }

    suspend fun delete(id: String): ApiResult<Unit> =
        request("DELETE", "/api/incidents/${encode(id)}", null) { }

    suspend fun deleteAll(): ApiResult<Unit> =
        request("DELETE", "/api/incidents", null) { }

    suspend fun list(limit: Int): ApiResult<List<ServerIncident>> =
        request("GET", "/api/incidents?limit=$limit", null) { json ->
            val data = json.getJSONArray("data")
            (0 until data.length()).map { parseIncident(data.getJSONObject(it)) }
        }

    private suspend fun <T> request(
        method: String,
        path: String,
        body: JSONObject?,
        parse: (JSONObject) -> T,
    ): ApiResult<T> = withContext(Dispatchers.IO) {
        val auth = "Bearer ${InstallToken.get(context)}"
        val connection = (URL(ServerConfig.BASE_URL + path).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 10_000
            // Server gratis di Render bisa butuh ~1 menit untuk bangun.
            readTimeout = 60_000
            setRequestProperty("Authorization", auth)
            if (body != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }
        }
        try {
            if (body != null) {
                connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            }
            val code = connection.responseCode
            when {
                code in 200..299 -> {
                    val text = connection.inputStream.bufferedReader().use { it.readText() }
                    ApiResult.Ok(parse(if (text.isBlank()) JSONObject() else JSONObject(text)))
                }
                code == 404 -> ApiResult.NotFound
                code >= 500 || code == 408 || code == 429 -> throw IOException("HTTP $code")
                else -> ApiResult.Rejected(code)
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun parseIncident(o: JSONObject): ServerIncident = ServerIncident(
        id = o.getString("client_id"),
        createdAt = parseIso(o.optString("created_at")) ?: System.currentTimeMillis(),
        updatedAt = parseIso(o.optString("updated_at")) ?: 0L,
        report = o.getString("report"),
        instruction = o.optStringOrNull("instruction"),
        state = o.optStringOrNull("state"),
        note = o.optStringOrNull("note"),
        status = o.optStringOrNull("status") ?: "ONGOING",
        hospitalName = o.optStringOrNull("hospital_name"),
        hospitalPhone = o.optStringOrNull("hospital_phone"),
        latitude = if (o.isNull("latitude")) null else o.optDouble("latitude"),
        longitude = if (o.isNull("longitude")) null else o.optDouble("longitude"),
    )

    private fun JSONObject.optStringOrNull(key: String): String? =
        if (isNull(key)) null else optString(key).takeIf { it.isNotBlank() && it != "null" }

    private fun encode(value: String) = URLEncoder.encode(value, "UTF-8")

    companion object {
        private fun isoFormat(pattern: String) = SimpleDateFormat(pattern, Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }

        fun toIso(millis: Long): String = isoFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").format(Date(millis))

        fun parseIso(text: String?): Long? {
            if (text.isNullOrBlank() || text == "null") return null
            return listOf("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", "yyyy-MM-dd'T'HH:mm:ss'Z'")
                .firstNotNullOfOrNull { runCatching { isoFormat(it).parse(text)?.time }.getOrNull() }
        }
    }
}
