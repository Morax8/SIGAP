package com.example.siaga.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Sistem bentuk SIGAP (DESIGN.md bagian 5), dibulatkan ke kelipatan 4dp.
 * - extraSmall : input teks
 * - small      : chip, status pill
 * - medium     : kartu, tombol
 * - large      : panel besar (overlay, kartu RS kritis)
 * - extraLarge : lembar bawah / dialog
 */
val SiagaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)
