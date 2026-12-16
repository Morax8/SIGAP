package com.example.siaga.ui.chat

import com.example.siaga.data.model.EmergencyState
import com.example.siaga.data.model.Hospital
import java.util.UUID

/** Status koneksi socket untuk indikator di top bar. */
enum class ConnectionStatus { CONNECTING, CONNECTED, DISCONNECTED }

enum class Sender { USER, AI, SYSTEM }

/** Satu bubble di layar chat darurat. */
data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val sender: Sender,
    val text: String,
    val state: EmergencyState? = null,
    val hospital: Hospital? = null,
    val isError: Boolean = false,
)

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isAnalyzing: Boolean = false,
    val connectionStatus: ConnectionStatus = ConnectionStatus.CONNECTING,
    /** true selama tombol mikrofon ditahan dan SpeechRecognizer aktif. */
    val isListening: Boolean = false,
    /** Transkrip sementara (partial result STT) saat user masih berbicara. */
    val partialTranscript: String? = null,
    /**
     * Sisa detik sebelum laporan otomatis dikirim setelah benturan terdeteksi.
     * null = tidak ada benturan yang sedang dihitung mundur.
     */
    val crashCountdown: Int? = null,
    /**
     * Nama lokasi terakhir yang berhasil diambil (kelurahan/kecamatan dari
     * geocoder HP), untuk chip lokasi di top bar. null = lokasi belum diambil.
     */
    val locationLabel: String? = null,
    /**
     * Laporan untuk diri sendiri (default) atau orang lain. Menentukan apakah
     * profil medis ikut dikirim dan apakah tombol "Kabari keluarga" muncul.
     */
    val forSelf: Boolean = true,
    /**
     * Untuk siapa laporan TERAKHIR yang terkirim. Kartu jawaban & "Kabari
     * keluarga" mengikuti ini, bukan posisi tombol sekarang, supaya mengganti
     * pilihan setelah melapor tidak mengubah arti jawaban yang sudah ada.
     */
    val lastReportForSelf: Boolean = true,
    /** Ringkasan profil medis pemilik HP; null kalau belum diisi. */
    val medicalSummary: String? = null,
    /** Koordinat terakhir, untuk tautan peta di pesan "Kabari keluarga". */
    val lastLatitude: Double? = null,
    val lastLongitude: Double? = null,
)

/** Efek satu-kali yang harus dieksekusi oleh layer UI (butuh Context/Activity). */
sealed interface ChatEffect {
    /** Minta permission lokasi lalu ambil GPS (respon event "ask-location"). */
    data object RequestLocation : ChatEffect

    /** Telepon nomor RS (respon action DIAL_EMERGENCY). */
    data class PlaceCall(val phoneNumber: String) : ChatEffect
}
