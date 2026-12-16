package com.example.siaga.ui.profil

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.siaga.R
import com.example.siaga.data.ContactPreferences
import com.example.siaga.data.DataWipe
import com.example.siaga.data.EmergencyContactsPreferences
import com.example.siaga.data.MedicalProfile
import com.example.siaga.data.MedicalProfilePreferences
import com.example.siaga.ui.components.SiagaButton
import com.example.siaga.ui.components.SiagaButtonStyle
import com.example.siaga.ui.components.SiagaCard
import com.example.siaga.ui.components.SiagaMenuRow
import com.example.siaga.ui.components.SiagaOverline
import com.example.siaga.ui.components.SiagaSubpage
import com.example.siaga.ui.theme.SiagaRedContainer
import com.example.siaga.ui.theme.SiagaRedText
import com.example.siaga.ui.theme.SiagaSpace
import com.example.siaga.ui.theme.SiagaSurface
import com.example.siaga.ui.theme.SiagaSurfaceHigh
import com.example.siaga.ui.theme.SiagaTextPrimary
import com.example.siaga.ui.theme.SiagaTextSecondary
import com.example.siaga.ui.theme.SiagaTextTertiary
import kotlinx.coroutines.launch

/** Tujuan dari halaman Profil. */
enum class ProfilDestination { DATA_DIRI, MEDIS, KONTAK, LAYAR_KUNCI, FAQ, PRIVASI }

/**
 * Pusat semua data pribadi: data diri, profil medis, kontak darurat, info
 * layar kunci, FAQ, kebijakan privasi, dan hapus semua data.
 */
@Composable
fun ProfilScreen(bottomBar: @Composable () -> Unit, onOpen: (ProfilDestination) -> Unit) {
    val context = LocalContext.current
    val contact by remember { ContactPreferences(context).contact }.collectAsState(initial = null)
    val medical by remember { MedicalProfilePreferences(context).profile }.collectAsState(initial = MedicalProfile())
    val contacts by remember { EmergencyContactsPreferences(context).contacts }.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    var confirmWipe by remember { mutableStateOf(false) }
    var wiping by remember { mutableStateOf(false) }
    var serverFailed by remember { mutableStateOf(false) }

    SiagaSubpage(title = "Profil", subtitle = "Disimpan terenkripsi di HP ini", onBack = null, navBar = bottomBar) {
        SiagaOverline("Data saya", SiagaTextTertiary)
        SiagaMenuRow(
            title = "Data diri",
            description = contact?.fullName?.takeIf { it.isNotBlank() } ?: "Belum diisi",
            iconRes = R.drawable.ic_person,
            onClick = { onOpen(ProfilDestination.DATA_DIRI) },
        )
        SiagaMenuRow(
            title = "Profil medis",
            description = when {
                medical.isEmpty -> "Belum diisi"
                medical.shareWithAi -> "Dibagikan ke AI saat melapor untuk diri sendiri"
                else -> "Tersimpan, tidak dibagikan ke AI"
            },
            iconRes = R.drawable.ic_heart,
            onClick = { onOpen(ProfilDestination.MEDIS) },
        )
        SiagaMenuRow(
            title = "Kontak darurat",
            description = if (contacts.isEmpty()) "Belum ada" else "${contacts.size} dari ${EmergencyContactsPreferences.MAX_CONTACTS} kontak",
            iconRes = R.drawable.ic_group,
            onClick = { onOpen(ProfilDestination.KONTAK) },
        )
        SiagaMenuRow(
            title = "Info medis di layar kunci",
            description = "Supaya penolong bisa membaca kondisimu walau HP terkunci",
            iconRes = R.drawable.ic_lock,
            onClick = { onOpen(ProfilDestination.LAYAR_KUNCI) },
        )

        Spacer(Modifier.height(SiagaSpace.xs))
        SiagaOverline("Tampilan", SiagaTextTertiary)
        AppearanceSection()

        Spacer(Modifier.height(SiagaSpace.xs))
        SiagaOverline("Tentang", SiagaTextTertiary)
        SiagaMenuRow(
            title = "FAQ & Tentang S!GAP",
            iconRes = R.drawable.ic_info,
            onClick = { onOpen(ProfilDestination.FAQ) },
        )
        SiagaMenuRow(
            title = "Kebijakan privasi",
            iconRes = R.drawable.ic_shield,
            onClick = { onOpen(ProfilDestination.PRIVASI) },
        )

        Spacer(Modifier.height(SiagaSpace.xs))
        SiagaMenuRow(
            title = "Hapus semua data saya",
            description = "Laporan di server dan semua data di HP ini",
            iconRes = R.drawable.ic_delete,
            tint = SiagaRedText,
            container = SiagaRedContainer,
            titleColor = SiagaRedText,
            onClick = { confirmWipe = true },
        )
    }

    fun wipeLocal() {
        scope.launch { DataWipe.wipeLocalAndRestart(context) }
    }

    if (confirmWipe) {
        AlertDialog(
            onDismissRequest = { if (!wiping) confirmWipe = false },
            containerColor = SiagaSurface,
            title = { Text("Hapus semua data?") },
            text = {
                if (wiping) {
                    CircularProgressIndicator(color = SiagaTextPrimary)
                } else {
                    Text(
                        "Riwayat laporan di server, data diri, profil medis, dan kontak darurat " +
                            "akan dihapus permanen dan tidak bisa dikembalikan. S!GAP akan dibuka ulang dari awal.",
                    )
                }
            },
            confirmButton = {
                TextButton(enabled = !wiping, onClick = {
                    wiping = true
                    scope.launch {
                        if (DataWipe.deleteServerData(context)) {
                            DataWipe.wipeLocalAndRestart(context)
                        } else {
                            wiping = false
                            confirmWipe = false
                            serverFailed = true
                        }
                    }
                }) { Text("Hapus permanen", color = SiagaRedText) }
            },
            dismissButton = {
                TextButton(enabled = !wiping, onClick = { confirmWipe = false }) { Text("Batal") }
            },
        )
    }

    if (serverFailed) {
        AlertDialog(
            onDismissRequest = { serverFailed = false },
            containerColor = SiagaSurface,
            title = { Text("Server tidak bisa dihubungi") },
            text = {
                Text(
                    "Laporan di server belum terhapus. Coba lagi saat ada internet. Kalau data di HP " +
                        "dihapus sekarang, laporan di server tidak bisa dihapus lagi dari HP ini.",
                )
            },
            confirmButton = { TextButton(onClick = { serverFailed = false }) { Text("Coba lagi nanti") } },
            dismissButton = {
                TextButton(onClick = ::wipeLocal) { Text("Hapus di HP saja", color = SiagaRedText) }
            },
        )
    }
}

/**
 * Panduan mengisi info medis bawaan Android, yang bisa dibaca penolong dari
 * layar kunci (tombol "Darurat" → info darurat). S!GAP sengaja tidak memakai
 * notifikasi permanen: itu bisa dibaca siapa saja yang memegang HP.
 */
@Composable
fun LockScreenInfoScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val medical by remember { MedicalProfilePreferences(context).profile }.collectAsState(initial = MedicalProfile())
    var copied by remember { mutableStateOf(false) }

    SiagaSubpage(
        title = "Info medis di layar kunci",
        subtitle = "Kalau kamu pingsan, penolong bisa membuka info ini dari layar kunci tanpa membuka kunci HP.",
        onBack = onBack,
        bottom = {
            SiagaButton(
                text = "Buka pengaturan info darurat",
                onClick = { openEmergencyInfoSettings(context) },
                modifier = Modifier.fillMaxWidth(),
            )
        },
    ) {
        SiagaCard {
            SiagaOverline("Langkah", SiagaTextTertiary)
            Spacer(Modifier.height(SiagaSpace.xs))
            listOf(
                "Salin ringkasan profil medis di bawah.",
                "Tekan \"Buka pengaturan info darurat\". Di Samsung: Pengaturan → Keselamatan dan darurat → Info medis. " +
                    "Di Pixel: Pengaturan → Keselamatan & darurat → Informasi medis.",
                "Tempel ringkasan di kolom kondisi medis / catatan, lalu tambahkan kontak darurat.",
                "Cek dari layar kunci: tekan \"Darurat\", lalu lihat info darurat.",
            ).forEachIndexed { i, step ->
                Text("${i + 1}. $step", style = MaterialTheme.typography.bodyMedium, color = SiagaTextPrimary)
                Spacer(Modifier.height(SiagaSpace.xs))
            }
        }

        SiagaCard(containerColor = SiagaSurfaceHigh) {
            SiagaOverline("Ringkasan profil medis", SiagaTextTertiary)
            Spacer(Modifier.height(SiagaSpace.xs))
            Text(
                text = medical.summary().ifBlank { "Profil medis belum diisi. Isi dulu di menu Profil → Profil medis." },
                style = MaterialTheme.typography.bodyMedium,
                color = if (medical.isEmpty) SiagaTextSecondary else SiagaTextPrimary,
            )
            if (!medical.isEmpty) {
                Spacer(Modifier.height(SiagaSpace.s))
                SiagaButton(
                    text = if (copied) "Tersalin" else "Salin ringkasan",
                    onClick = {
                        copyToClipboard(context, medical.summary())
                        copied = true
                    },
                    style = SiagaButtonStyle.Secondary,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Text(
            "Info di layar kunci bisa dibaca siapa pun yang memegang HP-mu. Tulis hanya yang perlu " +
                "diketahui penolong.",
            style = MaterialTheme.typography.bodySmall,
            color = SiagaTextSecondary,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Profil medis", text))
}

/**
 * Tiap merek HP punya layar sendiri; coba dari yang paling spesifik:
 * editor info darurat bawaan Android, lalu aplikasi Safety (Pixel), lalu
 * Pengaturan umum (Samsung dan lainnya: ikuti langkah di layar).
 * Catatan: android.telephony.action.EMERGENCY_ASSISTANCE sengaja tidak
 * dipakai; di Pixel itu membuka tampilan layar kunci yang langsung menutup
 * sendiri kalau HP tidak terkunci.
 */
private fun openEmergencyInfoSettings(context: Context) {
    val candidates = listOfNotNull(
        Intent("android.settings.EDIT_EMERGENCY_INFO"),
        context.packageManager.getLaunchIntentForPackage("com.google.android.apps.safetyhub"),
        Intent(Settings.ACTION_SETTINGS),
    )
    for (intent in candidates) {
        try {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            return
        } catch (_: Exception) {
            // coba berikutnya
        }
    }
}
