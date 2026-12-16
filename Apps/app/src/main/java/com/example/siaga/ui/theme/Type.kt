package com.example.siaga.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.siaga.R

/**
 * Inter — font SIGAP. Filenya font variable (satu file untuk semua ketebalan),
 * jadi tiap weight dibuat dari file yang sama lewat variation settings.
 */
@OptIn(ExperimentalTextApi::class)
val Inter = FontFamily(
    Font(R.font.inter, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.inter, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(R.font.inter, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(R.font.inter, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
)

private fun style(size: Int, line: Int, weight: FontWeight, tracking: Float = 0f) = TextStyle(
    fontFamily = Inter,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = tracking.sp,
)

/**
 * Skala tipografi SIGAP (DESIGN.md bagian 3).
 *
 * Aturan: teks yang harus dibaca saat darurat minimal 16sp; teks isi minimal
 * 14sp; meta minimal 12sp. Semua ukuran dalam sp, jadi ikut pengaturan ukuran
 * font HP — tata letak tidak boleh memakai tinggi tetap untuk teks.
 */
val Typography = Typography(
    // Headline status layar Darurat & judul onboarding.
    headlineMedium = style(28, 34, FontWeight.SemiBold),
    // Judul halaman (Faskes, Riwayat, Detail, Data Diri).
    headlineSmall = style(24, 30, FontWeight.SemiBold),
    // Judul kartu: nama RS, judul laporan.
    titleMedium = style(17, 22, FontWeight.SemiBold),
    // Merek kecil di top bar.
    titleSmall = style(15, 20, FontWeight.Bold, 0.4f),
    // Instruksi AI: teks terpenting saat darurat, jadi paling nyaman dibaca.
    bodyLarge = style(17, 26, FontWeight.Normal),
    // Isi umum, subtitle halaman.
    bodyMedium = style(15, 22, FontWeight.Normal),
    // Isi pendukung: alamat, deskripsi izin.
    bodySmall = style(14, 20, FontWeight.Normal),
    // Teks tombol.
    labelLarge = style(16, 20, FontWeight.SemiBold),
    // Label tab, chip, meta (tanggal, jarak).
    labelMedium = style(13, 18, FontWeight.Medium),
    // Label bagian di atas isi kartu ("Kondisi kritis", "Instruksi").
    // Huruf biasa, tanpa spasi huruf lebar: hierarki dari warna dan posisi.
    labelSmall = style(13, 18, FontWeight.SemiBold),
)
