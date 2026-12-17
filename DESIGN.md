# S!GAP — Design Language

Dokumen ini mencatat bahasa desain app Android S!GAP (`Apps/`). Sumber kebenarannya file Kotlin yang disebut di tiap bagian; kalau dokumen dan kode berbeda, kode yang benar, lalu perbarui dokumen ini.

Semua nilai di bawah berstatus **CURRENT** (sudah dipakai di kode) sejak redesign 2026-12-15, kecuali yang ditandai **PROPOSED** (usulan, belum dikerjakan).

---

## 1. Brand dan prinsip

S!GAP adalah AI emergency dispatcher berbahasa Indonesia. User menahan tombol, menceritakan kondisi lewat suara, lalu app memberi instruksi P3K, mengambil lokasi GPS, mencari RS terdekat, dan menelepon RS itu otomatis saat kritis.

Pengguna kita sedang panik, sering memakai satu tangan, kadang di luar ruangan siang hari, dan memakai HP kelas menengah. Prinsip desainnya turun dari situ:

1. **Satu aksi utama per layar.** Layar Darurat hanya soal "tahan dan bicara".
2. **Terbaca dalam sekali lihat.** Kontras dan ukuran lebih penting daripada gaya.
3. **Tenang, bukan panik.** Merah dihemat untuk tombol darurat dan kondisi bahaya.
4. **Jangan mengandalkan warna saja.** Status selalu punya teks atau ikon pendamping.
5. **Aman dari salah tekan.** Aksi yang menelepon otomatis punya jeda dan jalan keluar (hitung mundur benturan, "Batal, jangan kirim").
6. **Ringan untuk HP pengguna.** Target utama Samsung Galaxy A50s (Android 11, layar 411×891dp, GPU 2019, 60Hz). Harus tetap rapi di HP 360×640dp dan saat ukuran font sistem diperbesar.

---

## 2. Warna

Sumber: `ui/theme/Color.kt`, `ui/theme/Theme.kt`. Ada dua palet, **gelap** (default) dan **terang**, dipilih user di Profil > Tampilan: Gelap, Terang, atau Ikuti sistem (`ThemePreferences`, disimpan di DataStore, tidak dienkripsi karena bukan data pribadi). Pilihan berlaku langsung tanpa restart. Token `SiagaXxx` membaca palet aktif lewat `LocalSiagaPalette`, jadi layar tidak perlu tahu mode yang dipakai. `dynamicColor` tetap dimatikan.

Ikon status bar dan navigasi mengikuti tema app, bukan mode HP (`SystemBarStyle.dark/light` di `MainActivity`). Splash bawaan sistem dan widget layar utama tetap gelap di kedua mode.

### 2.0 Palet terang

| Token | Gelap | Terang | Kontras terang di bg / surface |
|---|---|---|---|
| `SiagaBg` | `#0E0C0C` | `#F6F4F3` | — |
| `SiagaSurface` | `#1A1616` | `#FFFFFF` | — |
| `SiagaSurfaceHigh` | `#241F1F` | `#EEEBEA` | — |
| `SiagaOutline` | `#332D2D` | `#E3DFDD` | dekoratif |
| `SiagaTextPrimary` | `#EDEDED` | `#1C1A1A` | 15,8 / 17,3 |
| `SiagaTextSecondary` | `#A1A1A6` | `#56524F` | 7,1 / 7,7 |
| `SiagaTextTertiary` | `#8E8E93` | `#6B6764` | 5,1 / 5,6 (4,7 di surfaceHigh) |
| `SiagaRed` | `#C0392B` | `#C62F25` | putih di atasnya 5,5 |
| `SiagaRedText` | `#F0625A` | `#B3261E` | 6,0 / 6,5 |
| `SiagaRedContainer` | `#3A1613` | `#FBE7E4` | — |
| `SiagaTeal` | `#4FC9B0` | `#0F7466` | 5,2 / 5,7 |
| `SiagaTealContainer` | `#0F2B28` | `#DDF2EE` | — |
| `SiagaAmber` | `#E9B44C` | `#8A5800` | 5,5 / 6,0 |

Di mode terang merah, teal, dan kuning dibuat lebih gelap supaya tetap ≥ 4,5 di atas latar terang. Peran warnanya sama dengan mode gelap. Tabel 2.1–2.3 di bawah menjelaskan peran dan angka mode gelap. Semua warna opaque (tidak ada lagi efek kaca transparan), jadi kontrasnya pasti dan tidak tergantung isi di belakangnya.

Arah yang dipakai: gabungan **A** (naikkan kontras, latar netral hangat) dan **B** (pisahkan peran warna). Tombol mic tetap merah.

### 2.1 Permukaan

| Token | Hex | Peran M3 | Dipakai untuk |
|---|---|---|---|
| `SiagaBg` | `#0E0C0C` | `background` | Latar semua layar, splash sistem |
| `SiagaSurface` | `#1A1616` | `surface` | Kartu, nav bar, pill status, bar input ketik |
| `SiagaSurfaceHigh` | `#241F1F` | `surfaceContainerHigh` | Tombol Secondary |
| `SiagaOutline` | `#332D2D` | `outlineVariant` | Garis tepi kartu dan pemisah (dekoratif) |
| `SiagaOverlayScrim` | `#F50E0C0C` | — | Latar overlay hitung mundur benturan |

### 2.2 Teks

| Token | Hex | Kontras di bg / surface / surfaceHigh | Dipakai untuk |
|---|---|---|---|
| `SiagaTextPrimary` | `#EDEDED` | 16,7 / 15,3 / 13,9 | Judul, isi, instruksi, angka jarak |
| `SiagaTextSecondary` | `#A1A1A6` | 7,6 / 7,0 / 6,3 | Subtitle, alamat, isi pendukung |
| `SiagaTextTertiary` | `#8E8E93` | 6,0 / 5,5 / 5,0 | Tanggal, label tab non-aktif, garis field input dan tombol Secondary |

Teks memakai abu netral tanpa rona merah: latar tetap hangat, tapi merah hanya berarti darurat. Semua teks lolos WCAG AA (≥ 4,5) di semua permukaan, termasuk `RedContainer` (tersier 4,9).

### 2.3 Peran warna

| Peran | Token | Hex | Kontras | Dipakai untuk |
|---|---|---|---|---|
| Darurat (isi) | `SiagaRed` | `#C0392B` | putih di atasnya 5,44 | Tombol mic, tombol Primary |
| Darurat (ditekan) | `SiagaRedPressed` | `#A93226` | — | Keadaan ditekan |
| Bahaya (teks/ikon) | `SiagaRedText` | `#F0625A` | 6,13 di bg; 5,06 di `RedContainer` | "Kondisi kritis", error form, "Terputus" |
| Bahaya (latar) | `SiagaRedContainer` | `#3A1613` | teks primer di atasnya 14,09 | Kartu kondisi kritis |
| Aman / AI aktif | `SiagaTeal` | `#4FC9B0` | 9,6 di bg | "Terhubung", label "Instruksi", pilihan aktif, tab aktif |
| Aman (latar) | `SiagaTealContainer` | `#0F2B28` | teal di atasnya 7,4 | Indikator tab aktif, ikon kartu izin |
| Peringatan | `SiagaAmber` | `#E9B44C` | 10,3 di bg | "Menghubungkan…", "Lokasi belum aktif" |

**Aturan:**
- `SiagaRed` (`#C0392B`) hanya untuk **isi** tombol. Kontrasnya di latar cuma 3,59, jadi jangan dipakai untuk teks; pakai `SiagaRedText`.
- Teal berarti "aman/berjalan", merah berarti "darurat/bahaya", kuning berarti "tunggu". Jangan dipertukarkan.
- Teal hanya untuk **status**, bukan hiasan atau angka biasa. Jarak RS memakai teks primer (lihat `SiagaDistance`).
- `SiagaOutline` (1,44) hanya untuk garis dekoratif. Batas elemen yang bisa disentuh (field input, tombol Secondary) memakai `SiagaTextTertiary` supaya ≥ 3:1.

### 2.4 Latar

`SiagaBackdrop` menggambar `SiagaBg` polos plus satu cahaya radial lembut (alpha 12%) lewat `drawWithCache`. Warna cahaya per layar: merah di Darurat/onboarding/splash, teal di Faskes/Riwayat/Data Diri/izin. Tidak ada gambar orb lagi (`splash_orb_1..3.png` dihapus): satu gradient yang di-cache lebih ringan daripada tiga bitmap besar di GPU kelas menengah.

Ikon status bar dan navigasi dipaksa terang (`SystemBarStyle.dark` di `MainActivity`), karena latar app selalu gelap walau HP memakai mode terang.

---

## 3. Tipografi

Sumber: `ui/theme/Type.kt`. Font **Inter** (variable, `res/font/inter.ttf`). Ukuran dalam `sp`, jadi ikut pengaturan ukuran font sistem.

| Style (M3) | Ukuran / tinggi baris | Berat | Dipakai di |
|---|---|---|---|
| `headlineMedium` | 28 / 34 | SemiBold | Judul onboarding, judul status Darurat, angka jarak besar |
| `headlineSmall` | 24 / 30 | SemiBold | Judul halaman (`SiagaPageHeader`) |
| `titleMedium` | 17 / 22 | SemiBold | Nama RS, isi laporan di Riwayat |
| `titleSmall` | 15 / 20 | Bold | Logo "S!GAP" di top bar |
| `bodyLarge` | 17 / 26 | Normal | Instruksi AI, isi detail laporan |
| `bodyMedium` | 15 / 22 | Normal | Subtitle, teks isi default |
| `bodySmall` | 14 / 20 | Normal | Alamat, deskripsi kartu, error form |
| `labelLarge` | 16 / 20 | SemiBold | Label tombol |
| `labelMedium` | 13 / 18 | Medium | Pill status, tanggal |
| `labelSmall` | 13 / 18 | SemiBold | Label bagian di atas isi ("Instruksi", "Kondisi kritis"). Huruf biasa, tanpa spasi huruf lebar |

**Aturan:** teks terkecil 12sp, teks isi minimal 14sp, instruksi 17sp. Ukuran inline tidak dipakai kecuali angka hitung mundur benturan (56sp) dan logo splash.

---

## 4. Spasi

Sumber: `ui/theme/Spacing.kt`. Kelipatan 4dp.

| Token | Nilai | Dipakai untuk |
|---|---|---|
| `SiagaSpace.xxs` | 4dp | Jarak teks ke teks dalam satu blok |
| `SiagaSpace.xs` | 8dp | Jarak antar tombol, ikon ke label |
| `SiagaSpace.s` | 12dp | Jarak antar kartu, antar field |
| `SiagaSpace.m` | 16dp | Padding dalam kartu |
| `SiagaSpace.l` | 24dp | Jarak antar bagian |
| `SiagaSpace.xl` | 32dp | Ruang atas halaman tanpa header |
| `SiagaSpace.xxl` | 48dp | Ruang besar |
| `SiagaSpace.page` | 20dp | Margin kiri-kanan halaman |
| `MinTouchTarget` | 48dp | Tinggi minimum semua elemen yang bisa disentuh |
| `PrimaryButtonHeight` | 56dp | Tinggi tombol Primary |

---

## 5. Bentuk

Sumber: `ui/theme/Shape.kt`.

| Token | Radius | Dipakai untuk |
|---|---|---|
| `extraSmall` | 8dp | Field input |
| `small` | 12dp | Pill status |
| `medium` | 16dp | Kartu, tombol |
| `large` | 24dp | Cadangan untuk sheet |
| `extraLarge` | 28dp | Cadangan |

Tidak ada bayangan (shadow). Kedalaman dibangun dari perbedaan warna permukaan dan garis tepi.

---

## 6. Komponen

Komponen bersama ada di `ui/components/`. Layar memakai komponen ini, bukan implementasi sendiri.

| Komponen | File | Catatan |
|---|---|---|
| `SiagaBackdrop(glow, glowCenterY)` | `SiagaBackdrop.kt` | Latar semua layar. Menyetel `LocalTextStyle` = `bodyMedium` dan warna teks primer. |
| `SiagaNavBar` | `SiagaCommon.kt` | M3 `NavigationBar` empat tab (Darurat, Faskes, Riwayat, Profil). Tab aktif: ikon teal + indikator `TealContainer` + label primer. Mengurus inset navigasi sistem sendiri. |
| `SiagaPageHeader(title, subtitle, onBack, action)` | `SiagaCommon.kt` | Judul `headlineSmall` dengan semantik heading; tombol kembali dan aksi opsional. |
| `SiagaBackButton` | `SiagaCommon.kt` | `IconButton` 48dp, "Kembali". |
| `SiagaCard(onClick, containerColor, borderColor)` | `SiagaCommon.kt` | Kartu opaque `Surface`; bisa diklik kalau `onClick` diisi. |
| `SiagaButton(style)` | `SiagaCommon.kt` | **Primary**: merah, tinggi ≥ 56dp. **Secondary**: outline di `SurfaceHigh`, ≥ 48dp. **Quiet**: teks saja, ≥ 48dp. Ikon opsional. |
| `SiagaStatusPill` | `SiagaCommon.kt` | Titik/ikon warna + teks (status tidak hanya warna). Bisa diklik ("Terputus · Coba lagi"). Teks terpotong "…" kalau sempit. |
| `SiagaOverline` | `SiagaCommon.kt` | Label bagian kecil di atas isi kartu, huruf biasa. |
| `SiagaEmptyState` | `SiagaCommon.kt` | Judul + pesan + aksi opsional untuk daftar kosong dan error. |
| `rememberReduceMotion()` | `SiagaCommon.kt` | `true` kalau animasi sistem dimatikan; animasi berulang dilewati. |
| `KeepScreenOn(enabled)` | `SiagaCommon.kt` | Layar tidak mati saat merekam, menganalisis, atau hitung mundur. |
| `StepIndicator` | `OnboardingWelcomeScreen.kt` | Penanda langkah onboarding, dibaca TalkBack "Langkah 1 dari 3". |
| `SiagaSubpage(title, onBack, subtitle, headerAction, bottom)` | `SiagaForm.kt` | Kerangka halaman sekunder: header, isi yang di-scroll, area aksi bawah yang selalu di atas keyboard dan bar navigasi. |
| `SiagaTextField` | `SiagaForm.kt` | `OutlinedTextField` dengan label tetap, batas `TextTertiary` (≥ 3:1), error merah. |
| `SiagaDistance(value, unit, large)` | `SiagaCommon.kt` | Ciri khas S!GAP: jarak seperti papan penunjuk jalan, angka tabular + satuan kecil abu. `large` untuk RS terdekat dan kartu kritis. Dibaca TalkBack "Jarak 2,2 km". Helper: `formatDistanceKm`, `splitDistanceText`. |
| `SiagaSwitchRow` | `SiagaForm.kt` | Seluruh baris bisa disentuh (≥ 48dp), dibaca TalkBack sebagai satu saklar. |
| `SiagaMenuRow` / `IconBadge` | `SiagaForm.kt` | Baris menu di kartu (ikon dalam lingkaran, judul, keterangan, panah). Varian merah untuk aksi berbahaya. |

Komponen khusus layar Darurat (`ChatScreen.kt`, `ReporterAndFamily.kt`): `MicButton`, `TranscriptCard`, `AnalyzingCard`, `CriticalCard` (kartu RS tersendiri dengan tombol "Telepon" penuh dan kotak "Sampaikan ke petugas RS"), `InstructionCard`, `TypedInputBar`, `CrashCountdownOverlay`, `ReporterToggle` (dua chip netral "Untuk saya" / "Orang lain": terpilih = isi `SurfaceHigh` + garis teks primer + SemiBold, lainnya = garis `Outline` + teks sekunder; tampak 40dp, sentuh 48dp; tanpa teal karena ini pilihan, bukan status), `FamilyNotifySheet` (bottom sheet "Kabari keluarga").

---

## 7. Layout dan pola interaksi

### Navigasi
Splash → onboarding sekali (1 perkenalan + tautan Kebijakan privasi, 2 izin, 3 profil medis opsional) → empat tab bawah: **Darurat**, **Faskes**, **Riwayat**, **Profil**. Tab Profil adalah pusat data pribadi (Data diri, Profil medis, Kontak darurat, Info medis di layar kunci, FAQ & Tentang, Kebijakan privasi, Hapus semua data saya); halaman di bawahnya di-push dengan tombol kembali dan dihitung bagian tab Profil. Detail laporan dihitung bagian tab Riwayat. Kontak darurat juga bisa dibuka langsung dari sheet "Kabari keluarga".

### Layar Darurat
- Disusun `Column` dengan `weight`, bukan posisi absolut. Urutan: top bar (logo, pill lokasi, pill koneksi) → judul status → tombol mic (mengisi ruang tersisa) → aksi sekunder → kartu jawaban.
- Ukuran tombol mic menyesuaikan ruang: `min(lebar, tinggi)` dibatasi 140 sampai 280dp. Di layar pendek (< 560dp) layout masuk mode ringkas dan kartu jawaban dibatasi ±40% tinggi.
- **Tahan untuk bicara**, lepas untuk kirim. TalkBack: ketuk dua kali untuk mulai/berhenti. Getar saat mulai dan berhenti.
- Saat merekam ada "Batal, jangan kirim". Saat diam ada "Tidak bisa bicara? Ketik".
- Pill lokasi menampilkan kecamatan dari GPS (bukan teks hardcode). Di layar sempit pill lokasi yang dipotong, status koneksi selalu utuh.
- Bar input ketik ikut naik di atas keyboard (`WindowInsets.ime`).
- Di bawah judul status ada **Untuk saya / Orang lain** (default Untuk saya). Dikunci saat merekam dan menganalisis. Laporan dari deteksi benturan selalu "Untuk saya".
- Kartu jawaban dan tombol **Kabari keluarga** mengikuti untuk siapa laporan *terakhir yang terkirim*, bukan posisi toggle sekarang. Kabari keluarga hanya muncul untuk laporan "Untuk saya".
- Saat kritis kartu boleh setinggi 56% area. Di layar pendek (< 560dp) saat kritis, toggle dan mic disembunyikan supaya instruksi, tombol Telepon, dan Kabari keluarga tetap terlihat; isi kartu di-scroll.

### Profil medis
Pilihan cepat (chip) untuk penyakit bawaan dan golongan darah, field teks pendek untuk lainnya/alergi/obat, saklar hamil. Saklar persetujuan **Bagikan ke AI saat melapor** default mati dan diberi latar teal saat aktif, dengan penjelasan apa yang dikirim dan ke mana. Ringkasan satu baris (`MedicalProfile.summary()`) dipakai di prompt AI, di kartu kritis, dan di panduan layar kunci.

### Kontak darurat dan Kabari keluarga
Maksimal 3 kontak (nama, hubungan, nomor), bisa dipilih dari buku kontak tanpa izin READ_CONTACTS. Sheet Kabari keluarga menampilkan isi pesan, lalu per kontak: WhatsApp, SMS (keduanya membuka aplikasi dengan pesan terisi; user menekan Kirim), dan Telepon.

### Hapus semua data
Dialog konfirmasi menyebut apa yang dihapus dan bahwa tidak bisa dikembalikan. Server dihapus dulu (butuh token); kalau offline, user ditawari "Coba lagi nanti" atau "Hapus di HP saja". Setelah itu DataStore dikosongkan, kunci Keystore dihapus, dan app dibuka ulang dari onboarding.

### Riwayat dan Detail laporan

Data dibaca dari Room, jadi Riwayat tetap tampil saat offline. Di bawah judul ada satu `SiagaStatusPill` status sinkron: "Semua laporan tersinkron" (titik teal), "Mengirim N perubahan…" atau "Offline · N perubahan menunggu" (titik kuning), "Offline · menampilkan data di HP" (titik tersier). Kalau ada yang ditolak server, muncul pill kedua "N gagal · Coba lagi" yang bisa ditekan. Kartu menampilkan pill "Selesai" untuk laporan yang sudah ditangani, satu baris "Catatan: …", dan `SyncBadge` (titik + teks) hanya kalau laporannya belum sama dengan server.

Detail laporan punya kartu **Tindak lanjut**: status (Berlangsung = titik kuning, Selesai = titik teal), catatan, status sinkron, dan tombol Secondary "Ubah catatan & status" yang membuka bottom sheet (dua `SiagaChoiceChip` + `SiagaTextField` multi-baris, Simpan Primary, Batal Quiet). Tombol Quiet "Hapus laporan" di paling bawah membuka dialog konfirmasi yang menyebut bahwa laporan dihapus dari HP dan server.

### Faskes
Daftar RS dalam radius wilayah (Jakarta 10 km, Depok 12 km, Tangerang Raya dan Bekasi 15 km, Bogor 25 km; diatur di backend).
- **RS terdekat** (hanya kalau lokasi terbaca): kartu utama dengan label "Paling dekat", jarak besar, tombol **Telepon merah** (satu-satunya tombol merah di layar) dan "Rute" bergaris setinggi tombol utama. Berdampingan, atau ditumpuk kalau sempit/font besar.
- **RS lainnya**: di bawah label "Lainnya dalam jangkauan", satu kartu ringkas per RS: nama (maks. 3 baris, tidak dipotong di HP kecil), jarak + alamat satu baris, lalu dua tombol ikon 48dp tanpa garis tepi (telepon, rute) dengan label TalkBack lengkap.
- Tanpa izin lokasi semua RS tampil ringkas (urutan tidak berarti "terdekat") dan kartu "Aktifkan lokasi" di atas. Kosong → "Telepon 119".

### Form Data Diri
Label selalu terlihat. Error baru muncul setelah field ditinggalkan atau "Simpan" ditekan; "Simpan" selalu bisa ditekan dan menandai semua field yang salah sekaligus. Keyboard sesuai jenis isian (telepon, email), tombol "Lanjut" pindah ke field berikutnya.

### Responsif
Diuji di 411×891dp (A50s) dan 360×640dp dengan font 130%. Tidak ada ukuran tetap yang bergantung pada frame Figma. Label toggle dibuat pendek ("Orang lain") supaya muat di 360dp dengan font 130%.

---

## 8. Aksesibilitas

| Aturan | Standar |
|---|---|
| Kontras teks | ≥ 4,5 (semua token teks lolos) |
| Kontras batas elemen interaktif | ≥ 3 (`TextTertiary`) |
| Tap target | ≥ 48dp; tombol utama 56dp; tombol batal benturan 64dp |
| Status | Selalu teks + warna |
| Judul | Semantik heading di judul halaman |
| Perubahan status | `liveRegion` (judul status Darurat; hitung mundur benturan memakai mode assertive) |
| Ikon | Ikon aksi punya `contentDescription`; ikon dekoratif `null` |
| Gerak | Animasi berulang mati kalau animasi sistem dimatikan |

---

## 9. Performa di HP pengguna

- Animasi mic (cincin suara dan denyut) digambar di fase draw (`drawBehind`/`graphicsLayer`), jadi tidak memicu recomposition tiap frame.
- `rememberInfiniteTransition` hanya jalan saat merekam.
- Latar satu gradient yang di-cache, tanpa bitmap orb dan tanpa blur.
- Kartu opaque, tanpa transparansi berlapis.

---

## 10. PROPOSED (belum dikerjakan)

- [ ] Tampilkan radius yang berlaku di Faskes ("dalam 15 km") dari respons backend.
- [ ] Overlay hitung mundur benturan belum diuji di perangkat. `CriticalCard` sudah diuji di emulator dengan backend tiruan.
- [ ] Kirim SMS otomatis ke kontak darurat (ditunda: butuh izin SMS).

---

## 11. Riwayat dokumen

| Tanggal | Perubahan |
|---|---|
| 2026-12-15 | Draft pertama dari audit kode dan brainstorm. Semua usulan berstatus PROPOSED. |
| 2026-12-15 | Redesign diterapkan: palet A+B opaque, mic tetap merah, skala tipografi baru, token spasi 4dp, komponen bersama, layout Darurat berbasis `Column`, form dengan validasi tertunda, latar tanpa orb, ikon system bar terang. Tema terang ditunda. |
| 2026-12-16 | Pilihan "Untuk saya / Orang lain" diganti dari segmented button teal menjadi dua chip netral tanpa ikon. |
| 2026-12-15 | Mode terang dan pilihan Tampilan (Gelap / Terang / Ikuti sistem) di tab Profil. Token warna jadi berbasis tema (`LocalSiagaPalette`). |
| 2026-12-15 | Profil jadi tab keempat di nav bawah (ikon orang bergaris, sama gaya dengan ikon nav lain); tombol Profil di header Riwayat dihapus. `SiagaSubpage` mendapat slot `navBar`. |
| 2026-12-15 | Unslop Faskes dan palet: teks abu netral, teal `#4FC9B0` hanya untuk status, kuning `#E9B44C`, judul SemiBold, label bagian tanpa huruf kapital, `SiagaDistance`, Faskes dengan satu kartu RS terdekat + baris ringkas. Warna latar dan permukaan sengaja tidak diubah. |
| 2026-12-15 | Fitur profil: onboarding 3 langkah, Profil medis, toggle Untuk saya / Orang lain, Kabari keluarga, Kontak darurat, Info medis layar kunci, FAQ & Tentang, Kebijakan privasi, Hapus semua data. Komponen form baru di `SiagaForm.kt`. |
| 2026-12-17 | Riwayat offline-first (Room + WorkManager): baris status sinkron, `SyncBadge`, kartu Tindak lanjut dengan edit catatan & status, hapus per laporan. `ReporterChip` dipindah ke komponen bersama `SiagaChoiceChip`. |
