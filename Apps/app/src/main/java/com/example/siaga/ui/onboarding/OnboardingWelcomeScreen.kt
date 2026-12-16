package com.example.siaga.ui.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.example.siaga.R
import com.example.siaga.ui.components.SiagaBackdrop
import com.example.siaga.ui.components.SiagaButton
import com.example.siaga.ui.components.SiagaButtonStyle
import com.example.siaga.ui.theme.SIAGATheme
import com.example.siaga.ui.theme.SiagaOutline
import com.example.siaga.ui.theme.SiagaSpace
import com.example.siaga.ui.theme.SiagaTextPrimary
import com.example.siaga.ui.theme.SiagaTextSecondary
import com.example.siaga.ui.theme.SiagaTextTertiary

/**
 * Onboarding 1/3: perkenalan, hanya muncul saat aplikasi pertama kali dibuka.
 *
 * Aksi utama di bawah (jangkauan jempol). Lencana mic mengecil di layar
 * pendek, jadi teks dan tombol tidak pernah terdorong keluar layar.
 *
 * @param onStart lanjut ke halaman izin.
 * @param onSkip langsung ke layar darurat.
 * @param onOpenPrivacy membuka kebijakan privasi.
 */
@Composable
fun OnboardingWelcomeScreen(
    onStart: () -> Unit,
    onSkip: () -> Unit,
    onOpenPrivacy: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    SiagaBackdrop(modifier = modifier, glowCenterY = 0.3f) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = SiagaSpace.page),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                SiagaButton(text = "Lewati", onClick = onSkip, style = SiagaButtonStyle.Quiet)
            }

            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Emblem(size = min(maxWidth, maxHeight).coerceIn(120.dp, 260.dp))
            }

            Text(
                text = "Bantuan secepat ucapanmu.",
                style = MaterialTheme.typography.headlineMedium,
                color = SiagaTextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(Modifier.height(SiagaSpace.s))
            Text(
                text = "Tahan tombol merah dan ceritakan kondisinya. SIGAP memberi instruksi " +
                    "pertolongan pertama dan menghubungkanmu ke rumah sakit terdekat.",
                style = MaterialTheme.typography.bodyMedium,
                color = SiagaTextSecondary,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(SiagaSpace.l))
            StepIndicator(current = 1, total = 3)
            Spacer(Modifier.height(SiagaSpace.l))

            SiagaButton(text = "Mulai", onClick = onStart, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(SiagaSpace.xxs))
            // Persetujuan: tautan ke kebijakan privasi sebelum data apa pun dikirim.
            SiagaButton(
                text = "Dengan melanjutkan, kamu setuju dengan Kebijakan privasi",
                onClick = onOpenPrivacy,
                style = SiagaButtonStyle.Quiet,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(SiagaSpace.xs))
        }
    }
}

/** Lencana mic dengan dua cincin tipis. Cincin digambar, bukan dilapis Box. */
@Composable
private fun Emblem(size: androidx.compose.ui.unit.Dp) {
    val outline = SiagaOutline
    Box(
        modifier = Modifier
            .size(size)
            .drawBehind {
                val r = this.size.minDimension / 2f
                drawCircle(outline, radius = r - 1.dp.toPx(), style = Stroke(1.5.dp.toPx()))
                drawCircle(outline, radius = r * 0.83f, style = Stroke(1.dp.toPx()))
            },
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.mic_badge),
            contentDescription = null,
            modifier = Modifier.size(size * 0.66f),
        )
    }
}

/** Penanda langkah onboarding, juga dibaca TalkBack ("Langkah 1 dari 2"). */
@Composable
internal fun StepIndicator(current: Int, total: Int) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(SiagaSpace.xs),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.semantics(mergeDescendants = true) {
            contentDescription = "Langkah $current dari $total"
        },
    ) {
        repeat(total) { index ->
            val active = index + 1 == current
            Box(
                Modifier
                    .size(width = if (active) 24.dp else 8.dp, height = 8.dp)
                    .background(if (active) SiagaTextPrimary else SiagaTextTertiary, CircleShape)
            )
        }
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun OnboardingWelcomeSmallPreview() {
    SIAGATheme { OnboardingWelcomeScreen(onStart = {}, onSkip = {}) }
}

@Preview(widthDp = 411, heightDp = 891)
@Composable
private fun OnboardingWelcomePreview() {
    SIAGATheme { OnboardingWelcomeScreen(onStart = {}, onSkip = {}) }
}

