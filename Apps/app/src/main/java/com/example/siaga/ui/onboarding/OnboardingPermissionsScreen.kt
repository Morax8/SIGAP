package com.example.siaga.ui.onboarding

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.siaga.R
import com.example.siaga.ui.components.SiagaBackdrop
import com.example.siaga.ui.components.SiagaButton
import com.example.siaga.ui.components.SiagaButtonStyle
import com.example.siaga.ui.components.SiagaCard
import com.example.siaga.ui.theme.SIAGATheme
import com.example.siaga.ui.theme.SiagaSpace
import com.example.siaga.ui.theme.SiagaTeal
import com.example.siaga.ui.theme.SiagaTealContainer
import com.example.siaga.ui.theme.SiagaTextPrimary
import com.example.siaga.ui.theme.SiagaTextSecondary

/**
 * Izin yang diminta di layar ini. Semuanya diminta sekarang, jauh sebelum
 * darurat — saat kondisi kritis tidak ada waktu membaca dialog izin.
 */
private val REQUESTED_PERMISSIONS = arrayOf(
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION,
    Manifest.permission.RECORD_AUDIO,
    Manifest.permission.CALL_PHONE,
)

/**
 * Onboarding 2/3: menjelaskan kenapa tiap izin dibutuhkan. Dialog izin
 * sungguhan muncul dari sistem setelah tombol ditekan. Ditolak pun aplikasi
 * tetap jalan — tiap fitur punya jalan alternatif.
 *
 * Daftar izin bisa digulir, jadi tetap muat di HP pendek atau saat ukuran
 * font diperbesar; tombol aksi tetap di bawah.
 */
@Composable
fun OnboardingPermissionsScreen(
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { onDone() } // ditolak sebagian pun tetap lanjut

    SiagaBackdrop(modifier = modifier, glow = SiagaTeal.copy(alpha = 0.5f), glowCenterY = 0.15f) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = SiagaSpace.page),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(SiagaSpace.s),
            ) {
                Spacer(Modifier.height(SiagaSpace.xl))
                Text(
                    text = "Izinkan akses penting",
                    style = MaterialTheme.typography.headlineMedium,
                    color = SiagaTextPrimary,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = "Tiga akses ini membuat SIGAP bisa merespons secepat mungkin. " +
                        "Kamu bisa mengubahnya kapan saja di Pengaturan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SiagaTextSecondary,
                )
                Spacer(Modifier.height(SiagaSpace.xs))
                PermissionCard(
                    iconRes = R.drawable.ic_perm_mic,
                    title = "Mikrofon",
                    description = "Supaya kamu cukup bicara untuk melapor, tanpa mengetik.",
                )
                PermissionCard(
                    iconRes = R.drawable.ic_perm_location,
                    title = "Lokasi",
                    description = "Untuk mencari rumah sakit terdekat. Lokasi hanya dikirim saat kamu melapor.",
                )
                PermissionCard(
                    iconRes = R.drawable.ic_perm_phone,
                    title = "Telepon",
                    description = "Untuk menelepon rumah sakit otomatis saat kondisi kritis.",
                )
                Spacer(Modifier.height(SiagaSpace.m))
            }

            Spacer(Modifier.height(SiagaSpace.m))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                StepIndicator(current = 2, total = 3)
            }
            Spacer(Modifier.height(SiagaSpace.m))
            SiagaButton(
                text = "Izinkan & lanjutkan",
                onClick = { permissionLauncher.launch(REQUESTED_PERMISSIONS) },
                modifier = Modifier.fillMaxWidth(),
            )
            SiagaButton(
                text = "Nanti saja",
                onClick = onDone,
                style = SiagaButtonStyle.Quiet,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(SiagaSpace.xs))
        }
    }
}

@Composable
private fun PermissionCard(@DrawableRes iconRes: Int, title: String, description: String) {
    SiagaCard {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(SiagaTealContainer, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(iconRes), contentDescription = null, tint = SiagaTeal, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(SiagaSpace.m))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = SiagaTextPrimary)
                Spacer(Modifier.height(SiagaSpace.xxs))
                Text(description, style = MaterialTheme.typography.bodySmall, color = SiagaTextSecondary)
            }
        }
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun OnboardingPermissionsSmallPreview() {
    SIAGATheme { OnboardingPermissionsScreen(onDone = {}) }
}
