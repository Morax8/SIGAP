package com.example.siaga.ui.theme

import androidx.compose.ui.unit.dp

/**
 * Token spasi SIGAP (DESIGN.md bagian 4). Unit dasar 4dp.
 *
 * Gunakan token ini, bukan angka langsung. Jarak di DALAM satu kelompok
 * lebih rapat daripada jarak ANTAR kelompok, supaya pengelompokan terbaca
 * dari spasi saja.
 */
object SiagaSpace {
    val xxs = 4.dp
    val xs = 8.dp
    val s = 12.dp
    val m = 16.dp
    val l = 24.dp
    val xl = 32.dp
    val xxl = 48.dp

    /** Margin kiri-kanan halaman. 20dp menyisakan 320dp konten di HP 360dp. */
    val page = 20.dp
}

/** Ukuran sentuh minimum (Material & WCAG): 48dp. */
val MinTouchTarget = 48.dp

/** Tinggi tombol utama: lebih besar dari minimum untuk tangan gemetar. */
val PrimaryButtonHeight = 56.dp
