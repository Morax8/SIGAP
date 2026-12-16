package com.example.siaga.ui.profil

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.siaga.data.MedicalProfile
import com.example.siaga.data.MedicalProfilePreferences
import com.example.siaga.ui.components.SiagaButton
import com.example.siaga.ui.components.SiagaButtonStyle
import com.example.siaga.ui.components.SiagaCard
import com.example.siaga.ui.components.SiagaOverline
import com.example.siaga.ui.components.SiagaSubpage
import com.example.siaga.ui.components.SiagaSwitchRow
import com.example.siaga.ui.components.SiagaTextField
import com.example.siaga.ui.onboarding.StepIndicator
import com.example.siaga.ui.theme.MinTouchTarget
import com.example.siaga.ui.theme.SIAGATheme
import com.example.siaga.ui.theme.SiagaOutline
import com.example.siaga.ui.theme.SiagaSpace
import com.example.siaga.ui.theme.SiagaSurface
import com.example.siaga.ui.theme.SiagaSurfaceHigh
import com.example.siaga.ui.theme.SiagaTeal
import com.example.siaga.ui.theme.SiagaTealContainer
import com.example.siaga.ui.theme.SiagaTextPrimary
import com.example.siaga.ui.theme.SiagaTextSecondary
import com.example.siaga.ui.theme.SiagaTextTertiary
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Form profil medis pemilik HP.
 *
 * Dipakai di dua tempat:
 * - Onboarding langkah 3 dari 3 ([onboardingStep] = true): ada "Lewati".
 * - Halaman Profil: ada tombol kembali.
 *
 * Isian berupa pilihan cepat (chip), bukan teks bebas, supaya cepat diisi dan
 * mudah dibaca AI. Persetujuan berbagi ke AI default MATI dan harus dinyalakan
 * sendiri oleh user.
 */
@Composable
fun MedicalProfileScreen(
    onDone: () -> Unit,
    onBack: (() -> Unit)? = null,
    onboardingStep: Boolean = false,
) {
    val context = LocalContext.current
    val prefs = remember { MedicalProfilePreferences(context) }
    val scope = rememberCoroutineScope()

    var loaded by remember { mutableStateOf(false) }
    var conditions by rememberSaveable { mutableStateOf(listOf<String>()) }
    var other by rememberSaveable { mutableStateOf("") }
    var allergies by rememberSaveable { mutableStateOf("") }
    var medications by rememberSaveable { mutableStateOf("") }
    var bloodType by rememberSaveable { mutableStateOf("") }
    var pregnant by rememberSaveable { mutableStateOf(false) }
    var shareWithAi by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!loaded) {
            val p = prefs.profile.first()
            conditions = p.conditions.toList()
            other = p.otherConditions
            allergies = p.allergies
            medications = p.medications
            bloodType = p.bloodType
            pregnant = p.pregnant
            shareWithAi = p.shareWithAi
            loaded = true
        }
    }

    fun save() {
        scope.launch {
            prefs.save(
                MedicalProfile(
                    conditions = conditions.toSet(),
                    otherConditions = other.trim(),
                    allergies = allergies.trim(),
                    medications = medications.trim(),
                    bloodType = bloodType,
                    pregnant = pregnant,
                    shareWithAi = shareWithAi,
                )
            )
            onDone()
        }
    }

    SiagaSubpage(
        title = "Profil medis",
        subtitle = "Opsional. Membantu AI memberi instruksi yang tepat saat kamu sendiri yang butuh pertolongan.",
        onBack = onBack,
        headerAction = if (onboardingStep) {
            { SiagaButton(text = "Lewati", onClick = onDone, style = SiagaButtonStyle.Quiet) }
        } else {
            null
        },
        bottom = {
            if (onboardingStep) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    StepIndicator(current = 3, total = 3)
                }
                Spacer(Modifier.height(SiagaSpace.m))
            }
            SiagaButton(
                text = if (onboardingStep) "Simpan & mulai" else "Simpan",
                onClick = ::save,
                modifier = Modifier.fillMaxWidth(),
            )
        },
    ) {
        SiagaCard {
            SiagaOverline("Penyakit bawaan", SiagaTextTertiary)
            Spacer(Modifier.height(SiagaSpace.xs))
            ChipGroup(
                options = MedicalProfile.CONDITION_OPTIONS,
                isSelected = { it in conditions },
                onToggle = { c -> conditions = if (c in conditions) conditions - c else conditions + c },
            )
            Spacer(Modifier.height(SiagaSpace.s))
            SiagaTextField(
                value = other,
                onValueChange = { other = it.take(120) },
                label = "Lainnya",
                placeholder = "Contoh: tiroid",
            )
        }

        SiagaCard {
            SiagaTextField(
                value = allergies,
                onValueChange = { allergies = it.take(120) },
                label = "Alergi obat / makanan",
                placeholder = "Contoh: penisilin, udang",
            )
            Spacer(Modifier.height(SiagaSpace.s))
            SiagaTextField(
                value = medications,
                onValueChange = { medications = it.take(160) },
                label = "Obat rutin",
                placeholder = "Contoh: insulin, pengencer darah",
                supportingText = "Penting kalau minum pengencer darah atau insulin.",
            )
        }

        SiagaCard {
            SiagaOverline("Golongan darah", SiagaTextTertiary)
            Spacer(Modifier.height(SiagaSpace.xs))
            ChipGroup(
                options = MedicalProfile.BLOOD_OPTIONS,
                isSelected = { it == bloodType },
                onToggle = { b -> bloodType = if (b == bloodType) "" else b },
            )
            Spacer(Modifier.height(SiagaSpace.xs))
            SiagaSwitchRow(
                title = "Sedang hamil",
                checked = pregnant,
                onCheckedChange = { pregnant = it },
            )
        }

        // Persetujuan eksplisit (data kesehatan = data pribadi spesifik, UU PDP).
        SiagaCard(
            containerColor = if (shareWithAi) SiagaTealContainer else SiagaSurface,
            borderColor = if (shareWithAi) SiagaTeal else SiagaOutline,
        ) {
            SiagaSwitchRow(
                title = "Bagikan ke AI saat melapor",
                checked = shareWithAi,
                onCheckedChange = { shareWithAi = it },
                description = "Hanya saat laporan \"Untuk saya\". Dikirim tanpa nama, nomor HP, " +
                    "atau alamat, diproses AI (Google Gemini), dan tidak disimpan di server S!GAP.",
            )
        }

        Text(
            text = "Profil disimpan terenkripsi di HP ini dan tidak ikut dicadangkan. " +
                "Bisa diubah atau dihapus kapan saja dari menu Profil.",
            style = MaterialTheme.typography.bodySmall,
            color = SiagaTextSecondary,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChipGroup(
    options: List<String>,
    isSelected: (String) -> Boolean,
    onToggle: (String) -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(SiagaSpace.xs),
        verticalArrangement = Arrangement.spacedBy(SiagaSpace.xs),
    ) {
        options.forEach { option ->
            val selected = isSelected(option)
            FilterChip(
                selected = selected,
                onClick = { onToggle(option) },
                label = { Text(option, style = MaterialTheme.typography.labelLarge) },
                shape = MaterialTheme.shapes.small,
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = SiagaSurfaceHigh,
                    labelColor = SiagaTextPrimary,
                    selectedContainerColor = SiagaTealContainer,
                    selectedLabelColor = SiagaTeal,
                ),
                border = BorderStroke(1.dp, if (selected) SiagaTeal else SiagaTextTertiary),
                modifier = Modifier.heightIn(min = MinTouchTarget),
            )
        }
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun MedicalProfilePreview() {
    SIAGATheme { MedicalProfileScreen(onDone = {}, onboardingStep = true) }
}
