package com.example.siaga.ui.kontak

import android.app.Application
import android.util.Patterns
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.siaga.data.ContactData
import com.example.siaga.data.ContactPreferences
import com.example.siaga.ui.components.SiagaBackdrop
import com.example.siaga.ui.components.SiagaButton
import com.example.siaga.ui.components.SiagaCard
import com.example.siaga.ui.components.SiagaPageHeader
import com.example.siaga.ui.theme.SiagaRedText
import com.example.siaga.ui.theme.SiagaSpace
import com.example.siaga.ui.theme.SiagaTeal
import com.example.siaga.ui.theme.SiagaTextPrimary
import com.example.siaga.ui.theme.SiagaTextSecondary
import com.example.siaga.ui.theme.SiagaTextTertiary
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Tinggi frame desain, mengikuti layar SIAGA lainnya. */
private const val DESIGN_HEIGHT = 891.61f

/** Route layar form Data Diri (kontak darurat). */
const val ROUTE_KONTAK_DARURAT = "kontak_darurat"

/** Lama Snackbar "tersimpan" tampil sebelum layar ditutup kembali ke Riwayat. */
private const val SAVE_FEEDBACK_MS = 1_200L

/**
 * State form Data Diri. Tiap field punya nilai + error sendiri (String?), dan
 * [canSave] baru true kalau semua field terisi dan lolos validasi — ini yang
 * menahan tombol Simpan tetap disabled sampai form benar.
 */
data class KontakFormState(
    val fullName: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val fullNameError: String? = null,
    val phoneError: String? = null,
    val emailError: String? = null,
    val addressError: String? = null,
) {
    val canSave: Boolean
        get() = fullName.isNotBlank() && phone.isNotBlank() &&
            email.isNotBlank() && address.isNotBlank() &&
            fullNameError == null && phoneError == null &&
            emailError == null && addressError == null
}

/**
 * ViewModel form Data Diri. Mengikuti pola [com.example.siaga.ui.faskes.FaskesViewModel]
 * (AndroidViewModel + StateFlow), plus SharedFlow untuk event "tersimpan" sekali
 * jalan seperti `effects` di ChatViewModel.
 *
 * Scoped ke NavBackStackEntry layar ini, jadi state-nya selamat dari rotasi dan
 * hilang otomatis saat layar ditutup.
 */
class KontakViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = ContactPreferences(application)

    private val _uiState = MutableStateFlow(KontakFormState())
    val uiState: StateFlow<KontakFormState> = _uiState.asStateFlow()

    /** Event sekali jalan: dipancarkan setelah data berhasil disimpan. */
    private val _saved = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val saved: SharedFlow<Unit> = _saved

    init {
        // Pre-fill (skenario edit): muat data tersimpan sekali saja. Kalau belum
        // ada, field dibiarkan kosong. Error tidak disetel di sini supaya form
        // hasil muatan tidak langsung menampilkan error.
        viewModelScope.launch {
            val data = prefs.contact.first()
            _uiState.update {
                if (data == null) it
                else it.copy(
                    fullName = data.fullName,
                    phone = data.phone,
                    email = data.email,
                    address = data.address,
                )
            }
        }
    }

    fun onFullNameChange(value: String) =
        _uiState.update { it.copy(fullName = value, fullNameError = validateName(value)) }

    fun onPhoneChange(value: String) {
        // Tolak karakter non-numerik saat mengetik; hanya digit (dan '+' di awal
        // untuk format +62) yang diterima.
        val filtered = filterPhone(value)
        _uiState.update { it.copy(phone = filtered, phoneError = validatePhone(filtered)) }
    }

    fun onEmailChange(value: String) =
        _uiState.update { it.copy(email = value, emailError = validateEmail(value)) }

    fun onAddressChange(value: String) =
        _uiState.update { it.copy(address = value, addressError = validateAddress(value)) }

    /**
     * Validasi ulang semua field (termasuk yang belum pernah disentuh, supaya
     * field kosong ikut ditandai), lalu simpan kalau valid dan kabari UI.
     */
    fun save() {
        _uiState.update {
            it.copy(
                fullNameError = validateName(it.fullName),
                phoneError = validatePhone(it.phone),
                emailError = validateEmail(it.email),
                addressError = validateAddress(it.address),
            )
        }
        val s = _uiState.value
        if (!s.canSave) return
        viewModelScope.launch {
            prefs.save(
                ContactData(
                    fullName = s.fullName.trim(),
                    phone = s.phone.trim(),
                    email = s.email.trim(),
                    address = s.address.trim(),
                )
            )
            _saved.tryEmit(Unit)
        }
    }

    // ===== Validasi (dijalankan real-time tiap perubahan field) =====

    private fun validateName(value: String): String? =
        if (value.isBlank()) "Nama lengkap wajib diisi." else null

    private fun validatePhone(value: String): String? = when {
        value.isBlank() -> "Nomor HP wajib diisi."
        !PHONE_REGEX.matches(value) ->
            "Format tidak valid. Contoh: 081234567890 atau +6281234567890."
        else -> null
    }

    private fun validateEmail(value: String): String? = when {
        value.isBlank() -> "Email wajib diisi."
        !Patterns.EMAIL_ADDRESS.matcher(value).matches() -> "Format email tidak valid."
        else -> null
    }

    private fun validateAddress(value: String): String? =
        if (value.isBlank()) "Alamat wajib diisi." else null

    /** Sisakan digit, dan satu '+' di awal untuk format internasional (+62...). */
    private fun filterPhone(raw: String): String {
        val prefix = if (raw.startsWith("+")) "+" else ""
        return prefix + raw.filter { it.isDigit() }
    }

    private companion object {
        /** Nomor Indonesia: 08xx... atau +628xx... */
        val PHONE_REGEX = Regex("^(08[1-9][0-9]{6,10}|\\+628[1-9][0-9]{6,10})$")
    }
}

/**
 * Layar form Data Diri (kontak darurat), dibuka dari tombol "Data Diri" di
 * RiwayatScreen. Di-push di atas Riwayat, jadi punya tombol kembali dan tidak
 * menampilkan nav bar.
 *
 * Pesan error baru muncul setelah user meninggalkan field (atau menekan
 * Simpan), bukan di setiap ketikan — jadi user tidak dimarahi saat baru
 * mengetik "08".
 */
@Composable
fun KontakDaruratScreen(
    onBack: () -> Unit,
    viewModel: KontakViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    var showAllErrors by rememberSaveable { mutableStateOf(false) }

    // Setelah simpan sukses: tampilkan feedback singkat, lalu kembali ke Riwayat.
    LaunchedEffect(Unit) {
        viewModel.saved.collect {
            scope.launch {
                snackbarHostState.showSnackbar(message = "Data diri tersimpan.", duration = SnackbarDuration.Short)
            }
            delay(SAVE_FEEDBACK_MS)
            onBack()
        }
    }

    SiagaBackdrop(glow = SiagaTeal.copy(alpha = 0.4f), glowCenterY = 0.1f) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars)),
        ) {
            SiagaPageHeader(
                title = "Data Diri",
                subtitle = "Dipakai untuk mengenali dan menghubungimu saat keadaan darurat.",
                onBack = onBack,
            )

            Spacer(Modifier.height(SiagaSpace.m))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = SiagaSpace.page),
            ) {
                SiagaCard {
                    KontakField(
                        value = uiState.fullName,
                        onValueChange = viewModel::onFullNameChange,
                        label = "Nama lengkap",
                        error = uiState.fullNameError,
                        forceShowError = showAllErrors,
                        keyboardType = KeyboardType.Text,
                        capitalization = KeyboardCapitalization.Words,
                        onNext = { focusManager.moveFocus(FocusDirection.Down) },
                    )
                    Spacer(Modifier.height(SiagaSpace.s))
                    KontakField(
                        value = uiState.phone,
                        onValueChange = viewModel::onPhoneChange,
                        label = "Nomor HP",
                        hint = "Contoh: 081234567890",
                        error = uiState.phoneError,
                        forceShowError = showAllErrors,
                        keyboardType = KeyboardType.Phone,
                        onNext = { focusManager.moveFocus(FocusDirection.Down) },
                    )
                    Spacer(Modifier.height(SiagaSpace.s))
                    KontakField(
                        value = uiState.email,
                        onValueChange = viewModel::onEmailChange,
                        label = "Email",
                        error = uiState.emailError,
                        forceShowError = showAllErrors,
                        keyboardType = KeyboardType.Email,
                        onNext = { focusManager.moveFocus(FocusDirection.Down) },
                    )
                    Spacer(Modifier.height(SiagaSpace.s))
                    KontakField(
                        value = uiState.address,
                        onValueChange = viewModel::onAddressChange,
                        label = "Alamat",
                        error = uiState.addressError,
                        forceShowError = showAllErrors,
                        keyboardType = KeyboardType.Text,
                        capitalization = KeyboardCapitalization.Sentences,
                        isLast = true,
                        onNext = { focusManager.clearFocus() },
                        singleLine = false,
                        minLines = 2,
                    )
                }

                Spacer(Modifier.height(SiagaSpace.l))

                // Selalu bisa ditekan: kalau masih ada yang salah, semua pesan
                // error ditampilkan sekaligus supaya user tahu apa yang kurang.
                SiagaButton(
                    text = "Simpan",
                    onClick = {
                        showAllErrors = true
                        focusManager.clearFocus()
                        viewModel.save()
                    },
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(Modifier.height(SiagaSpace.l))
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
                .padding(bottom = SiagaSpace.m),
        )
    }
}

/**
 * Satu field form. Label selalu terlihat (bukan placeholder yang hilang saat
 * mengetik), batas field kontras >= 3:1, dan error tampil sebagai teks.
 */
@Composable
private fun KontakField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String?,
    forceShowError: Boolean,
    keyboardType: KeyboardType,
    onNext: () -> Unit,
    hint: String? = null,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
    isLast: Boolean = false,
    singleLine: Boolean = true,
    minLines: Int = 1,
) {
    var wasFocused by remember { mutableStateOf(false) }
    var touched by rememberSaveable { mutableStateOf(false) }
    val showError = error != null && (touched || forceShowError)

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = hint?.let { { Text(it, color = SiagaTextTertiary) } },
        isError = showError,
        supportingText = if (showError) {
            { Text(error!!, style = MaterialTheme.typography.bodySmall) }
        } else {
            null
        },
        singleLine = singleLine,
        minLines = minLines,
        textStyle = MaterialTheme.typography.bodyMedium.copy(color = SiagaTextPrimary),
        shape = MaterialTheme.shapes.extraSmall,
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            capitalization = capitalization,
            imeAction = if (isLast) ImeAction.Done else ImeAction.Next,
        ),
        keyboardActions = KeyboardActions(onNext = { onNext() }, onDone = { onNext() }),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = SiagaTextPrimary,
            unfocusedBorderColor = SiagaTextTertiary,
            cursorColor = SiagaRedText,
            focusedLabelColor = SiagaTextPrimary,
            unfocusedLabelColor = SiagaTextSecondary,
            errorBorderColor = SiagaRedText,
            errorCursorColor = SiagaRedText,
            errorLabelColor = SiagaRedText,
            errorSupportingTextColor = SiagaRedText,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { state ->
                if (wasFocused && !state.isFocused) touched = true
                wasFocused = state.isFocused
            },
    )
}
