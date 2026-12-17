package com.example.siaga.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.siaga.ui.theme.SiagaOutline
import com.example.siaga.ui.theme.SiagaSpace
import com.example.siaga.ui.theme.SiagaSurfaceHigh
import com.example.siaga.ui.theme.SiagaTextPrimary
import com.example.siaga.ui.theme.SiagaTextSecondary
import com.example.siaga.ui.theme.SiagaTextTertiary

/**
 * Pilihan berbentuk chip netral (tanpa warna aksen): terpilih = isi sedikit
 * lebih terang, garis tegas, teks tebal. Bungkus beberapa chip dalam Row
 * dengan `Modifier.selectableGroup()`.
 */
@Composable
fun SiagaChoiceChip(label: String, selected: Boolean, enabled: Boolean, onClick: () -> Unit) {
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
