package com.example.siaga.ui.profil

import android.app.Activity
import android.content.Intent
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.siaga.R
import com.example.siaga.data.EmergencyContact
import com.example.siaga.data.EmergencyContactsPreferences
import com.example.siaga.ui.components.SiagaButton
import com.example.siaga.ui.components.SiagaButtonStyle
import com.example.siaga.ui.components.SiagaCard
import com.example.siaga.ui.components.SiagaSubpage
import com.example.siaga.ui.components.SiagaTextField
import com.example.siaga.ui.theme.SiagaSpace
import com.example.siaga.ui.theme.SiagaSurface
import com.example.siaga.ui.theme.SiagaTextPrimary
import com.example.siaga.ui.theme.SiagaTextSecondary
import kotlinx.coroutines.launch

/**
 * Kontak darurat: maksimal 3 orang yang dikabari lewat "Kabari keluarga".
 *
 * Kontak bisa dipilih dari buku kontak HP. Pemilih kontak sistem memberi
 * akses sementara ke satu nomor yang dipilih, jadi app tidak butuh izin
 * READ_CONTACTS.
 */
@Composable
fun EmergencyContactsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { EmergencyContactsPreferences(context) }
    val contacts by prefs.contacts.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    // Form tambah/ubah. editingId null = kontak baru.
    var formOpen by rememberSaveable { mutableStateOf(false) }
    var editingId by rememberSaveable { mutableStateOf<String?>(null) }
    var name by rememberSaveable { mutableStateOf("") }
    var relation by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var showErrors by rememberSaveable { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<EmergencyContact?>(null) }

    fun openForm(contact: EmergencyContact?) {
        editingId = contact?.id
        name = contact?.name.orEmpty()
        relation = contact?.relation.orEmpty()
        phone = contact?.phone.orEmpty()
        showErrors = false
        formOpen = true
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val uri = result.data?.data
        if (result.resultCode != Activity.RESULT_OK || uri == null) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                    ContactsContract.CommonDataKinds.Phone.NUMBER,
                ),
                null, null, null,
            )?.use { c ->
                if (c.moveToFirst()) {
                    name = c.getString(0).orEmpty()
                    phone = c.getString(1).orEmpty()
                }
            }
        }
    }

    val nameError = if (showErrors && name.isBlank()) "Nama wajib diisi" else null
    val phoneDigits = phone.count { it.isDigit() }
    val phoneError = if (showErrors && phoneDigits !in 8..15) "Nomor HP tidak valid" else null

    fun saveForm() {
        showErrors = true
        if (name.isBlank() || phoneDigits !in 8..15) return
        val updated = EmergencyContact(
            id = editingId ?: EmergencyContact(name = "", relation = "", phone = "").id,
            name = name.trim(),
            relation = relation.trim(),
            phone = phone.trim(),
        )
        val list = if (editingId == null) contacts + updated else contacts.map { if (it.id == editingId) updated else it }
        scope.launch { prefs.save(list) }
        formOpen = false
    }

    if (formOpen) {
        SiagaSubpage(
            title = if (editingId == null) "Tambah kontak" else "Ubah kontak",
            onBack = { formOpen = false },
            bottom = { SiagaButton(text = "Simpan kontak", onClick = ::saveForm, modifier = Modifier.fillMaxWidth()) },
        ) {
            SiagaButton(
                text = "Pilih dari kontak HP",
                onClick = {
                    runCatching {
                        picker.launch(Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI))
                    }
                },
                style = SiagaButtonStyle.Secondary,
                iconRes = R.drawable.ic_group,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(SiagaSpace.xs))
            SiagaTextField(
                value = name,
                onValueChange = { name = it.take(60) },
                label = "Nama",
                error = nameError,
                capitalization = KeyboardCapitalization.Words,
            )
            SiagaTextField(
                value = relation,
                onValueChange = { relation = it.take(30) },
                label = "Hubungan (opsional)",
                placeholder = "Contoh: Ibu, Suami, Teman",
                capitalization = KeyboardCapitalization.Words,
            )
            SiagaTextField(
                value = phone,
                onValueChange = { v -> phone = v.filter { it.isDigit() || it in "+ -" }.take(20) },
                label = "Nomor HP",
                placeholder = "08xxxxxxxxxx",
                error = phoneError,
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Done,
                onImeAction = ::saveForm,
            )
        }
        return
    }

    SiagaSubpage(
        title = "Kontak darurat",
        subtitle = "Sampai ${EmergencyContactsPreferences.MAX_CONTACTS} orang. Muncul di \"Kabari keluarga\" " +
            "setelah kamu melapor untuk dirimu sendiri.",
        onBack = onBack,
        bottom = if (contacts.size < EmergencyContactsPreferences.MAX_CONTACTS) {
            {
                SiagaButton(
                    text = "Tambah kontak",
                    onClick = { openForm(null) },
                    iconRes = R.drawable.ic_person_add,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        } else {
            null
        },
    ) {
        if (contacts.isEmpty()) {
            SiagaCard {
                Text("Belum ada kontak darurat", style = MaterialTheme.typography.titleMedium, color = SiagaTextPrimary)
                Text(
                    "Tambahkan orang yang perlu tahu saat kamu dalam bahaya. Pesan dikirim lewat " +
                        "WhatsApp atau SMS, dan kamu sendiri yang menekan Kirim.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SiagaTextSecondary,
                )
            }
        }
        contacts.forEach { contact ->
            SiagaCard(onClick = { openForm(contact) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(contact.name, style = MaterialTheme.typography.titleMedium, color = SiagaTextPrimary)
                        Text(
                            listOf(contact.relation, contact.phone).filter { it.isNotBlank() }.joinToString(" • "),
                            style = MaterialTheme.typography.bodySmall,
                            color = SiagaTextSecondary,
                        )
                    }
                    IconButton(onClick = { pendingDelete = contact }) {
                        Icon(
                            painterResource(R.drawable.ic_delete),
                            contentDescription = "Hapus ${contact.name}",
                            tint = SiagaTextSecondary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }
    }

    pendingDelete?.let { contact ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = SiagaSurface,
            title = { Text("Hapus ${contact.name}?") },
            text = { Text("Kontak ini tidak akan muncul lagi di \"Kabari keluarga\".") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { prefs.save(contacts.filterNot { it.id == contact.id }) }
                    pendingDelete = null
                }) { Text("Hapus") }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Batal") } },
        )
    }
}
