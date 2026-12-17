package com.example.siaga.ui.riwayat

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import com.example.siaga.ui.theme.SiagaAmber
import com.example.siaga.data.SyncState
import com.example.siaga.data.FollowUpStatus
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.siaga.R
import com.example.siaga.data.Incident
import com.example.siaga.data.model.EmergencyState
import com.example.siaga.ui.components.SiagaBackdrop
import com.example.siaga.ui.components.SiagaButton
import com.example.siaga.ui.components.SiagaButtonStyle
import com.example.siaga.ui.components.SiagaCard
import com.example.siaga.ui.components.SiagaEmptyState
import com.example.siaga.ui.components.SiagaPageHeader
import com.example.siaga.ui.components.SiagaStatusPill
import com.example.siaga.ui.theme.SiagaRedText
import com.example.siaga.ui.theme.SiagaSpace
import com.example.siaga.ui.theme.SiagaTeal
import com.example.siaga.ui.theme.SiagaTextPrimary
import com.example.siaga.ui.theme.SiagaTextSecondary
import com.example.siaga.ui.theme.SiagaTextTertiary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Format tanggal yang sama untuk daftar dan detail. */
internal fun incidentDateFormat() = SimpleDateFormat("EEEE, d MMM yyyy • HH:mm", Locale("id", "ID"))

/**
 * Halaman Riwayat: laporan darurat yang pernah dikirim. Dibaca dari database
 * HP (Room), jadi tetap tampil saat offline; perubahan dikirim ke server oleh
 * WorkManager dan statusnya terlihat di baris sinkron.
 *
 * @param onIncidentClick dipanggil dengan id laporan saat kartu ditekan.
 */
@Composable
fun RiwayatScreen(
    bottomBar: @Composable () -> Unit,
    onIncidentClick: (String) -> Unit,
) {
    val viewModel: RiwayatViewModel = viewModel()
    val loaded by viewModel.incidents.collectAsState()
    val syncStatus by viewModel.syncStatus.collectAsState()
    val incidents = loaded.orEmpty()

    SiagaBackdrop(glow = SiagaTeal.copy(alpha = 0.4f), glowCenterY = 0.1f) {
        Column(Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .statusBarsPadding(),
            ) {
                SiagaPageHeader(
                    title = "Riwayat",
                    subtitle = "Laporan darurat yang pernah kamu kirim",
                )

                SyncStatusRow(
                    status = syncStatus,
                    onRetry = viewModel::retryFailed,
                    modifier = Modifier.padding(horizontal = SiagaSpace.page),
                )

                Spacer(Modifier.height(SiagaSpace.s))

                if (loaded == null) {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = SiagaTextSecondary, strokeWidth = 2.dp)
                    }
                } else if (incidents.isEmpty()) {
                    SiagaEmptyState(
                        title = "Belum ada laporan",
                        message = "Setiap laporan darurat yang kamu kirim akan tersimpan di sini, " +
                            "lengkap dengan instruksi dan rumah sakit rujukannya.",
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(start = SiagaSpace.page, end = SiagaSpace.page, bottom = SiagaSpace.m),
                        verticalArrangement = Arrangement.spacedBy(SiagaSpace.s),
                    ) {
                        items(incidents, key = { it.id }) { incident ->
                            IncidentCard(incident, onClick = { onIncidentClick(incident.id) })
                        }
                    }
                }
            }

            bottomBar()
        }
    }
}

@Composable
private fun IncidentCard(incident: Incident, onClick: () -> Unit) {
    val formatter = remember { incidentDateFormat() }

    SiagaCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = formatter.format(Date(incident.timestamp)),
                style = MaterialTheme.typography.labelMedium,
                color = SiagaTextTertiary,
                modifier = Modifier.weight(1f),
            )
            if (incident.status == FollowUpStatus.RESOLVED) {
                SiagaStatusPill(label = "Selesai", dotColor = SiagaTeal)
                Spacer(Modifier.width(SiagaSpace.xxs))
            }
            if (incident.state == EmergencyState.CRITICAL) {
                SiagaStatusPill(label = "Kritis", dotColor = SiagaRedText)
            }
            Spacer(Modifier.width(SiagaSpace.xxs))
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = SiagaTextTertiary,
                modifier = Modifier.size(20.dp),
            )
        }

        Spacer(Modifier.height(SiagaSpace.xs))

        Text(
            text = incident.report,
            style = MaterialTheme.typography.titleMedium,
            color = SiagaTextPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        incident.instruction?.let { instruction ->
            Spacer(Modifier.height(SiagaSpace.xxs))
            Text(
                text = instruction,
                style = MaterialTheme.typography.bodySmall,
                color = SiagaTextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }

        incident.hospitalName?.let { name ->
            Spacer(Modifier.height(SiagaSpace.xs))
            Text(
                text = "Dirujuk ke $name",
                style = MaterialTheme.typography.labelMedium,
                color = SiagaTeal,
            )
        }

        incident.note?.let { note ->
            Spacer(Modifier.height(SiagaSpace.xs))
            Text(
                text = "Catatan: $note",
                style = MaterialTheme.typography.bodySmall,
                color = SiagaTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (incident.syncState != SyncState.SYNCED) {
            Spacer(Modifier.height(SiagaSpace.xs))
            SyncBadge(incident.syncState)
        }
    }
}

/** Titik + teks kecil untuk laporan yang belum sama dengan server. */
@Composable
internal fun SyncBadge(state: SyncState, modifier: Modifier = Modifier) {
    val (label, color) = when (state) {
        SyncState.PENDING -> "Menunggu sinkron" to SiagaAmber
        SyncState.FAILED -> "Gagal dikirim ke server" to SiagaRedText
        SyncState.SYNCED -> "Tersinkron" to SiagaTeal
    }
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        Box(Modifier.size(8.dp).background(color, CircleShape))
        Spacer(Modifier.width(SiagaSpace.xs))
        Text(label, style = MaterialTheme.typography.labelMedium, color = SiagaTextSecondary)
    }
}

/**
 * Status sinkron seluruh riwayat: online/offline dan jumlah perubahan yang
 * menunggu. Laporan yang ditolak server bisa dicoba lagi dari sini.
 */
@Composable
private fun SyncStatusRow(status: SyncStatus, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val (label, color) = when {
        !status.online && status.pending > 0 -> "Offline · ${status.pending} perubahan menunggu" to SiagaAmber
        !status.online -> "Offline · menampilkan data di HP" to SiagaTextTertiary
        status.pending > 0 -> "Mengirim ${status.pending} perubahan…" to SiagaAmber
        else -> "Semua laporan tersinkron" to SiagaTeal
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SiagaSpace.xs),
        modifier = modifier.fillMaxWidth(),
    ) {
        SiagaStatusPill(label = label, dotColor = color)
        if (status.failed > 0) {
            SiagaStatusPill(
                label = "${status.failed} gagal · Coba lagi",
                dotColor = SiagaRedText,
                onClick = onRetry,
            )
        }
    }
}
