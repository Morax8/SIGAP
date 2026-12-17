package com.example.siaga.ui.riwayat

import com.example.siaga.ui.components.SiagaTextField
import com.example.siaga.ui.components.SiagaChoiceChip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import com.example.siaga.ui.theme.SiagaAmber
import com.example.siaga.data.FollowUpStatus
import androidx.lifecycle.viewmodel.compose.viewModel
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.siaga.R
import com.example.siaga.data.Incident
import com.example.siaga.data.model.EmergencyState
import com.example.siaga.ui.components.SiagaBackdrop
import com.example.siaga.ui.components.SiagaButton
import com.example.siaga.ui.components.SiagaButtonStyle
import com.example.siaga.ui.components.SiagaCard
import com.example.siaga.ui.components.SiagaEmptyState
import com.example.siaga.ui.components.SiagaOverline
import com.example.siaga.ui.components.SiagaPageHeader
import com.example.siaga.ui.components.SiagaStatusPill
import com.example.siaga.ui.theme.SiagaOutline
import com.example.siaga.ui.theme.SiagaRed
import com.example.siaga.ui.theme.SiagaRedContainer
import com.example.siaga.ui.theme.SiagaRedText
import com.example.siaga.ui.theme.SiagaSpace
import com.example.siaga.ui.theme.SiagaSurface
import com.example.siaga.ui.theme.SiagaTeal
import com.example.siaga.ui.theme.SiagaTextPrimary
import com.example.siaga.ui.theme.SiagaTextSecondary
import com.example.siaga.ui.theme.SiagaTextTertiary
import java.util.Date

/** Route layar Detail; {incidentId} diisi id laporan yang dikirim RiwayatScreen. */
const val ROUTE_INCIDENT_DETAIL = "incident_detail/{incidentId}"

/** Nama argument navigasi untuk id laporan. */
const val ARG_INCIDENT_ID = "incidentId"

/**
 * Detail satu laporan darurat, dibuka dari RiwayatScreen.
 *
 * Dibaca dari database HP (Room). Di sini user bisa mengubah catatan tindak
 * lanjut & status penanganan (UPDATE) dan menghapus laporan (DELETE); dua-duanya
 * langsung berlaku di HP dan dikirim ke server saat ada internet.
 */
@Composable
fun IncidentDetailScreen(
    incidentId: String,
    onBack: () -> Unit,
) {
    val viewModel: IncidentDetailViewModel = viewModel()
    val state by viewModel.state.collectAsState()
    val incident = (state as? IncidentDetailState.Found)?.incident

    var editing by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

    SiagaBackdrop(glow = SiagaTeal.copy(alpha = 0.4f), glowCenterY = 0.1f) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            SiagaPageHeader(
                title = "Detail laporan",
                subtitle = incident?.let { remember(it.timestamp) { incidentDateFormat().format(Date(it.timestamp)) } },
                onBack = onBack,
            )

            Spacer(Modifier.height(SiagaSpace.m))

            when (state) {
                is IncidentDetailState.Found -> Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(start = SiagaSpace.page, end = SiagaSpace.page, bottom = SiagaSpace.l),
                    verticalArrangement = Arrangement.spacedBy(SiagaSpace.s),
                ) {
                    val found = (state as IncidentDetailState.Found).incident
                    IncidentDetailContent(found)
                    FollowUpCard(found, onEdit = { editing = true })
                    SiagaButton(
                        text = "Hapus laporan",
                        onClick = { confirmDelete = true },
                        style = SiagaButtonStyle.Quiet,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                IncidentDetailState.Loading -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = SiagaTextSecondary, strokeWidth = 2.dp)
                }

                IncidentDetailState.Missing -> SiagaEmptyState(
                    title = "Laporan tidak ditemukan",
                    message = "Laporan ini mungkin sudah dihapus.",
                    actionLabel = "Kembali ke Riwayat",
                    onAction = onBack,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                )
            }
        }
    }

    if (editing && incident != null) {
        FollowUpSheet(
            incident = incident,
            onDismiss = { editing = false },
            onSave = { note, status ->
                viewModel.saveFollowUp(note, status)
                editing = false
            },
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            containerColor = SiagaSurface,
            title = { Text("Hapus laporan ini?") },
            text = {
                Text(
                    "Laporan, instruksi, dan catatannya dihapus dari HP dan server. " +
                        "Kalau sedang offline, server ikut dihapus begitu ada internet. Tidak bisa dibatalkan.",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    viewModel.delete(onDone = onBack)
                }) { Text("Hapus", color = SiagaRedText) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Batal") } },
        )
    }
}

/** Catatan tindak lanjut & status penanganan, plus status sinkron laporan ini. */
@Composable
private fun FollowUpCard(incident: Incident, onEdit: () -> Unit) {
    SiagaCard {
        SiagaOverline("Tindak lanjut", SiagaTextTertiary)
        Spacer(Modifier.height(SiagaSpace.xs))
        SiagaStatusPill(
            label = incident.status.label,
            dotColor = if (incident.status == FollowUpStatus.RESOLVED) SiagaTeal else SiagaAmber,
        )
        Spacer(Modifier.height(SiagaSpace.s))
        Text(
            text = incident.note ?: "Belum ada catatan. Misalnya: sudah dibawa ke RS, kondisi stabil",
            style = MaterialTheme.typography.bodyLarge,
            color = if (incident.note != null) SiagaTextPrimary else SiagaTextTertiary,
        )
        Spacer(Modifier.height(SiagaSpace.s))
        SyncBadge(incident.syncState)
        Spacer(Modifier.height(SiagaSpace.s))
        SiagaButton(
            text = "Ubah catatan & status",
            onClick = onEdit,
            style = SiagaButtonStyle.Secondary,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FollowUpSheet(
    incident: Incident,
    onDismiss: () -> Unit,
    onSave: (String, FollowUpStatus) -> Unit,
) {
    var note by rememberSaveable { mutableStateOf(incident.note.orEmpty()) }
    var status by rememberSaveable { mutableStateOf(incident.status) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SiagaSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = SiagaSpace.page)
                .padding(bottom = SiagaSpace.l),
            verticalArrangement = Arrangement.spacedBy(SiagaSpace.s),
        ) {
            Text("Tindak lanjut", style = MaterialTheme.typography.headlineSmall, color = SiagaTextPrimary)

            Text("Status penanganan", style = MaterialTheme.typography.labelLarge, color = SiagaTextSecondary)
            Row(
                horizontalArrangement = Arrangement.spacedBy(SiagaSpace.xs),
                modifier = Modifier.selectableGroup(),
            ) {
                FollowUpStatus.entries.forEach { option ->
                    SiagaChoiceChip(option.label, selected = status == option, enabled = true) { status = option }
                }
            }

            SiagaTextField(
                value = note,
                onValueChange = { if (it.length <= NOTE_MAX) note = it },
                label = "Catatan",
                placeholder = "Mis. sudah dibawa ke RS, kondisi stabil",
                supportingText = "Tersimpan di HP, dikirim ke server saat ada internet",
                singleLine = false,
                minLines = 3,
                imeAction = ImeAction.Default,
            )

            SiagaButton(
                text = "Simpan",
                onClick = { onSave(note, status) },
                modifier = Modifier.fillMaxWidth(),
            )
            SiagaButton(
                text = "Batal",
                onClick = onDismiss,
                style = SiagaButtonStyle.Quiet,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

private const val NOTE_MAX = 1000

@Composable
private fun IncidentDetailContent(incident: Incident) {
    val context = LocalContext.current
    val critical = incident.state == EmergencyState.CRITICAL

    when (incident.state) {
        EmergencyState.CRITICAL -> SiagaStatusPill("Kondisi kritis", SiagaRedText)
        EmergencyState.ASKING -> SiagaStatusPill("Instruksi diberikan", SiagaTeal)
        null -> SiagaStatusPill("Belum ada jawaban", SiagaTextTertiary)
    }

    SiagaCard {
        SiagaOverline("Laporanmu", SiagaTextTertiary)
        Spacer(Modifier.height(SiagaSpace.xs))
        Text(incident.report, style = MaterialTheme.typography.bodyLarge, color = SiagaTextPrimary)
    }

    incident.instruction?.let { instruction ->
        SiagaCard(
            containerColor = if (critical) SiagaRedContainer else SiagaSurface,
            borderColor = if (critical) SiagaRed else SiagaOutline,
        ) {
            SiagaOverline("Instruksi", if (critical) SiagaRedText else SiagaTeal)
            Spacer(Modifier.height(SiagaSpace.xs))
            Text(instruction, style = MaterialTheme.typography.bodyLarge, color = SiagaTextPrimary)
        }
    }

    incident.hospitalName?.let { name ->
        SiagaCard {
            SiagaOverline("Rumah sakit rujukan", SiagaTextTertiary)
            Spacer(Modifier.height(SiagaSpace.xs))
            Text(name, style = MaterialTheme.typography.titleMedium, color = SiagaTextPrimary)
            // Telepon lewat dialer (ACTION_DIAL): user tetap mengonfirmasi dulu.
            incident.hospitalPhone?.let { phone ->
                Spacer(Modifier.height(SiagaSpace.xxs))
                Text(phone, style = MaterialTheme.typography.bodySmall, color = SiagaTextSecondary)
                Spacer(Modifier.height(SiagaSpace.s))
                SiagaButton(
                    text = "Telepon rumah sakit",
                    onClick = {
                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", phone, null)))
                    },
                    style = SiagaButtonStyle.Secondary,
                    iconRes = R.drawable.ic_call,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
