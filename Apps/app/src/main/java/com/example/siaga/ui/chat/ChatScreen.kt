package com.example.siaga.ui.chat

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.telecom.TelecomManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.siaga.R
import com.example.siaga.data.EmergencyContactsPreferences
import com.example.siaga.data.model.EmergencyState
import com.example.siaga.data.model.Hospital
import com.example.siaga.ui.components.KeepScreenOn
import com.example.siaga.ui.components.SiagaBackdrop
import com.example.siaga.ui.components.SiagaButton
import com.example.siaga.ui.components.SiagaButtonStyle
import com.example.siaga.ui.components.SiagaCard
import com.example.siaga.ui.components.SiagaOverline
import com.example.siaga.ui.components.splitDistanceText
import com.example.siaga.ui.components.SiagaDistance
import com.example.siaga.ui.components.SiagaStatusPill
import com.example.siaga.ui.components.rememberReduceMotion
import com.example.siaga.ui.theme.MinTouchTarget
import com.example.siaga.ui.theme.SiagaAmber
import com.example.siaga.ui.theme.SiagaOutline
import com.example.siaga.ui.theme.SiagaOverlayScrim
import com.example.siaga.ui.theme.SiagaRed
import com.example.siaga.ui.theme.SiagaRedContainer
import com.example.siaga.ui.theme.SiagaRedText
import com.example.siaga.ui.theme.SiagaSpace
import com.example.siaga.ui.theme.SiagaSurface
import com.example.siaga.ui.theme.SiagaTeal
import com.example.siaga.ui.theme.SiagaTextPrimary
import com.example.siaga.ui.theme.SiagaTextSecondary
import com.example.siaga.ui.theme.SiagaTextTertiary
import kotlinx.coroutines.delay

/**
 * true  = langsung menelepon saat kondisi kritis (butuh izin CALL_PHONE).
 * false = cuma membuka dialer yang sudah terisi nomor.
 *
 * Catatan: dengan true, setiap respon CRITICAL benar-benar melakukan panggilan.
 * Nomor tujuannya diatur di backend (DEMO_PHONE).
 */
private const val AUTO_CALL = true

/** Di bawah tinggi ini (mis. HP 5 inci atau keyboard terbuka) tata letak dipadatkan. */
private val CompactHeight = 560.dp

/**
 * Layar darurat utama.
 *
 * Tata letaknya berbasis Column + weight, bukan koordinat Figma absolut:
 * headline di atas, tombol mic mengisi sisa ruang di tengah (ukurannya
 * menyesuaikan layar), lalu kartu jawaban di bawah. Jadi tidak ada yang
 * bertumpuk di HP pendek, saat ukuran font diperbesar, atau saat keyboard
 * terbuka.
 */
@Composable
fun ChatScreen(
    viewModel: ChatViewModel,
    bottomBar: @Composable () -> Unit,
    startListening: Boolean = false,
    onOpenEmergencyContacts: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsState()
    val voiceLevel = viewModel.voiceLevel.collectAsState()
    val context = LocalContext.current
    val emergencyContacts by remember { EmergencyContactsPreferences(context).contacts }
        .collectAsState(initial = emptyList())
    var showFamilySheet by rememberSaveable { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current

    val locationPermissions = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION,
    )

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants.values.any { it }) viewModel.onLocationPermissionGranted()
        else viewModel.onLocationPermissionDenied()
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> if (!granted) viewModel.onMicPermissionDenied() }

    fun hasPermission(permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    fun placeCall(phoneNumber: String) {
        val uri = Uri.fromParts("tel", phoneNumber, null)
        if (AUTO_CALL && hasPermission(Manifest.permission.CALL_PHONE)) {
            // TelecomManager, bukan Intent.ACTION_CALL: kalau di HP ada lebih
            // dari satu aplikasi telepon, ACTION_CALL memunculkan dialog
            // "buka pakai aplikasi apa" dan panggilannya jadi tidak otomatis.
            try {
                context.getSystemService(TelecomManager::class.java)?.placeCall(uri, Bundle())
                return
            } catch (_: SecurityException) {
            }
        }
        context.startActivity(Intent(Intent.ACTION_DIAL, uri))
    }

    fun startTalking() {
        if (hasPermission(Manifest.permission.RECORD_AUDIO)) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            viewModel.startVoiceInput()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    fun stopTalking() {
        if (uiState.isListening) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        viewModel.stopVoiceInput()
    }

    // Izin telepon TIDAK diminta di sini. Semua izin dikumpulkan di onboarding,
    // jauh sebelum darurat. Kalau dilewati, panggilan turun jadi buka dialer.
    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is ChatEffect.PlaceCall -> placeCall(effect.phoneNumber)
                is ChatEffect.RequestLocation ->
                    if (locationPermissions.any(::hasPermission)) {
                        viewModel.onLocationPermissionGranted()
                    } else {
                        locationPermissionLauncher.launch(locationPermissions)
                    }
            }
        }
    }

    // Durasi rekaman untuk penghitung di kartu transkrip
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    LaunchedEffect(uiState.isListening) {
        elapsedSeconds = 0
        while (uiState.isListening) {
            delay(1_000)
            elapsedSeconds++
        }
    }

    // Jalan alternatif kalau tidak bisa bicara (izin mic ditolak, tempat ramai,
    // atau korban tidak boleh terdengar).
    var showTypedInput by rememberSaveable { mutableStateOf(false) }

    // Dibuka dari widget SOS: mic langsung menyala tanpa perlu ditahan.
    var widgetLaunchHandled by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(startListening) {
        if (startListening && !widgetLaunchHandled) {
            widgetLaunchHandled = true
            startTalking()
        }
    }

    // Layar jangan meredup selama darurat sedang berjalan.
    KeepScreenOn(uiState.isListening || uiState.isAnalyzing || uiState.crashCountdown != null)

    val lastAi = uiState.messages.lastOrNull { it.sender == Sender.AI }
    val isCritical = lastAi?.state == EmergencyState.CRITICAL
    // Pesan sistem (info/error) yang muncul SETELAH jawaban AI terakhir.
    val latestSystem = uiState.messages.lastOrNull()?.takeIf { it.sender == Sender.SYSTEM }
    val lastUserText = uiState.messages.lastOrNull { it.sender == Sender.USER }?.text

    SiagaBackdrop(glow = if (uiState.isListening || isCritical) SiagaRed else SiagaRed.copy(alpha = 0.6f)) {
        Column(Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .statusBarsPadding(),
            ) {
                TopBar(
                    status = uiState.connectionStatus,
                    locationLabel = uiState.locationLabel,
                    onRetry = viewModel::retryConnection,
                )

                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = SiagaSpace.page),
                ) {
                    val compact = maxHeight < CompactHeight
                    // Kartu jawaban boleh tinggi, tapi mic harus tetap kelihatan.
                    // Saat kritis kartu berisi instruksi, RS, info untuk petugas,
                    // dan tombol telepon; mic (yang ikut mengecil) mengalah.
                    // Di layar pendek tetap 42%: lebih dari itu mic dan tombol
                    // "Kabari keluarga" terdorong keluar layar. Isi kartu scroll.
                    // Layar pendek + kondisi kritis: instruksi lebih penting dari
                    // tombol Untuk saya/Orang lain (baru berguna untuk laporan
                    // berikutnya), jadi tombol itu disembunyikan dan ruangnya
                    // dipakai kartu.
                    val focusOnResponse = compact && isCritical && lastAi != null && !uiState.isListening
                    val cardMaxHeight = maxHeight * when {
                        focusOnResponse -> 0.54f
                        compact -> 0.42f
                        isCritical -> 0.56f
                        else -> 0.4f
                    }

                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Spacer(Modifier.height(if (compact) SiagaSpace.xs else SiagaSpace.m))
                        StatusHeadline(uiState, isCritical, lastAi != null, compact)
                        if (!focusOnResponse) {
                            Spacer(Modifier.height(if (compact) SiagaSpace.xs else SiagaSpace.s))
                            ReporterToggle(
                                forSelf = uiState.forSelf,
                                enabled = !uiState.isListening && !uiState.isAnalyzing,
                                onChange = viewModel::setForSelf,
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center,
                        ) {
                            // Di mode fokus mic tidak muat (jadi titik); laporan
                            // lanjutan tetap bisa lewat "Ketik".
                            if (!focusOnResponse) {
                                MicButton(
                                    isListening = uiState.isListening,
                                    voiceLevel = voiceLevel,
                                    onPressStart = ::startTalking,
                                    onPressEnd = ::stopTalking,
                                    onToggle = { if (uiState.isListening) stopTalking() else startTalking() },
                                )
                            }
                        }

                        // Satu baris aksi di bawah mic: Batal saat merekam,
                        // Ketik saat diam. Tingginya tetap, jadi mic tidak loncat.
                        Box(Modifier.heightIn(min = MinTouchTarget), contentAlignment = Alignment.Center) {
                            when {
                                uiState.isListening -> SiagaButton(
                                    text = "Batal, jangan kirim",
                                    onClick = viewModel::cancelVoiceInput,
                                    style = SiagaButtonStyle.Quiet,
                                )
                                !showTypedInput -> SiagaButton(
                                    text = "Tidak bisa bicara? Ketik",
                                    onClick = { showTypedInput = true },
                                    style = SiagaButtonStyle.Quiet,
                                    iconRes = R.drawable.ic_keyboard,
                                )
                            }
                        }

                        Spacer(Modifier.height(SiagaSpace.xs))

                        ResponseArea(
                            uiState = uiState,
                            lastAi = lastAi,
                            isCritical = isCritical,
                            latestSystem = latestSystem,
                            lastUserText = lastUserText,
                            elapsedSeconds = elapsedSeconds,
                            maxHeight = cardMaxHeight,
                            onCall = ::placeCall,
                            onNotifyFamily = { showFamilySheet = true },
                        )

                        Spacer(Modifier.height(SiagaSpace.s))
                    }
                }
            }

            if (showTypedInput) {
                TypedInputBar(
                    onSend = {
                        viewModel.sendMessage(it)
                        showTypedInput = false
                    },
                    onClose = { showTypedInput = false },
                )
            } else {
                bottomBar()
            }
        }

        if (showFamilySheet) {
            LaunchedEffect(Unit) { viewModel.ensureLocationForFamily() }
            FamilyNotifySheet(
                contacts = emergencyContacts,
                message = familyMessage(
                    report = lastUserText,
                    hospitalName = lastAi?.hospital?.name,
                    latitude = uiState.lastLatitude,
                    longitude = uiState.lastLongitude,
                ),
                onAddContacts = {
                    showFamilySheet = false
                    onOpenEmergencyContacts()
                },
                onDismiss = { showFamilySheet = false },
            )
        }

        uiState.crashCountdown?.let { seconds ->
            CrashCountdownOverlay(seconds = seconds, onCancel = viewModel::cancelCrashCountdown)
        }
    }
}

/** Merek, lokasi, dan status koneksi. */
@Composable
private fun TopBar(
    status: ConnectionStatus,
    locationLabel: String?,
    onRetry: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = SiagaSpace.page, vertical = SiagaSpace.xs),
    ) {
        Text(
            text = "S!GAP",
            style = MaterialTheme.typography.titleSmall,
            color = SiagaTextPrimary,
            modifier = Modifier.semantics { contentDescription = "SIGAP" },
        )
        Spacer(Modifier.width(SiagaSpace.s))

        // Status koneksi selalu tampil utuh; pill lokasi yang mengalah
        // (dipotong "…") kalau layar sempit atau font diperbesar.
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (locationLabel != null) {
                SiagaStatusPill(
                    label = locationLabel,
                    dotColor = SiagaTextSecondary,
                    iconRes = R.drawable.ic_perm_location,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Spacer(Modifier.width(SiagaSpace.xs))
            }

            when (status) {
                ConnectionStatus.CONNECTED -> SiagaStatusPill("Terhubung", SiagaTeal)
                ConnectionStatus.CONNECTING -> SiagaStatusPill("Menghubungkan…", SiagaAmber)
                ConnectionStatus.DISCONNECTED -> SiagaStatusPill(
                    label = "Terputus · Coba lagi",
                    dotColor = SiagaRedText,
                    iconRes = R.drawable.ic_refresh,
                    onClick = onRetry,
                )
            }
        }
    }
}

/** Judul besar + petunjuk, berubah mengikuti state. Diumumkan TalkBack saat berubah. */
@Composable
private fun StatusHeadline(uiState: ChatUiState, isCritical: Boolean, hasAnswer: Boolean, compact: Boolean) {
    val (title, subtitle) = when {
        uiState.isListening -> "Mendengarkan…" to "Bicara dengan jelas. Lepas tombol untuk mengirim."
        uiState.isAnalyzing -> "Menganalisis…" to "Tunggu sebentar, instruksi segera muncul."
        isCritical -> "Kondisi kritis" to "Ikuti instruksi di bawah. Kami menghubungkan rumah sakit."
        hasAnswer -> "Ikuti instruksinya" to "Tahan tombol lagi untuk menjawab atau menambah info."
        uiState.connectionStatus == ConnectionStatus.DISCONNECTED ->
            "Belum terhubung" to "Periksa internet, lalu tap “Coba lagi” di atas. Darurat berat: telepon 119."
        else -> "Siap membantu" to "Tahan tombol merah, lalu ceritakan kondisinya."
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
    ) {
        Text(
            text = title,
            style = if (compact) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.headlineMedium,
            color = if (isCritical && !uiState.isListening) SiagaRedText else SiagaTextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(Modifier.height(SiagaSpace.xs))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = SiagaTextSecondary,
            textAlign = TextAlign.Center,
            maxLines = if (compact) 2 else 3,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Tombol SOS: tahan untuk bicara.
 *
 * Ukurannya mengikuti ruang yang tersisa (140–280dp). Semua animasi dibaca di
 * fase gambar (drawBehind / graphicsLayer), jadi saat merekam yang digambar
 * ulang hanya cincinnya — layar tidak disusun ulang tiap frame. Animasi denyut
 * dimatikan kalau user memilih "Hapus animasi".
 *
 * Untuk TalkBack, tahan-lalu-lepas sulit dilakukan, jadi tombol ini juga punya
 * aksi ketuk: ketuk dua kali untuk mulai, ketuk dua kali lagi untuk kirim.
 */
@Composable
private fun MicButton(
    isListening: Boolean,
    voiceLevel: State<Float>,
    onPressStart: () -> Unit,
    onPressEnd: () -> Unit,
    onToggle: () -> Unit,
) {
    val reduceMotion = rememberReduceMotion()
    var pressed by remember { mutableStateOf(false) }
    val pressScale by animateFloatAsState(if (pressed) 0.94f else 1f, tween(120), label = "micPress")

    val pulse = if (isListening && !reduceMotion) {
        rememberInfiniteTransition(label = "micPulse").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1_400, easing = LinearEasing), RepeatMode.Restart),
            label = "micPulseProgress",
        )
    } else {
        null
    }

    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val ring: Dp = min(maxWidth, maxHeight).coerceIn(140.dp, 280.dp)
        val badge = ring * 0.66f
        // Warna dibaca di sini (konteks composable), bukan di dalam drawBehind.
        val red = SiagaRed
        val outline = SiagaOutline

        Box(
            modifier = Modifier
                .size(ring)
                .drawBehind {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val outer = size.minDimension / 2f
                    val badgeRadius = outer * 0.66f
                    val restColor = if (isListening) red.copy(alpha = 0.45f) else outline

                    // Cincin statis
                    drawCircle(restColor, radius = outer - 1.dp.toPx(), center = center, style = Stroke(1.5.dp.toPx()))
                    drawCircle(restColor, radius = outer * 0.83f, center = center, style = Stroke(1.dp.toPx()))

                    if (isListening) {
                        // Cincin level suara: makin keras, makin lebar.
                        val level = voiceLevel.value
                        drawCircle(
                            color = red.copy(alpha = 0.22f),
                            radius = badgeRadius + (outer - badgeRadius) * (0.15f + 0.85f * level),
                            center = center,
                        )
                        // Denyut keluar dari tepi tombol.
                        pulse?.let {
                            val p = it.value
                            drawCircle(
                                color = red.copy(alpha = 0.5f * (1f - p)),
                                radius = badgeRadius + (outer - badgeRadius) * p,
                                center = center,
                                style = Stroke(2.dp.toPx()),
                            )
                        }
                    }
                }
                .semantics {
                    role = Role.Button
                    contentDescription = if (isListening) {
                        "Sedang merekam laporan. Ketuk dua kali untuk berhenti dan mengirim."
                    } else {
                        "Tombol darurat. Tahan untuk bicara, atau ketuk dua kali untuk mulai merekam."
                    }
                    onClick(label = if (isListening) "kirim laporan" else "mulai merekam") {
                        onToggle()
                        true
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            pressed = true
                            onPressStart()
                            try {
                                tryAwaitRelease()
                            } finally {
                                pressed = false
                                onPressEnd()
                            }
                        },
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.mic_badge),
                contentDescription = null,
                modifier = Modifier
                    .size(badge)
                    .graphicsLayer {
                        scaleX = pressScale
                        scaleY = pressScale
                    },
            )
        }
    }
}

/** Kartu di bawah mic: transkrip, proses analisis, instruksi AI, atau kartu RS. */
@Composable
private fun ResponseArea(
    uiState: ChatUiState,
    lastAi: ChatMessage?,
    isCritical: Boolean,
    latestSystem: ChatMessage?,
    lastUserText: String?,
    elapsedSeconds: Int,
    maxHeight: Dp,
    onCall: (String) -> Unit,
    onNotifyFamily: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(SiagaSpace.xs)) {
        when {
            uiState.isListening -> TranscriptCard(uiState.partialTranscript, elapsedSeconds, maxHeight)
            uiState.isAnalyzing -> AnalyzingCard(lastUserText)
            else -> {
                latestSystem?.let { SystemNotice(it) }
                if (lastAi != null) {
                    val hospital = lastAi.hospital
                    // Ringkasan medis hanya relevan kalau pasiennya pemilik HP.
                    val medical = uiState.medicalSummary.takeIf { uiState.lastReportForSelf }
                    if (isCritical && hospital != null) {
                        CriticalCard(lastAi.text, hospital, medical, maxHeight - 56.dp, onCall)
                    } else {
                        InstructionCard(lastAi.text, isCritical, maxHeight - 56.dp)
                    }
                    // "Kabari keluarga" hanya untuk laporan pemilik HP sendiri:
                    // keluarga yang tersimpan adalah keluarga pemilik HP.
                    if (uiState.lastReportForSelf) {
                        SiagaButton(
                            text = "Kabari keluarga",
                            onClick = onNotifyFamily,
                            style = SiagaButtonStyle.Secondary,
                            iconRes = R.drawable.ic_group,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TranscriptCard(text: String?, elapsedSeconds: Int, maxHeight: Dp) {
    SiagaCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SiagaOverline("Yang kami dengar", SiagaTextTertiary, Modifier.weight(1f))
            Box(Modifier.size(8.dp).background(SiagaRedText, CircleShape))
            Spacer(Modifier.width(SiagaSpace.xs))
            Text(
                text = "%02d:%02d".format(elapsedSeconds / 60, elapsedSeconds % 60),
                style = MaterialTheme.typography.labelMedium,
                color = SiagaRedText,
                modifier = Modifier.semantics { contentDescription = "Durasi rekaman $elapsedSeconds detik" },
            )
        }
        Spacer(Modifier.height(SiagaSpace.xs))
        Text(
            text = text ?: "Mulai bicara…",
            style = MaterialTheme.typography.bodyLarge,
            color = if (text != null) SiagaTextPrimary else SiagaTextTertiary,
            modifier = Modifier
                .heightIn(max = maxHeight)
                .verticalScroll(rememberScrollState()),
        )
    }
}

@Composable
private fun AnalyzingCard(lastUserText: String?) {
    SiagaCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(color = SiagaTeal, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(SiagaSpace.s))
            Text("Menganalisis laporanmu…", style = MaterialTheme.typography.bodyMedium, color = SiagaTextPrimary)
        }
        if (lastUserText != null) {
            Spacer(Modifier.height(SiagaSpace.xs))
            Text(
                text = "“$lastUserText”",
                style = MaterialTheme.typography.bodySmall,
                color = SiagaTextSecondary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun InstructionCard(text: String, isCritical: Boolean, maxHeight: Dp) {
    SiagaCard(
        containerColor = if (isCritical) SiagaRedContainer else SiagaSurface,
        borderColor = if (isCritical) SiagaRed else SiagaOutline,
    ) {
        SiagaOverline(
            text = if (isCritical) "Kondisi kritis" else "Instruksi",
            color = if (isCritical) SiagaRedText else SiagaTeal,
        )
        Spacer(Modifier.height(SiagaSpace.xs))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = SiagaTextPrimary,
            modifier = Modifier
                .heightIn(max = maxHeight)
                .verticalScroll(rememberScrollState()),
        )
    }
}

/**
 * Kondisi kritis + RS ditemukan. Tombol telepon sengaja DI LUAR area gulir,
 * jadi selalu kelihatan berapa pun panjang instruksinya.
 */
@Composable
private fun CriticalCard(
    instruction: String,
    hospital: Hospital,
    medicalSummary: String?,
    maxHeight: Dp,
    onCall: (String) -> Unit,
) {
    SiagaCard(containerColor = SiagaRedContainer, borderColor = SiagaRed) {
        Column(
            modifier = Modifier
                .heightIn(max = maxHeight - 72.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            SiagaOverline("Kondisi kritis", SiagaRedText)
            Spacer(Modifier.height(SiagaSpace.xs))
            Text(instruction, style = MaterialTheme.typography.bodyLarge, color = SiagaTextPrimary)
            Spacer(Modifier.height(SiagaSpace.m))
            val distance = splitDistanceText(hospital.distance)
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text("Rumah sakit terdekat", style = MaterialTheme.typography.labelMedium, color = SiagaTextSecondary)
                    Text(hospital.name, style = MaterialTheme.typography.titleMedium, color = SiagaTextPrimary)
                    Text(
                        text = if (distance == null && hospital.distance.isNotBlank()) {
                            "${hospital.address} • ${hospital.distance}"
                        } else {
                            hospital.address
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = SiagaTextSecondary,
                    )
                }
                if (distance != null) {
                    Spacer(Modifier.width(SiagaSpace.s))
                    SiagaDistance(value = distance.first, unit = distance.second, large = true)
                }
            }
            // Panggilan ke RS adalah telepon biasa (suara AI tidak bisa masuk),
            // jadi ringkasan ditampilkan untuk dibacakan user/orang di sekitar.
            if (medicalSummary != null) {
                Spacer(Modifier.height(SiagaSpace.m))
                SiagaOverline("Sampaikan ke petugas RS", SiagaRedText)
                Spacer(Modifier.height(SiagaSpace.xxs))
                Text(medicalSummary, style = MaterialTheme.typography.bodyMedium, color = SiagaTextPrimary)
            }
        }
        Spacer(Modifier.height(SiagaSpace.s))
        SiagaButton(
            text = "Telepon ${hospital.phone}",
            onClick = { onCall(hospital.phone) },
            iconRes = R.drawable.ic_call,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Info / error dari aplikasi (izin ditolak, GPS gagal, laporan dibatalkan). */
@Composable
private fun SystemNotice(message: ChatMessage) {
    val color = if (message.isError) SiagaRedText else SiagaTextSecondary
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
    ) {
        if (message.isError) {
            Icon(
                painter = painterResource(R.drawable.ic_warning),
                contentDescription = "Peringatan",
                tint = color,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(18.dp),
            )
            Spacer(Modifier.width(SiagaSpace.xs))
        }
        Text(message.text, style = MaterialTheme.typography.bodySmall, color = color)
    }
}

/**
 * Input ketik. Menempel di atas keyboard (dan di atas bar navigasi sistem
 * saat keyboard tertutup), langsung fokus begitu dibuka.
 */
@Composable
private fun TypedInputBar(onSend: (String) -> Unit, onClose: () -> Unit) {
    var input by rememberSaveable { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    fun send() {
        if (input.isNotBlank()) {
            onSend(input)
            input = ""
        }
    }

    Surface(color = SiagaSurface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
                .padding(start = SiagaSpace.page, end = SiagaSpace.xs, top = SiagaSpace.s, bottom = SiagaSpace.s),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Contoh: ada orang pingsan di jalan", color = SiagaTextTertiary) },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = SiagaTextPrimary),
                    maxLines = 4,
                    shape = MaterialTheme.shapes.extraSmall,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Send,
                    ),
                    keyboardActions = KeyboardActions(onSend = { send() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SiagaTextSecondary,
                        unfocusedBorderColor = SiagaTextTertiary,
                        cursorColor = SiagaRedText,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focusRequester),
                )
                IconButton(onClick = ::send, enabled = input.isNotBlank()) {
                    Icon(
                        painter = painterResource(R.drawable.ic_send),
                        contentDescription = "Kirim laporan",
                        tint = if (input.isNotBlank()) SiagaRedText else SiagaTextTertiary,
                    )
                }
            }
            SiagaButton(
                text = "Tutup, pakai suara",
                onClick = onClose,
                style = SiagaButtonStyle.Quiet,
            )
        }
    }
}

/**
 * Muncul saat benturan keras terdeteksi.
 *
 * Menutup seluruh layar: aplikasi menelepon otomatis saat kritis, jadi user
 * harus sadar dan punya kesempatan membatalkan sebelum laporan terkirim.
 * Tombol batal dibuat besar dan berada di jangkauan jempol (bagian bawah).
 */
@Composable
private fun CrashCountdownOverlay(seconds: Int, onCancel: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SiagaOverlayScrim)
            // Telan semua sentuhan supaya tombol di bawahnya tidak tertekan
            .pointerInput(Unit) { detectTapGestures { } },
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = SiagaSpace.page, vertical = SiagaSpace.l),
        ) {
            Spacer(Modifier.weight(1f))
            Text(
                text = "Benturan terdeteksi",
                style = MaterialTheme.typography.headlineMedium,
                color = SiagaTextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() },
            )
            Spacer(Modifier.height(SiagaSpace.xs))
            Text(
                text = "Laporan darurat dikirim otomatis dalam",
                style = MaterialTheme.typography.bodyMedium,
                color = SiagaTextSecondary,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(SiagaSpace.l))
            Box(
                modifier = Modifier
                    .size(136.dp)
                    .border(3.dp, SiagaRed, CircleShape)
                    .semantics(mergeDescendants = true) {
                        liveRegion = LiveRegionMode.Assertive
                        contentDescription = "$seconds detik"
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "$seconds",
                    style = TextStyle(fontSize = 56.sp, fontWeight = FontWeight.Bold),
                    color = SiagaRedText,
                )
            }
            Spacer(Modifier.weight(1f))
            SiagaButton(
                text = "Saya tidak apa-apa, batalkan",
                onClick = onCancel,
                style = SiagaButtonStyle.Secondary,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp),
            )
            Spacer(Modifier.height(SiagaSpace.xs))
            Text(
                text = "Kalau tidak dibatalkan, laporan dan lokasimu dikirim.",
                style = MaterialTheme.typography.bodySmall,
                color = SiagaTextTertiary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

