package com.example.siaga.ui.profil

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import com.example.siaga.data.ThemeMode
import com.example.siaga.data.ThemePreferences
import com.example.siaga.ui.components.SiagaCard
import com.example.siaga.ui.components.SiagaDivider
import com.example.siaga.ui.theme.MinTouchTarget
import com.example.siaga.ui.theme.SiagaSpace
import com.example.siaga.ui.theme.SiagaTeal
import com.example.siaga.ui.theme.SiagaTextPrimary
import com.example.siaga.ui.theme.SiagaTextSecondary
import com.example.siaga.ui.theme.SiagaTextTertiary
import kotlinx.coroutines.launch

/**
 * Pilihan tampilan Gelap / Terang / Ikuti sistem. Langsung berlaku tanpa
 * restart: MainActivity membaca pilihan yang sama lewat ThemePreferences.
 * Berupa daftar radio (bukan segmented) supaya label dan penjelasannya utuh
 * di HP 360dp dengan font besar.
 */
@Composable
internal fun AppearanceSection() {
    val context = LocalContext.current
    val preferences = remember { ThemePreferences(context) }
    val selected by preferences.mode.collectAsState(initial = null)
    val scope = rememberCoroutineScope()

    SiagaCard(contentPadding = SiagaSpace.xs) {
        Column(Modifier.selectableGroup()) {
            ThemeMode.entries.forEachIndexed { index, mode ->
                if (index > 0) SiagaDivider()
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = MinTouchTarget)
                        .selectable(
                            selected = selected == mode,
                            role = Role.RadioButton,
                            onClick = { scope.launch { preferences.setMode(mode) } },
                        )
                        .padding(horizontal = SiagaSpace.xs, vertical = SiagaSpace.xs),
                ) {
                    RadioButton(
                        selected = selected == mode,
                        onClick = null, // seluruh baris yang bisa disentuh
                        colors = RadioButtonDefaults.colors(
                            selectedColor = SiagaTeal,
                            unselectedColor = SiagaTextTertiary,
                        ),
                    )
                    Spacer(Modifier.width(SiagaSpace.s))
                    Column(Modifier.weight(1f)) {
                        Text(mode.label, style = MaterialTheme.typography.titleMedium, color = SiagaTextPrimary)
                        Text(mode.description, style = MaterialTheme.typography.bodySmall, color = SiagaTextSecondary)
                    }
                }
            }
        }
    }
}
