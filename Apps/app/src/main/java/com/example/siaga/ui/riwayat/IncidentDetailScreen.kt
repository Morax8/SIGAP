package com.example.siaga.ui.riwayat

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
import androidx.compose.runtime.LaunchedEffect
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
import com.example.siaga.data.IncidentHistory
import com.example.siaga.data.IncidentRepository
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
 * Datanya dicari dulu di riwayat lokal; kalau tidak ada (laporan dari HP lain
 * atau riwayat lokal sudah dibersihkan), dicari di server — daftar Riwayat
 * juga menampilkan data server, jadi detailnya harus bisa dibuka juga.
 */
@Composable
fun IncidentDetailScreen(
    incidentId: String,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val history = remember { IncidentHistory(context) }
    val localIncidents by remember { history.incidents }.collectAsState(initial = null)
    val localMatch = localIncidents?.firstOrNull { it.id == incidentId }

    var serverMatch by remember { mutableStateOf<Incident?>(null) }
    var serverChecked by remember { mutableStateOf(false) }
    val needServer = localIncidents != null && localMatch == null
    LaunchedEffect(needServer) {
        if (needServer && !serverChecked) {
            serverMatch = runCatching { IncidentRepository(context).fetch() }
                .getOrNull()
                ?.firstOrNull { it.id == incidentId }
            serverChecked = true
        }
    }
    val incident = localMatch ?: serverMatch
    val stillLoading = localIncidents == null || (needServer && !serverChecked)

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

            when {
                incident != null -> Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(start = SiagaSpace.page, end = SiagaSpace.page, bottom = SiagaSpace.l),
                    verticalArrangement = Arrangement.spacedBy(SiagaSpace.s),
                ) {
                    IncidentDetailContent(incident)
                }

                stillLoading -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = SiagaTeal, strokeWidth = 2.dp)
                }

                else -> SiagaEmptyState(
                    title = "Laporan tidak ditemukan",
                    message = "Laporan ini mungkin sudah dihapus dari HP dan server.",
                    actionLabel = "Kembali ke Riwayat",
                    onAction = onBack,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                )
            }
        }
    }
}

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
