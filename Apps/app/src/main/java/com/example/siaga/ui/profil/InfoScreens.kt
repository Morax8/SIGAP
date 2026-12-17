package com.example.siaga.ui.profil

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.example.siaga.R
import com.example.siaga.ui.components.SiagaCard
import com.example.siaga.ui.components.SiagaOverline
import com.example.siaga.ui.components.SiagaSubpage
import com.example.siaga.ui.theme.SiagaAmber
import com.example.siaga.ui.theme.SiagaSpace
import com.example.siaga.ui.theme.SiagaTextPrimary
import com.example.siaga.ui.theme.SiagaTextSecondary
import com.example.siaga.ui.theme.SiagaTextTertiary

private data class Faq(val question: String, val answer: String)

private val FAQS = listOf(
    Faq(
        "Apa itu S!GAP?",
        "S!GAP adalah asisten darurat berbasis AI. Tahan tombol merah dan ceritakan kondisinya. " +
            "S!GAP memberi instruksi pertolongan pertama dan, kalau kondisinya kritis, " +
            "menghubungkanmu ke rumah sakit terdekat di Jabodetabek.",
    ),
    Faq(
        "Apakah S!GAP pengganti 119 atau 112?",
        "Bukan. S!GAP membantu di menit-menit pertama, tetapi tidak menggantikan layanan darurat resmi. " +
            "Kalau S!GAP tidak bisa membantu, atau kamu ragu, langsung telepon 119 (ambulans) atau 112.",
    ),
    Faq(
        "Bagaimana cara kerjanya?",
        "Suaramu diubah jadi teks di HP, lalu dikirim ke server S!GAP bersama lokasimu. Server meminta " +
            "AI (Google Gemini) menilai tingkat bahayanya. Kalau kritis, S!GAP mencari rumah sakit dalam " +
            "radius wilayahmu dan menelepon otomatis setelah hitung mundur yang bisa dibatalkan.",
    ),
    Faq(
        "\"Untuk saya\" dan \"Orang lain\" bedanya apa?",
        "Pilih \"Untuk saya\" kalau kamu sendiri yang butuh pertolongan: profil medismu (kalau kamu " +
            "izinkan) ikut dipakai AI, dan tombol \"Kabari keluarga\" muncul. Pilih \"Orang lain\" " +
            "kalau kamu menolong orang lain: profil medismu tidak dikirim.",
    ),
    Faq(
        "Data apa yang dikirim dan ke mana?",
        "Ke server S!GAP: teks laporan, lokasi saat melapor, catatan & status tindak lanjut yang kamu isi, " +
            "dan token acak HP ini (bukan nomor HP atau nama). Ke AI (Google Gemini): teks laporan dan, hanya kalau kamu izinkan, ringkasan profil " +
            "medis tanpa nama, nomor, atau alamat. Profil medis tidak disimpan di server. Data diri dan " +
            "kontak darurat tidak pernah keluar dari HP.",
    ),
    Faq(
        "Perlu login?",
        "Tidak. HP ini punya token acak yang hanya diketahui HP ini. Server hanya memberi riwayat " +
            "laporan kepada token tersebut, jadi orang lain tidak bisa membaca laporanmu.",
    ),
    Faq(
        "Riwayat bisa dibuka tanpa internet?",
        "Bisa. Riwayat disimpan terenkripsi di HP. Catatan, status, dan laporan yang kamu hapus saat " +
            "offline ditandai \"Menunggu sinkron\" dan dikirim otomatis ke server begitu ada internet, " +
            "walau app sedang ditutup.",
    ),
    Faq(
        "Bagaimana cara menghapus data saya?",
        "Buka Profil → Hapus semua data saya. Riwayat laporan di server dan semua data di HP ini dihapus " +
            "permanen. Menghapus data aplikasi dari pengaturan Android hanya menghapus data di HP.",
    ),
    Faq(
        "Kenapa S!GAP minta izin mikrofon, lokasi, dan telepon?",
        "Mikrofon untuk merekam laporan suaramu, lokasi untuk mencari rumah sakit terdekat, dan telepon " +
            "untuk menghubungi rumah sakit otomatis saat kondisi kritis. Semua bisa ditolak; S!GAP tetap " +
            "bisa dipakai dengan mengetik dan menelepon manual.",
    ),
)

/** FAQ yang bisa dibuka-tutup per pertanyaan, plus Tentang S!GAP & versi app. */
@Composable
fun FaqScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val version = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }
            .getOrNull() ?: "-"
    }

    SiagaSubpage(title = "FAQ & Tentang S!GAP", onBack = onBack) {
        SiagaCard {
            SiagaOverline("Penting", SiagaAmber)
            Spacer(Modifier.height(SiagaSpace.xxs))
            Text(
                "S!GAP bukan pengganti 119. Dalam keadaan ragu, telepon 119 atau 112.",
                style = MaterialTheme.typography.titleMedium,
                color = SiagaTextPrimary,
            )
        }
        FAQS.forEachIndexed { index, faq -> FaqItem(faq, initiallyOpen = index == 0) }

        Spacer(Modifier.height(SiagaSpace.xs))
        SiagaOverline("Tentang", SiagaTextTertiary)
        SiagaCard {
            Text("S!GAP", style = MaterialTheme.typography.titleMedium, color = SiagaTextPrimary)
            Text(
                "Asisten darurat AI untuk Jabodetabek. Dibuat sebagai proyek universitas.",
                style = MaterialTheme.typography.bodyMedium,
                color = SiagaTextSecondary,
            )
            Spacer(Modifier.height(SiagaSpace.xs))
            Text("Versi $version", style = MaterialTheme.typography.bodySmall, color = SiagaTextTertiary)
        }
    }
}

@Composable
private fun FaqItem(faq: Faq, initiallyOpen: Boolean) {
    var open by rememberSaveable(faq.question) { mutableStateOf(initiallyOpen) }
    SiagaCard(
        onClick = { open = !open },
        modifier = Modifier
            .animateContentSize()
            .semantics { stateDescription = if (open) "Terbuka" else "Tertutup" },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                faq.question,
                style = MaterialTheme.typography.titleMedium,
                color = SiagaTextPrimary,
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() },
            )
            Spacer(Modifier.width(SiagaSpace.xs))
            Icon(
                painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = SiagaTextTertiary,
                modifier = Modifier
                    .size(20.dp)
                    .rotate(if (open) 90f else 0f),
            )
        }
        if (open) {
            Spacer(Modifier.height(SiagaSpace.xs))
            Text(faq.answer, style = MaterialTheme.typography.bodyMedium, color = SiagaTextSecondary)
        }
    }
}

private val PRIVACY_SECTIONS = listOf(
    "Data yang kami kumpulkan" to
        "• Teks laporan darurat (hasil suara atau ketikan).\n" +
        "• Lokasi saat kamu melapor.\n" +
        "• Catatan dan status tindak lanjut yang kamu isi di Riwayat.\n" +
        "• Token acak HP ini, untuk memisahkan riwayat laporanmu dari pengguna lain.\n" +
        "• Ringkasan profil medis, hanya kalau kamu menyalakan \"Bagikan ke AI saat melapor\" dan " +
        "melapor \"Untuk saya\".",
    "Data yang tetap di HP" to
        "Data diri, profil medis lengkap, dan kontak darurat disimpan terenkripsi di HP ini, tidak ikut " +
            "dicadangkan ke cloud, dan tidak dikirim ke server S!GAP.",
    "Untuk apa data dipakai" to
        "Menilai tingkat bahaya, memberi instruksi pertolongan pertama, mencari rumah sakit terdekat, dan " +
            "menampilkan riwayat laporanmu. Data tidak dijual dan tidak dipakai untuk iklan.",
    "Pihak ketiga" to
        "• Google Gemini memproses teks laporan (dan profil medis bila diizinkan) untuk dianalisis AI.\n" +
            "• Supabase menyimpan riwayat laporan.\n" +
            "• Render menjalankan server S!GAP.\n" +
            "Saat kondisi kritis, S!GAP menelepon rumah sakit lewat panggilan telepon biasa.",
    "Penyimpanan" to
        "Riwayat laporan disimpan di server dan, terenkripsi, di HP ini sampai kamu menghapusnya. Profil medis yang dikirim ke AI " +
            "tidak disimpan di server S!GAP.",
    "Hak kamu" to
        "Kamu bisa melihat, memberi catatan, dan menghapus laporan di menu Riwayat, mengubah atau menghapus data diri dan profil " +
            "medis kapan saja, dan menghapus semua data lewat Profil → Hapus semua data saya.",
)

/**
 * Kebijakan privasi. DRAF: isi harus ditinjau tim (dan sebaiknya pihak yang
 * paham UU PDP) sebelum rilis ke Play Store, termasuk kontak pengelola data.
 */
@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit) {
    SiagaSubpage(
        title = "Kebijakan privasi",
        subtitle = "Ringkasan bagaimana S!GAP memakai datamu.",
        onBack = onBack,
    ) {
        PRIVACY_SECTIONS.forEach { (title, body) ->
            SiagaCard {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    color = SiagaTextPrimary,
                    modifier = Modifier.semantics { heading() },
                )
                Spacer(Modifier.height(SiagaSpace.xxs))
                Text(body, style = MaterialTheme.typography.bodyMedium, color = SiagaTextSecondary)
            }
        }
    }
}
