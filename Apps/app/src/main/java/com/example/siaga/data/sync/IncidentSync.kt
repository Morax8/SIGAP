package com.example.siaga.data.sync

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.siaga.data.IncidentRepository
import java.util.concurrent.TimeUnit

/**
 * Penjadwal sinkron riwayat laporan.
 *
 * Semua pekerjaan butuh internet ([NetworkType.CONNECTED]). Saat offline,
 * WorkManager menahannya dan otomatis menjalankannya begitu internet kembali,
 * bahkan kalau app sudah ditutup.
 */
object IncidentSync {

    private const val NOW = "incident-sync"
    private const val PERIODIC = "incident-sync-periodic"

    private val online = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    /** Sinkron secepatnya (dipanggil setiap ada perubahan di HP). */
    fun request(context: Context) {
        val work = OneTimeWorkRequestBuilder<IncidentSyncWorker>()
            .setConstraints(online)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()
        // REPLACE: perubahan baru langsung dicoba tanpa menunggu jeda retry
        // sebelumnya. Aman karena pengiriman ke server bersifat upsert per ID.
        WorkManager.getInstance(context).enqueueUniqueWork(NOW, ExistingWorkPolicy.REPLACE, work)
    }

    /** Cadangan: ambil perubahan dari server tiap ±15 menit selama ada internet. */
    fun schedulePeriodic(context: Context) {
        val work = PeriodicWorkRequestBuilder<IncidentSyncWorker>(15, TimeUnit.MINUTES)
            .setConstraints(online)
            .build()
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(PERIODIC, ExistingPeriodicWorkPolicy.KEEP, work)
    }

    fun cancelAll(context: Context) {
        WorkManager.getInstance(context).cancelAllWork()
    }
}

/** Menjalankan [IncidentRepository.sync]; minta dicoba lagi kalau jaringan/server bermasalah. */
class IncidentSyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result =
        if (IncidentRepository.get(applicationContext).sync()) Result.success() else Result.retry()
}
