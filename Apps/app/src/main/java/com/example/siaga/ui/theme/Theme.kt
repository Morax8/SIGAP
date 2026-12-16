package com.example.siaga.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

/**
 * Skema warna Material 3 dari palet SIGAP (Color.kt). Dipakai komponen M3
 * bawaan (dialog, switch, bottom sheet); layar SIGAP memakai token SiagaXxx.
 *
 * - primary   = merah SOS (isi tombol).
 * - secondary = teal (aktif / aman).
 * - tertiary  = kuning (peringatan).
 * - error     = merah TEKS supaya pesan error terbaca.
 */
private fun colorSchemeFor(p: SiagaPalette): ColorScheme {
    val base = if (p.isDark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = p.red,
        onPrimary = Color.White,
        primaryContainer = p.redContainer,
        onPrimaryContainer = p.redText,
        secondary = p.teal,
        onSecondary = p.bg,
        secondaryContainer = p.tealContainer,
        onSecondaryContainer = p.teal,
        tertiary = p.amber,
        onTertiary = p.bg,
        background = p.bg,
        onBackground = p.textPrimary,
        surface = p.surface,
        onSurface = p.textPrimary,
        surfaceVariant = p.surfaceHigh,
        onSurfaceVariant = p.textSecondary,
        surfaceContainerLowest = p.surface,
        surfaceContainerLow = p.surface,
        surfaceContainer = p.surface,
        surfaceContainerHigh = p.surfaceHigh,
        surfaceContainerHighest = p.surfaceHigh,
        inverseSurface = p.textPrimary,
        inverseOnSurface = p.bg,
        error = p.redText,
        onError = p.bg,
        errorContainer = p.redContainer,
        onErrorContainer = p.redText,
        outline = p.textTertiary,   // batas input: kontras >= 3 (WCAG non-teks)
        outlineVariant = p.outline, // garis dekoratif kartu & pemisah
    )
}

private val DarkScheme = colorSchemeFor(SiagaDarkPalette)
private val LightScheme = colorSchemeFor(SiagaLightPalette)

/**
 * Tema Material 3 aplikasi SIGAP.
 *
 * [darkTheme] dipilih user di Profil > Tampilan (default gelap). Warna dinamis
 * (Material You) tetap mati supaya warna darurat tidak pernah tergantikan
 * warna wallpaper.
 */
@Composable
fun SIAGATheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) SiagaDarkPalette else SiagaLightPalette
    CompositionLocalProvider(LocalSiagaPalette provides palette) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkScheme else LightScheme,
            typography = Typography,
            shapes = SiagaShapes,
            content = content,
        )
    }
}
