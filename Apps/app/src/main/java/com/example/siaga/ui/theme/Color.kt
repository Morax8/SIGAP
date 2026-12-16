package com.example.siaga.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// ============================================================================
// Palet SIGAP (lihat DESIGN.md bagian 2). Ada dua: GELAP (default) dan TERANG.
//
// Aturan peran warna, sama di kedua mode:
// - Merah  = darurat & SOS (tombol mic, kondisi kritis, error, terputus).
// - Teal   = aktif / aman (terhubung, pilihan aktif, label instruksi AI).
// - Kuning = peringatan (menghubungkan, izin kurang).
//
// Semua warna permukaan OPAK, bukan kaca transparan: kontras teks bisa
// dihitung pasti dan GPU HP kelas menengah tidak perlu mencampur banyak
// lapisan alpha tiap frame.
//
// Layar memakai token `SiagaXxx` di bawah. Token itu membaca palet aktif dari
// [LocalSiagaPalette], jadi ganti mode cukup di SIAGATheme. Kontras (WCAG)
// di komentar: terhadap bg / surface.
// ============================================================================

@Immutable
data class SiagaPalette(
    val isDark: Boolean,
    val bg: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val outline: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val red: Color,
    val redPressed: Color,
    val redText: Color,
    val redContainer: Color,
    val teal: Color,
    val tealContainer: Color,
    val amber: Color,
    val overlayScrim: Color,
)

/** Mode gelap: hemat baterai di AMOLED dan tidak menyilaukan malam hari. */
val SiagaDarkPalette = SiagaPalette(
    isDark = true,
    bg = Color(0xFF0E0C0C),
    surface = Color(0xFF1A1616),
    surfaceHigh = Color(0xFF241F1F),
    outline = Color(0xFF332D2D),
    textPrimary = Color(0xFFEDEDED),   // 16,7 / 15,3
    textSecondary = Color(0xFFA1A1A6), // 7,6 / 7,0
    textTertiary = Color(0xFF8E8E93),  // 6,0 / 5,5
    red = Color(0xFFC0392B),           // teks putih di atasnya 5,4
    redPressed = Color(0xFFA93226),
    redText = Color(0xFFF0625A),       // 6,1 / 5,6
    redContainer = Color(0xFF3A1613),
    teal = Color(0xFF4FC9B0),          // 9,6 / 8,8
    tealContainer = Color(0xFF0F2B28),
    amber = Color(0xFFE9B44C),         // 10,3 / 9,5
    overlayScrim = Color(0xF50E0C0C),
)

/**
 * Mode terang: terbaca di bawah matahari. Merah, teal, dan kuning dibuat
 * lebih gelap supaya tetap >= 4,5 di atas latar terang.
 */
val SiagaLightPalette = SiagaPalette(
    isDark = false,
    bg = Color(0xFFF6F4F3),
    surface = Color(0xFFFFFFFF),
    surfaceHigh = Color(0xFFEEEBEA),
    outline = Color(0xFFE3DFDD),
    textPrimary = Color(0xFF1C1A1A),   // 15,8 / 17,3
    textSecondary = Color(0xFF56524F), // 7,1 / 7,7
    textTertiary = Color(0xFF6B6764),  // 5,1 / 5,6 (4,7 di surface high)
    red = Color(0xFFC62F25),           // teks putih di atasnya 5,5
    redPressed = Color(0xFFA9271F),
    redText = Color(0xFFB3261E),       // 6,0 / 6,5
    redContainer = Color(0xFFFBE7E4),
    teal = Color(0xFF0F7466),          // 5,2 / 5,7
    tealContainer = Color(0xFFDDF2EE),
    amber = Color(0xFF8A5800),         // 5,5 / 6,0
    overlayScrim = Color(0xF5F6F4F3),
)

/** Palet aktif. Diisi oleh SIAGATheme. */
val LocalSiagaPalette = staticCompositionLocalOf { SiagaDarkPalette }

// --- Permukaan ---
/** Latar semua layar. */
val SiagaBg: Color @Composable @ReadOnlyComposable get() = LocalSiagaPalette.current.bg

/** Kartu, nav bar, panel. */
val SiagaSurface: Color @Composable @ReadOnlyComposable get() = LocalSiagaPalette.current.surface

/** Permukaan yang ditinggikan: tombol sekunder, chip, kartu ditekan. */
val SiagaSurfaceHigh: Color @Composable @ReadOnlyComposable get() = LocalSiagaPalette.current.surfaceHigh

/** Garis tepi dekoratif kartu (bukan batas input). */
val SiagaOutline: Color @Composable @ReadOnlyComposable get() = LocalSiagaPalette.current.outline

// --- Teks ---
// Abu netral: merah hanya berarti darurat.
/** Teks utama. */
val SiagaTextPrimary: Color @Composable @ReadOnlyComposable get() = LocalSiagaPalette.current.textPrimary

/** Teks sekunder: subtitle, isi pendukung. */
val SiagaTextSecondary: Color @Composable @ReadOnlyComposable get() = LocalSiagaPalette.current.textSecondary

/** Teks tersier: meta, label tab tidak aktif, batas input (>= 3:1). */
val SiagaTextTertiary: Color @Composable @ReadOnlyComposable get() = LocalSiagaPalette.current.textTertiary

// --- Merah (darurat) ---
/** Isi tombol SOS & tombol utama. Teks putih di atasnya. */
val SiagaRed: Color @Composable @ReadOnlyComposable get() = LocalSiagaPalette.current.red

/** Merah saat ditekan. */
val SiagaRedPressed: Color @Composable @ReadOnlyComposable get() = LocalSiagaPalette.current.redPressed

/** Merah untuk TEKS & ikon kecil. */
val SiagaRedText: Color @Composable @ReadOnlyComposable get() = LocalSiagaPalette.current.redText

/** Latar kartu kritis. */
val SiagaRedContainer: Color @Composable @ReadOnlyComposable get() = LocalSiagaPalette.current.redContainer

// --- Teal (aktif / aman) ---
/**
 * Status terhubung, pilihan aktif, label instruksi AI. Hanya untuk STATUS,
 * bukan hiasan atau angka biasa (jarak RS memakai teks primer).
 */
val SiagaTeal: Color @Composable @ReadOnlyComposable get() = LocalSiagaPalette.current.teal

/** Latar penanda teal (mis. ikon izin, tab aktif). */
val SiagaTealContainer: Color @Composable @ReadOnlyComposable get() = LocalSiagaPalette.current.tealContainer

// --- Kuning (peringatan) ---
/** Status menghubungkan, peringatan ringan. */
val SiagaAmber: Color @Composable @ReadOnlyComposable get() = LocalSiagaPalette.current.amber

// --- Scrim ---
/** Di belakang overlay benturan: hampir opak supaya fokus penuh. */
val SiagaOverlayScrim: Color @Composable @ReadOnlyComposable get() = LocalSiagaPalette.current.overlayScrim
