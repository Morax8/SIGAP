package com.example.siaga.data

import android.content.Context
import android.content.Intent
import androidx.datastore.preferences.core.edit
import com.example.siaga.data.local.SiagaDatabase
import com.example.siaga.data.security.SecureBox
import com.example.siaga.data.sync.IncidentSync

/**
 * "Hapus semua data saya".
 *
 * Urutan penting: laporan di server dihapus dulu selagi token instalasi
 * masih ada (token adalah satu-satunya bukti kepemilikan). Setelah itu
 * semua data di HP dihapus dan kunci enkripsinya dimusnahkan, lalu app
 * dibuka ulang dari awal (onboarding).
 */
object DataWipe {

    /** Hapus laporan milik HP ini di server. false kalau gagal (mis. offline). */
    suspend fun deleteServerData(context: Context): Boolean =
        IncidentRepository.get(context).deleteAllRemote()

    /** Hapus semua data di HP lalu buka ulang app. Tidak kembali. */
    suspend fun wipeLocalAndRestart(context: Context) {
        IncidentSync.cancelAll(context)
        context.siagaDataStore.edit { it.clear() }
        SiagaDatabase.get(context).clearAllTables()
        SecureBox.destroyKey()

        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)
            ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        if (launch != null) context.startActivity(launch)
        // Proses baru memastikan ViewModel, socket, dan cache di memori ikut bersih.
        Runtime.getRuntime().exit(0)
    }
}
