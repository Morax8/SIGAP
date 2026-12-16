package com.example.siaga.ui.faskes

import android.Manifest
import android.app.Application
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.siaga.R
import com.example.siaga.data.HospitalRepository
import com.example.siaga.data.NearbyHospital
import com.example.siaga.data.location.LocationClient
import com.example.siaga.ui.components.SiagaBackdrop
import com.example.siaga.ui.components.SiagaButton
import com.example.siaga.ui.components.SiagaButtonStyle
import com.example.siaga.ui.components.SiagaCard
import com.example.siaga.ui.components.SiagaEmptyState
import com.example.siaga.ui.components.SiagaPageHeader
import com.example.siaga.ui.components.SiagaStatusPill
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.ui.text.style.TextOverflow
import com.example.siaga.ui.components.SiagaDistance
import com.example.siaga.ui.components.formatDistanceKm
import com.example.siaga.ui.theme.MinTouchTarget
import com.example.siaga.ui.theme.PrimaryButtonHeight
import androidx.compose.foundation.layout.heightIn
import com.example.siaga.ui.theme.SiagaSurfaceHigh
import com.example.siaga.ui.theme.SiagaTextTertiary
import com.example.siaga.ui.theme.SiagaAmber
import com.example.siaga.ui.theme.SiagaSpace
import com.example.siaga.ui.theme.SiagaTeal
import com.example.siaga.ui.theme.SiagaTextPrimary
import com.example.siaga.ui.theme.SiagaTextSecondary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class FaskesUiState(
    val hospitals: List<NearbyHospital> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    /** false = izin lokasi belum diberikan; daftar tampil tanpa filter jarak. */
    val hasLocationPermission: Boolean = true,
    /** true = lokasi berhasil dibaca, jadi daftar sudah difilter radius. */
    val usedLocation: Boolean = false,
)

class FaskesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = HospitalRepository()
    private val locationClient = LocationClient(application)

    private val _uiState = MutableStateFlow(FaskesUiState())
    val uiState: StateFlow<FaskesUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        val permitted = hasLocationPermission()
        _uiState.value = _uiState.value.copy(isLoading = true, error = null, hasLocationPermission = permitted)
        viewModelScope.launch {
            // Tanpa lokasi daftar tetap tampil (tanpa jarak) — jangan sampai kosong.
            val location = runCatching {
                if (permitted) locationClient.getCurrentLocation() else null
            }.getOrNull()

            runCatching { repository.fetchNearby(location?.latitude, location?.longitude) }
                .onSuccess {
                    _uiState.value = FaskesUiState(
                        hospitals = it,
                        isLoading = false,
                        hasLocationPermission = permitted,
                        usedLocation = location != null,
                    )
                }
                .onFailure {
                    _uiState.value = FaskesUiState(
                        isLoading = false,
                        error = "Periksa koneksi internet, lalu coba lagi.",
                        hasLocationPermission = permitted,
                    )
                }
        }
    }

    private fun hasLocationPermission(): Boolean =
        ContextCompat.checkSelfPermission(getApplication(), Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(getApplication(), Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
}

/**
 * Halaman Faskes: rumah sakit dalam jangkauan lokasi user (radius diatur
 * server per wilayah Jabodetabek), urut dari yang terdekat.
 */
@Composable
fun FaskesScreen(
    onCall: (String) -> Unit,
    bottomBar: @Composable () -> Unit,
    viewModel: FaskesViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { viewModel.load() }

    SiagaBackdrop(glow = SiagaTeal.copy(alpha = 0.5f), glowCenterY = 0.1f) {
        Column(Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .statusBarsPadding(),
            ) {
                SiagaPageHeader(
                    title = "Faskes terdekat",
                    subtitle = if (uiState.usedLocation) {
                        "Rumah sakit dalam jangkauan lokasimu, dari yang terdekat"
                    } else {
                        "Semua rumah sakit yang terdaftar di S!GAP"
                    },
                    action = {
                        IconButton(onClick = viewModel::load, enabled = !uiState.isLoading) {
                            Icon(
                                painter = painterResource(R.drawable.ic_refresh),
                                contentDescription = "Muat ulang daftar",
                                tint = SiagaTextSecondary,
                            )
                        }
                    },
                )

                Spacer(Modifier.height(SiagaSpace.m))

                when {
                    uiState.isLoading -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = SiagaTeal, strokeWidth = 2.dp)
                            Spacer(Modifier.height(SiagaSpace.s))
                            Text("Mencari rumah sakit…", color = SiagaTextSecondary)
                        }
                    }

                    uiState.error != null -> SiagaEmptyState(
                        title = "Gagal memuat daftar",
                        message = uiState.error!!,
                        actionLabel = "Coba lagi",
                        onAction = viewModel::load,
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                    )

                    uiState.hospitals.isEmpty() -> Column(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.Center,
                    ) {
                        SiagaEmptyState(
                            title = "Tidak ada rumah sakit di sekitarmu",
                            message = "Belum ada rumah sakit terdaftar dalam jangkauan lokasimu. " +
                                "Dalam keadaan darurat, telepon 119.",
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(SiagaSpace.l))
                        SiagaButton(
                            text = "Telepon 119",
                            onClick = { onCall("119") },
                            iconRes = R.drawable.ic_call,
                            modifier = Modifier
                                .padding(horizontal = SiagaSpace.page)
                                .fillMaxWidth(),
                        )
                    }

                    else -> LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(
                            start = SiagaSpace.page,
                            end = SiagaSpace.page,
                            bottom = SiagaSpace.m,
                        ),
                        verticalArrangement = Arrangement.spacedBy(SiagaSpace.s),
                    ) {
                        if (!uiState.hasLocationPermission) {
                            item {
                                LocationPrompt(onEnable = {
                                    locationLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION,
                                        )
                                    )
                                })
                            }
                        }
                        // RS terdekat jadi satu-satunya kartu yang menonjol (satu tombol
                        // merah di layar). Sisanya baris ringkas supaya layar tidak
                        // penuh tombol yang sama. Tanpa lokasi, urutan tidak berarti
                        // "terdekat", jadi semua tampil ringkas.
                        val nearest = uiState.hospitals.firstOrNull()
                            ?.takeIf { uiState.usedLocation && it.distanceKm != null }
                        if (nearest != null) {
                            item(key = "nearest") {
                                NearestHospitalCard(
                                    hospital = nearest,
                                    onCall = onCall,
                                    onRoute = { openRoute(context, nearest) },
                                )
                            }
                            if (uiState.hospitals.size > 1) {
                                item(key = "others-label") {
                                    Text(
                                        text = "Lainnya dalam jangkauan",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SiagaTextTertiary,
                                        modifier = Modifier.padding(top = SiagaSpace.s, bottom = SiagaSpace.xxs),
                                    )
                                }
                            }
                        }
                        val rest = if (nearest != null) uiState.hospitals.drop(1) else uiState.hospitals
                        items(rest, key = { "${it.name}|${it.latitude}" }) { hospital ->
                            HospitalRow(
                                hospital = hospital,
                                onCall = onCall,
                                onRoute = { openRoute(context, hospital) },
                            )
                        }
                    }
                }
            }

            bottomBar()
        }
    }
}

@Composable
private fun LocationPrompt(onEnable: () -> Unit) {
    SiagaCard {
        SiagaStatusPill(label = "Lokasi belum aktif", dotColor = SiagaAmber)
        Spacer(Modifier.height(SiagaSpace.s))
        Text(
            text = "Aktifkan lokasi supaya hanya rumah sakit terdekat yang tampil, lengkap dengan jaraknya.",
            style = MaterialTheme.typography.bodySmall,
            color = SiagaTextSecondary,
        )
        Spacer(Modifier.height(SiagaSpace.s))
        SiagaButton(
            text = "Aktifkan lokasi",
            onClick = onEnable,
            style = SiagaButtonStyle.Secondary,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** RS terdekat: jarak besar dan tombol Telepon utama (merah). */
@Composable
private fun NearestHospitalCard(
    hospital: NearbyHospital,
    onCall: (String) -> Unit,
    onRoute: () -> Unit,
) {
    SiagaCard {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text("Paling dekat", style = MaterialTheme.typography.labelSmall, color = SiagaTextSecondary)
                Spacer(Modifier.height(SiagaSpace.xxs))
                Text(hospital.name, style = MaterialTheme.typography.titleMedium, color = SiagaTextPrimary)
                Spacer(Modifier.height(SiagaSpace.xxs))
                Text(hospital.address, style = MaterialTheme.typography.bodySmall, color = SiagaTextSecondary)
            }
            hospital.distanceKm?.let { km ->
                Spacer(Modifier.width(SiagaSpace.s))
                val (value, unit) = formatDistanceKm(km)
                SiagaDistance(value = value, unit = unit, large = true)
            }
        }

        Spacer(Modifier.height(SiagaSpace.m))

        // Berdampingan; di HP sempit atau font besar ditumpuk supaya label utuh.
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val sideBySide = maxWidth >= 280.dp * LocalDensity.current.fontScale
            val callButton = @Composable { mod: Modifier ->
                SiagaButton(
                    text = "Telepon",
                    onClick = { onCall(hospital.phone) },
                    iconRes = R.drawable.ic_call,
                    modifier = mod.semantics { contentDescription = "Telepon ${hospital.name}, ${hospital.phone}" },
                )
            }
            val routeButton = @Composable { mod: Modifier ->
                SiagaButton(
                    text = "Rute",
                    onClick = onRoute,
                    style = SiagaButtonStyle.Secondary,
                    iconRes = R.drawable.ic_directions,
                    // Setinggi tombol utama supaya keduanya sejajar.
                    modifier = mod
                        .heightIn(min = PrimaryButtonHeight)
                        .semantics { contentDescription = "Buka rute ke ${hospital.name}" },
                )
            }
            if (sideBySide) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(SiagaSpace.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    callButton(Modifier.weight(1.4f))
                    routeButton(Modifier.weight(1f))
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(SiagaSpace.xs)) {
                    callButton(Modifier.fillMaxWidth())
                    routeButton(Modifier.fillMaxWidth())
                }
            }
        }
    }
}

/** RS lain: satu baris ringkas, aksi berupa tombol ikon 48dp berlabel TalkBack. */
@Composable
private fun HospitalRow(
    hospital: NearbyHospital,
    onCall: (String) -> Unit,
    onRoute: () -> Unit,
) {
    SiagaCard(contentPadding = SiagaSpace.s) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(
                Modifier
                    .weight(1f)
                    .padding(start = SiagaSpace.xxs),
            ) {
                Text(
                    hospital.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = SiagaTextPrimary,
                    // Nama RS jangan terpotong (di 360dp + font besar bisa 3 baris).
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(SiagaSpace.xxs))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    hospital.distanceKm?.let { km ->
                        val (value, unit) = formatDistanceKm(km)
                        SiagaDistance(value = value, unit = unit)
                        Spacer(Modifier.width(SiagaSpace.xs))
                    }
                    Text(
                        hospital.address,
                        style = MaterialTheme.typography.bodySmall,
                        color = SiagaTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.width(SiagaSpace.xs))
            RowAction(R.drawable.ic_call, "Telepon ${hospital.name}, ${hospital.phone}") { onCall(hospital.phone) }
            Spacer(Modifier.width(SiagaSpace.xxs))
            RowAction(R.drawable.ic_directions, "Buka rute ke ${hospital.name}", onRoute)
        }
    }
}

/** Tombol ikon 48dp di permukaan sedikit lebih terang, tanpa garis tepi. */
@Composable
private fun RowAction(iconRes: Int, label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = SiagaSurfaceHigh,
        modifier = Modifier
            .size(MinTouchTarget)
            .semantics { contentDescription = label },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = SiagaTextPrimary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/**
 * Buka rute di aplikasi peta mana pun yang terpasang (Google Maps, Waze, dll).
 * Kalau tidak ada aplikasi peta, buka Google Maps di browser.
 */
private fun openRoute(context: Context, hospital: NearbyHospital) {
    val coords = "${hospital.latitude},${hospital.longitude}"
    val geo = Uri.parse("geo:$coords?q=$coords(${Uri.encode(hospital.name)})")
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, geo))
    } catch (_: ActivityNotFoundException) {
        val web = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$coords")
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, web)) }
    }
}

