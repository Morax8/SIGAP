package com.example.siaga.data

import com.example.siaga.data.model.EmergencyState

/** Status penanganan yang diisi user setelah kejadian (bagian UPDATE dari CRUD). */
enum class FollowUpStatus(val label: String) {
    ONGOING("Berlangsung"),
    RESOLVED("Selesai"),
}

/** Posisi satu laporan terhadap server. */
enum class SyncState {
    /** Sama dengan yang ada di server. */
    SYNCED,
    /** Ada perubahan di HP yang menunggu dikirim (mis. dibuat/diubah saat offline). */
    PENDING,
    /** Ditolak server; tidak dikirim ulang otomatis. */
    FAILED,
}

/** Satu laporan darurat, seperti yang dibaca UI dari database HP. */
data class Incident(
    val id: String,
    val timestamp: Long,
    val report: String,
    val instruction: String? = null,
    val state: EmergencyState? = null,
    val hospitalName: String? = null,
    val hospitalPhone: String? = null,
    val note: String? = null,
    val status: FollowUpStatus = FollowUpStatus.ONGOING,
    val updatedAt: Long = timestamp,
    val syncState: SyncState = SyncState.SYNCED,
)

/** Ringkasan sinkron untuk baris status di Riwayat. */
data class SyncSummary(val pending: Int, val failed: Int)
