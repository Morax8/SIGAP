package com.example.siaga.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.siaga.R
import com.example.siaga.ui.theme.MinTouchTarget
import com.example.siaga.ui.theme.SiagaOutline
import com.example.siaga.ui.theme.SiagaRedText
import com.example.siaga.ui.theme.SiagaSpace
import com.example.siaga.ui.theme.SiagaSurfaceHigh
import com.example.siaga.ui.theme.SiagaBg
import com.example.siaga.ui.theme.SiagaTeal
import com.example.siaga.ui.theme.SiagaTealContainer
import com.example.siaga.ui.theme.SiagaTextPrimary
import com.example.siaga.ui.theme.SiagaTextSecondary
import com.example.siaga.ui.theme.SiagaTextTertiary

// ============================================================================
// Komponen form dan halaman sekunder (profil, kontak, info). Melengkapi
// SiagaCommon.kt dengan pola yang sama: label selalu terlihat, sentuh >= 48dp.
// ============================================================================

/**
 * Kerangka halaman sekunder: header, isi yang bisa digulir, dan area aksi
 * bawah opsional yang selalu terlihat di atas keyboard / bar navigasi sistem.
 *
 * Halaman yang di-push punya tombol kembali tanpa nav bar. Halaman yang
 * menjadi tab (Profil) mengisi [navBar]; nav bar itu sendiri yang mengurus
 * inset navigasi sistem.
 */
@Composable
fun SiagaSubpage(
    title: String,
    onBack: (() -> Unit)?,
    subtitle: String? = null,
    glow: Color = SiagaTeal.copy(alpha = 0.4f),
    headerAction: (@Composable () -> Unit)? = null,
    bottom: (@Composable () -> Unit)? = null,
    navBar: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    SiagaBackdrop(glow = glow, glowCenterY = 0.1f) {
      Column(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .statusBarsPadding()
                .windowInsetsPadding(
                    if (navBar != null) WindowInsets.ime else WindowInsets.ime.union(WindowInsets.navigationBars)
                ),
        ) {
            SiagaPageHeader(title = title, subtitle = subtitle, onBack = onBack, action = headerAction)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = SiagaSpace.page, vertical = SiagaSpace.m),
                verticalArrangement = Arrangement.spacedBy(SiagaSpace.s),
            ) {
                content()
            }
            if (bottom != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = SiagaSpace.page, vertical = SiagaSpace.s),
                ) { bottom() }
            }
        }
        navBar?.invoke()
      }
    }
}

/** Field teks bergaya SIGAP: label tetap terlihat, batas kontras >= 3:1. */
@Composable
fun SiagaTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    supportingText: String? = null,
    error: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.Sentences,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: (() -> Unit)? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it, color = SiagaTextTertiary) } },
        isError = error != null,
        supportingText = (error ?: supportingText)?.let { { Text(it, style = MaterialTheme.typography.bodySmall) } },
        singleLine = singleLine,
        minLines = minLines,
        textStyle = MaterialTheme.typography.bodyMedium.copy(color = SiagaTextPrimary),
        shape = MaterialTheme.shapes.extraSmall,
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            capitalization = capitalization,
            imeAction = imeAction,
        ),
        keyboardActions = KeyboardActions(onAny = { onImeAction?.invoke() }),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = SiagaTextPrimary,
            unfocusedBorderColor = SiagaTextTertiary,
            cursorColor = SiagaRedText,
            focusedLabelColor = SiagaTextPrimary,
            unfocusedLabelColor = SiagaTextSecondary,
            unfocusedSupportingTextColor = SiagaTextSecondary,
            focusedSupportingTextColor = SiagaTextSecondary,
            errorBorderColor = SiagaRedText,
            errorCursorColor = SiagaRedText,
            errorLabelColor = SiagaRedText,
            errorSupportingTextColor = SiagaRedText,
        ),
        modifier = modifier.fillMaxWidth(),
    )
}

/**
 * Baris dengan saklar. Seluruh baris bisa disentuh (bukan cuma saklarnya),
 * dan TalkBack membacanya sebagai satu saklar berlabel.
 */
@Composable
fun SiagaSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = MinTouchTarget)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange),
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = SiagaTextPrimary)
            if (description != null) {
                Text(description, style = MaterialTheme.typography.bodySmall, color = SiagaTextSecondary)
            }
        }
        Spacer(Modifier.width(SiagaSpace.s))
        Switch(
            checked = checked,
            onCheckedChange = null, // ditangani oleh toggleable baris
            colors = SwitchDefaults.colors(
                checkedThumbColor = SiagaBg,
                checkedTrackColor = SiagaTeal,
                uncheckedThumbColor = SiagaTextTertiary,
                uncheckedTrackColor = SiagaSurfaceHigh,
                uncheckedBorderColor = SiagaTextTertiary,
            ),
        )
    }
}

/**
 * Baris menu di dalam kartu: ikon, judul, keterangan, dan panah. Dipakai di
 * halaman Profil.
 */
@Composable
fun SiagaMenuRow(
    title: String,
    onClick: () -> Unit,
    @DrawableRes iconRes: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = SiagaTeal,
    container: Color = SiagaTealContainer,
    titleColor: Color = SiagaTextPrimary,
) {
    SiagaCard(onClick = onClick, modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(iconRes, tint, container)
            Spacer(Modifier.width(SiagaSpace.m))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = titleColor)
                if (description != null) {
                    Text(description, style = MaterialTheme.typography.bodySmall, color = SiagaTextSecondary)
                }
            }
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = SiagaTextTertiary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/** Ikon dalam lingkaran berwarna lembut. */
@Composable
fun IconBadge(@DrawableRes iconRes: Int, tint: Color, container: Color, size: Dp = 40.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .background(container, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(iconRes), contentDescription = null, tint = tint, modifier = Modifier.size(size * 0.5f))
    }
}

/** Garis tipis pemisah antar bagian di dalam kartu. */
@Composable
fun SiagaDivider(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .padding(vertical = SiagaSpace.xs)
            .heightIn(min = 1.dp, max = 1.dp)
            .background(SiagaOutline)
    )
}
