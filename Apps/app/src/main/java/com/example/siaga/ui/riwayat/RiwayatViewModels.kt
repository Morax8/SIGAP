package com.example.siaga.ui.riwayat

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.siaga.data.FollowUpStatus
import com.example.siaga.data.Incident
import com.example.siaga.data.IncidentRepository
import com.example.siaga.data.sync.IncidentSync
import com.example.siaga.data.sync.networkAvailable
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Baris status sinkron di atas daftar Riwayat. */
data class SyncStatus(val online: Boolean, val pending: Int, val failed: Int)

/** Layar Riwayat: membaca Room (offline-first) dan memicu sinkron saat dibuka. */
class RiwayatViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = IncidentRepository.get(application)

    /** null = masih memuat dari database. */
    val incidents: StateFlow<List<Incident>?> = repository.incidents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val syncStatus: StateFlow<SyncStatus> =
        combine(networkAvailable(application), repository.syncSummary) { online, summary ->
            SyncStatus(online, summary.pending, summary.failed)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SyncStatus(true, 0, 0))

    init {
        // Ambil perubahan terbaru dari server (menunggu sendiri kalau offline).
        IncidentSync.request(application)
    }

    fun retryFailed() {
        viewModelScope.launch { repository.retryFailed() }
    }
}

sealed interface IncidentDetailState {
    data object Loading : IncidentDetailState
    data object Missing : IncidentDetailState
    data class Found(val incident: Incident) : IncidentDetailState
}

/** Detail satu laporan: READ, UPDATE (catatan & status), DELETE. */
class IncidentDetailViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle,
) : AndroidViewModel(application) {

    private val repository = IncidentRepository.get(application)
    private val incidentId: String = savedStateHandle[ARG_INCIDENT_ID] ?: ""

    val state: StateFlow<IncidentDetailState> = repository.incident(incidentId)
        .map { incident -> incident?.let { IncidentDetailState.Found(it) } ?: IncidentDetailState.Missing }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), IncidentDetailState.Loading)

    fun saveFollowUp(note: String, status: FollowUpStatus) {
        viewModelScope.launch { repository.updateFollowUp(incidentId, note, status) }
    }

    fun delete(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.delete(incidentId)
            onDone()
        }
    }
}
