package com.example.siaga.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.siaga.ui.theme.SiagaBg
import com.example.siaga.ui.theme.SiagaRed
import com.example.siaga.ui.theme.SiagaTextPrimary

/**
 * Latar semua layar SIGAP: warna polos + satu cahaya radial lembut.
 *
 * Dulu latar ini memakai tiga gambar PNG orb yang direntangkan selebar layar
 * dan ditumpuk transparan. Di HP kelas menengah itu berarti tiga bitmap besar
 * di memori dan tiga lapisan alpha penuh layar di setiap frame. Sekarang cukup
 * satu gradient yang dibuat sekali per ukuran layar (drawWithCache) dan
 * digambar tanpa bitmap.
 *
 * @param glow warna cahaya; [Color.Transparent] untuk latar polos.
 * @param glowCenterY posisi vertikal cahaya, 0 = atas, 1 = bawah.
 */
@Composable
fun SiagaBackdrop(
    modifier: Modifier = Modifier,
    glow: Color = SiagaRed,
    glowCenterY: Float = 0.38f,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SiagaBg)
            .drawWithCache {
                val brush = Brush.radialGradient(
                    colors = listOf(glow.copy(alpha = glow.alpha * 0.12f), Color.Transparent),
                    center = Offset(size.width / 2f, size.height * glowCenterY),
                    radius = size.maxDimension * 0.5f,
                )
                onDrawBehind { drawRect(brush) }
            },
    ) {
        CompositionLocalProvider(
            LocalTextStyle provides MaterialTheme.typography.bodyMedium,
            LocalContentColor provides SiagaTextPrimary,
        ) {
            content()
        }
    }
}
