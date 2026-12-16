package com.example.siaga.ui.components

import android.provider.Settings
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.siaga.R
import com.example.siaga.ui.theme.MinTouchTarget
import com.example.siaga.ui.theme.PrimaryButtonHeight
import com.example.siaga.ui.theme.SiagaOutline
import com.example.siaga.ui.theme.SiagaRed
import com.example.siaga.ui.theme.SiagaSpace
import com.example.siaga.ui.theme.SiagaSurface
import com.example.siaga.ui.theme.SiagaSurfaceHigh
import com.example.siaga.ui.theme.SiagaTeal
import com.example.siaga.ui.theme.SiagaTealContainer
import com.example.siaga.ui.theme.SiagaTextPrimary
import com.example.siaga.ui.theme.SiagaTextSecondary
import com.example.siaga.ui.theme.SiagaTextTertiary

// ============================================================================
// Komponen bersama SIGAP (DESIGN.md bagian 6). Layar memakai komponen ini,
// bukan menyusun tombol/kartu sendiri, supaya ukuran sentuh, kontras, dan
// spasi konsisten di semua layar.
// ============================================================================

/** Halaman yang bisa dipilih lewat nav bar bawah. */
enum class SiagaTab(val label: String, @DrawableRes val icon: Int) {
    DARURAT("Darurat", R.drawable.ic_nav_darurat),
    FASKES("Faskes", R.drawable.ic_nav_faskes),
    RIWAYAT("Riwayat", R.drawable.ic_nav_riwayat),
    PROFIL("Profil", R.drawable.ic_nav_profil),
}

/**
 * Nav bar bawah. Memakai NavigationBar Material 3, jadi otomatis:
 * - memberi ruang untuk bar navigasi sistem (gesture maupun 3 tombol, seperti
 *   default di Samsung seri A) lewat window insets;
 * - tiap item selebar seperempat layar dan minimal 48dp, mudah dijangkau jempol;
 * - terbaca TalkBack sebagai tab terpilih / tidak terpilih.
 */
@Composable
fun SiagaNavBar(
    selected: SiagaTab,
    onSelect: (SiagaTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        HorizontalDivider(thickness = 1.dp, color = SiagaOutline)
        NavigationBar(containerColor = SiagaSurface, tonalElevation = 0.dp) {
            SiagaTab.entries.forEach { tab ->
                NavigationBarItem(
                    selected = selected == tab,
                    onClick = { onSelect(tab) },
                    icon = {
                        Icon(
                            painter = painterResource(tab.icon),
                            contentDescription = null, // label di bawah sudah dibaca TalkBack
                            modifier = Modifier.size(24.dp),
                        )
                    },
                    label = { Text(tab.label, style = MaterialTheme.typography.labelMedium) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = SiagaTeal,
                        selectedTextColor = SiagaTextPrimary,
                        indicatorColor = SiagaTealContainer,
                        unselectedIconColor = SiagaTextTertiary,
                        unselectedTextColor = SiagaTextTertiary,
                    ),
                )
            }
        }
    }
}

/** Tombol kembali 48dp, digeser supaya ikonnya rata dengan margin halaman. */
@Composable
fun SiagaBackButton(onBack: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(onClick = onBack, modifier = modifier.offset(x = (-12).dp)) {
        Icon(
            painter = painterResource(R.drawable.ic_arrow_back),
            contentDescription = "Kembali",
            tint = SiagaTextPrimary,
        )
    }
}

/**
 * Header halaman: (tombol kembali) + judul + subtitle + aksi opsional.
 * Pemanggil bertanggung jawab atas padding status bar (statusBarsPadding).
 */
@Composable
fun SiagaPageHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = SiagaSpace.page),
    ) {
        if (onBack != null) {
            Spacer(Modifier.height(SiagaSpace.xxs))
            SiagaBackButton(onBack)
        } else {
            Spacer(Modifier.height(SiagaSpace.l))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = SiagaTextPrimary,
                    modifier = Modifier.semantics { heading() },
                )
                if (subtitle != null) {
                    Spacer(Modifier.height(SiagaSpace.xxs))
                    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = SiagaTextSecondary)
                }
            }
            if (action != null) {
                Spacer(Modifier.width(SiagaSpace.s))
                action()
            }
        }
    }
}

/**
 * Kartu opak. Kalau [onClick] diisi, seluruh kartu jadi satu target sentuh
 * dengan efek tekan dan terbaca sebagai tombol oleh TalkBack.
 */
@Composable
fun SiagaCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = SiagaSurface,
    borderColor: Color = SiagaOutline,
    contentPadding: Dp = SiagaSpace.m,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = MaterialTheme.shapes.medium
    val border = BorderStroke(1.dp, borderColor)
    val inner: @Composable () -> Unit = {
        Column(Modifier.padding(contentPadding), content = content)
    }
    if (onClick != null) {
        Surface(onClick = onClick, modifier = modifier.fillMaxWidth(), shape = shape, color = containerColor, border = border, content = inner)
    } else {
        Surface(modifier = modifier.fillMaxWidth(), shape = shape, color = containerColor, border = border, content = inner)
    }
}

enum class SiagaButtonStyle {
    /** Aksi utama layar (merah). Maksimal satu per layar. */
    Primary,

    /** Aksi pendamping (bergaris). */
    Secondary,

    /** Aksi ringan (teks saja), mis. "Nanti saja". */
    Quiet,
}

/**
 * Tombol SIGAP. Primary minimal 56dp tinggi, lainnya minimal 48dp, dan teksnya
 * boleh membungkus ke baris kedua kalau ukuran font HP diperbesar.
 */
@Composable
fun SiagaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: SiagaButtonStyle = SiagaButtonStyle.Primary,
    enabled: Boolean = true,
    @DrawableRes iconRes: Int? = null,
) {
    val label: @Composable () -> Unit = {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            if (iconRes != null) {
                Icon(painterResource(iconRes), contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(SiagaSpace.xs))
            }
            Text(text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
        }
    }
    val padding = PaddingValues(horizontal = SiagaSpace.l, vertical = SiagaSpace.s)
    when (style) {
        SiagaButtonStyle.Primary -> Button(
            onClick = onClick,
            enabled = enabled,
            shape = MaterialTheme.shapes.medium,
            colors = ButtonDefaults.buttonColors(
                containerColor = SiagaRed,
                contentColor = Color.White,
                disabledContainerColor = SiagaSurfaceHigh,
                disabledContentColor = SiagaTextTertiary,
            ),
            contentPadding = padding,
            modifier = modifier.heightIn(min = PrimaryButtonHeight),
        ) { label() }

        SiagaButtonStyle.Secondary -> OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, if (enabled) SiagaTextTertiary else SiagaOutline),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = SiagaSurfaceHigh,
                contentColor = SiagaTextPrimary,
                disabledContentColor = SiagaTextTertiary,
            ),
            // Lebih rapat dari Primary: tombol Secondary sering berdampingan.
            contentPadding = PaddingValues(horizontal = SiagaSpace.m, vertical = SiagaSpace.s),
            modifier = modifier.heightIn(min = MinTouchTarget),
        ) { label() }

        SiagaButtonStyle.Quiet -> TextButton(
            onClick = onClick,
            enabled = enabled,
            shape = MaterialTheme.shapes.medium,
            colors = ButtonDefaults.textButtonColors(contentColor = SiagaTextSecondary),
            contentPadding = padding,
            modifier = modifier.heightIn(min = MinTouchTarget),
        ) { label() }
    }
}

/**
 * Status pendek berupa titik warna + teks (warna tidak pernah jadi satu-satunya
 * penanda). Kalau [onClick] diisi, area sentuhnya otomatis minimal 48dp.
 */
@Composable
fun SiagaStatusPill(
    label: String,
    dotColor: Color,
    modifier: Modifier = Modifier,
    @DrawableRes iconRes: Int? = null,
    onClick: (() -> Unit)? = null,
) {
    val content: @Composable () -> Unit = {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = SiagaSpace.s, vertical = 6.dp),
        ) {
            if (iconRes != null) {
                Icon(painterResource(iconRes), contentDescription = null, tint = dotColor, modifier = Modifier.size(14.dp))
            } else {
                Box(Modifier.size(8.dp).background(dotColor, CircleShape))
            }
            Spacer(Modifier.width(SiagaSpace.xs))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = SiagaTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
    val shape = MaterialTheme.shapes.small
    val border = BorderStroke(1.dp, SiagaOutline)
    if (onClick != null) {
        Surface(onClick = onClick, modifier = modifier, shape = shape, color = SiagaSurface, border = border, content = content)
    } else {
        Surface(modifier = modifier, shape = shape, color = SiagaSurface, border = border, content = content)
    }
}

/** Label kecil di atas isi kartu, mis. "Instruksi". */
@Composable
fun SiagaOverline(text: String, color: Color, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = color,
        modifier = modifier,
    )
}

/** Keadaan kosong / gagal: judul, penjelasan, dan aksi opsional di tengah area. */
@Composable
fun SiagaEmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier.padding(horizontal = SiagaSpace.page),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = SiagaTextPrimary, textAlign = TextAlign.Center)
        Spacer(Modifier.height(SiagaSpace.xs))
        Text(message, style = MaterialTheme.typography.bodyMedium, color = SiagaTextSecondary, textAlign = TextAlign.Center)
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(SiagaSpace.l))
            SiagaButton(actionLabel, onAction, style = SiagaButtonStyle.Secondary)
        }
    }
}

/**
 * true kalau user mematikan animasi di Opsi Pengembang / Aksesibilitas
 * ("Hapus animasi"). Animasi dekoratif harus berhenti saat ini true.
 */
@Composable
fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    return remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
}

/**
 * Menahan layar tetap menyala selama [enabled] true. Dipakai saat merekam dan
 * menunggu jawaban AI: layar yang meredup di tengah darurat memaksa user
 * membuka kunci lagi.
 */
@Composable
fun KeepScreenOn(enabled: Boolean) {
    val view = LocalView.current
    DisposableEffect(enabled) {
        view.keepScreenOn = enabled
        onDispose { view.keepScreenOn = false }
    }
}

/**
 * Ciri khas SIGAP: jarak ditulis seperti papan penunjuk jalan, angka rata
 * (tabular) dengan satuan kecil di sebelahnya, mis. "2,2 km". Dipakai di
 * Faskes dan kartu kritis supaya jarak ke RS selalu terbaca sekilas.
 *
 * @param large true untuk RS terdekat / kartu kritis (angka besar).
 */
@Composable
fun SiagaDistance(
    value: String,
    unit: String,
    modifier: Modifier = Modifier,
    large: Boolean = false,
    color: Color = SiagaTextPrimary,
) {
    val numberStyle = (if (large) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleMedium)
        .copy(fontFeatureSettings = "tnum")
    val unitStyle = if (large) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.labelMedium
    Row(
        verticalAlignment = Alignment.Bottom,
        modifier = modifier.semantics(mergeDescendants = true) { contentDescription = "Jarak $value $unit" },
    ) {
        Text(value, style = numberStyle, color = color, maxLines = 1)
        Spacer(Modifier.width(SiagaSpace.xxs))
        Text(
            unit,
            style = unitStyle,
            color = SiagaTextSecondary,
            maxLines = 1,
            modifier = Modifier.padding(bottom = if (large) 3.dp else 1.dp),
        )
    }
}

/** "800 m" di bawah 1 km, "4,2 km" di bawah 10 km, "15 km" selebihnya. */
fun formatDistanceKm(km: Double): Pair<String, String> {
    val id = java.util.Locale.forLanguageTag("id-ID")
    return when {
        km < 1 -> "${(km * 1000).toInt() / 50 * 50}" to "m"
        km < 10 -> String.format(id, "%.1f", km) to "km"
        else -> String.format(id, "%.0f", km) to "km"
    }
}

/** Pecah teks jarak dari server ("2 km", "2.5 km") jadi angka dan satuan. */
fun splitDistanceText(text: String): Pair<String, String>? {
    val match = Regex("""^\s*([\d.,]+)\s*([a-zA-Z]+)\s*$""").find(text) ?: return null
    return match.groupValues[1].replace('.', ',') to match.groupValues[2]
}
