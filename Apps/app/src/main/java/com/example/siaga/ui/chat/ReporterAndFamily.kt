package com.example.siaga.ui.chat

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Surface
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.siaga.R
import com.example.siaga.data.EmergencyContact
import com.example.siaga.ui.components.SiagaButton
import com.example.siaga.ui.components.SiagaButtonStyle
import com.example.siaga.ui.components.SiagaCard
import com.example.siaga.ui.theme.MinTouchTarget
import com.example.siaga.ui.theme.SiagaOutline
import com.example.siaga.ui.theme.SiagaSpace
import com.example.siaga.ui.theme.SiagaSurface
import com.example.siaga.ui.theme.SiagaSurfaceHigh
import com.example.siaga.ui.theme.SiagaTeal
import com.example.siaga.ui.theme.SiagaTealContainer
import com.example.siaga.ui.theme.SiagaTextPrimary
import com.example.siaga.ui.theme.SiagaTextSecondary
import com.example.siaga.ui.theme.SiagaTextTertiary

/**
 * "Untuk saya / Orang lain". Default "Untuk saya". Menentukan apakah
 * profil medis ikut ke AI dan apakah "Kabari keluarga" muncul. Dikunci saat
 * merekam/menganalisis supaya konteks laporan tidak berubah di tengah jalan.
 */
@Composable
internal fun ReporterToggle(forSelf: Boolean, enabled: Boolean, onChange: (Boolean) -> Unit) {
    // Dua chip terpisah, warna netral. Teal sengaja tidak dipakai: teal berarti
    // status (terhubung/aktif), sedangkan ini cuma pilihan. Chip yang dipilih
    // dibedakan lewat isi, garis, DAN tebal teks, bukan warna saja.
    Row(
        horizontalArrangement = Arrangement.spacedBy(SiagaSpace.xs),
        modifier = Modifier.selectableGroup(),
    ) {
        ReporterChip("Untuk saya", selected = forSelf, enabled = enabled) { onChange(true) }
        ReporterChip("Orang lain", selected = !forSelf, enabled = enabled) { onChange(false) }
    }
}

@Composable
private fun ReporterChip(label: String, selected: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val textColor = when {
        selected -> SiagaTextPrimary
        enabled -> SiagaTextSecondary
        else -> SiagaTextTertiary
    }
    Surface(
        selected = selected,
        onClick = onClick,
        enabled = enabled,
        shape = MaterialTheme.shapes.small,
        color = if (selected) SiagaSurfaceHigh else Color.Transparent,
        border = BorderStroke(1.dp, if (selected) SiagaTextPrimary else SiagaOutline),
        modifier = Modifier
            // Tampak 40dp, area sentuh tetap 48dp.
            .minimumInteractiveComponentSize()
            .semantics { role = Role.RadioButton },
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .heightIn(min = 40.dp)
                .padding(horizontal = SiagaSpace.m),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                ),
                color = textColor,
                maxLines = 1,
            )
        }
    }
}

/**
 * Pesan untuk keluarga. Berisi laporan user, RS rujukan (kalau ada), dan
 * tautan peta. User tetap menekan Kirim sendiri di WhatsApp/SMS.
 */
internal fun familyMessage(
    report: String?,
    hospitalName: String?,
    latitude: Double?,
    longitude: Double?,
): String = buildString {
    append("Saya sedang dalam keadaan darurat")
    if (!report.isNullOrBlank()) append(": ").append(report.trim().trimEnd('.')) else append("")
    append(".")
    if (!hospitalName.isNullOrBlank()) append(" Saya sedang dihubungkan ke $hospitalName.")
    if (latitude != null && longitude != null) {
        append(" Lokasi saya: https://maps.google.com/?q=%.6f,%.6f".format(java.util.Locale.US, latitude, longitude))
    }
    append(" (dikirim lewat S!GAP)")
}

/**
 * Daftar kontak darurat dengan tombol WhatsApp, SMS, dan Telepon. Tidak
 * butuh izin SMS: pesan dibuka di aplikasi pesan, user yang menekan Kirim.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FamilyNotifySheet(
    contacts: List<EmergencyContact>,
    message: String,
    onAddContacts: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SiagaSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = SiagaSpace.page)
                .padding(bottom = SiagaSpace.l),
            verticalArrangement = Arrangement.spacedBy(SiagaSpace.s),
        ) {
            Text("Kabari keluarga", style = MaterialTheme.typography.headlineSmall, color = SiagaTextPrimary)
            if (contacts.isEmpty()) {
                Text(
                    "Belum ada kontak darurat. Tambahkan sampai 3 orang yang perlu dikabari saat kamu dalam bahaya.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SiagaTextSecondary,
                )
                SiagaButton(
                    text = "Tambah kontak darurat",
                    onClick = onAddContacts,
                    iconRes = R.drawable.ic_person_add,
                    modifier = Modifier.fillMaxWidth(),
                )
                return@Column
            }

            Text(
                "Pesan berisi laporanmu dan lokasi. Kamu yang menekan Kirim.",
                style = MaterialTheme.typography.bodyMedium,
                color = SiagaTextSecondary,
            )
            SiagaCard(containerColor = SiagaSurfaceHigh) {
                Text("“$message”", style = MaterialTheme.typography.bodySmall, color = SiagaTextSecondary)
            }
            contacts.forEach { contact ->
                SiagaCard {
                    Text(contact.name, style = MaterialTheme.typography.titleMedium, color = SiagaTextPrimary)
                    Text(
                        listOf(contact.relation, contact.phone).filter { it.isNotBlank() }.joinToString(" • "),
                        style = MaterialTheme.typography.bodySmall,
                        color = SiagaTextSecondary,
                    )
                    Spacer(Modifier.height(SiagaSpace.s))
                    Row(horizontalArrangement = Arrangement.spacedBy(SiagaSpace.xs)) {
                        SiagaButton(
                            text = "WhatsApp",
                            onClick = { openWhatsApp(context, contact.phone, message) },
                            style = SiagaButtonStyle.Secondary,
                            modifier = Modifier
                                .weight(1f)
                                .semantics { contentDescription = "Kirim WhatsApp ke ${contact.name}" },
                        )
                        SiagaButton(
                            text = "SMS",
                            onClick = { openSms(context, contact.phone, message) },
                            style = SiagaButtonStyle.Secondary,
                            modifier = Modifier
                                .weight(1f)
                                .semantics { contentDescription = "Kirim SMS ke ${contact.name}" },
                        )
                    }
                    SiagaButton(
                        text = "Telepon",
                        onClick = {
                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", contact.phone, null)))
                        },
                        style = SiagaButtonStyle.Quiet,
                        iconRes = R.drawable.ic_call,
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics { contentDescription = "Telepon ${contact.name}" },
                    )
                }
            }
        }
    }
}

/** 0812… / +62812… / 62812… -> 62812… (format wa.me). */
internal fun toWhatsAppNumber(phone: String): String {
    val digits = phone.filter { it.isDigit() }
    return when {
        digits.startsWith("62") -> digits
        digits.startsWith("0") -> "62" + digits.drop(1)
        else -> digits
    }
}

private fun openWhatsApp(context: Context, phone: String, message: String) {
    val uri = Uri.parse("https://wa.me/${toWhatsAppNumber(phone)}?text=${Uri.encode(message)}")
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
    } catch (_: ActivityNotFoundException) {
        openSms(context, phone, message)
    }
}

private fun openSms(context: Context, phone: String, message: String) {
    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${Uri.encode(phone)}"))
        .putExtra("sms_body", message)
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", phone, null)))
    }
}
