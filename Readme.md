# S!GAP — AI-Powered Emergency Dispatcher

In an accident or a medical emergency, people panic: they don't know what to do, don't know any hospital's number, and describing their location over the phone wastes golden minutes. **S!GAP** cuts all of that out — just **hold the button and describe the situation with your voice**, and the app will:

1. Give first-aid instructions out loud (AI dispatcher, in Indonesian)
2. Grab your GPS location automatically (it never asks "where are you?")
3. Find the nearest hospital from its database
4. **Call that hospital automatically** — without a single extra tap

---

## 👥 Kelompok (UTS IF570, Mobile Application Programming)

| Anggota | NIM | Kontribusi |
|---|---|---|
| Aditya Zianur Rahman Setiadi | 00000128409 | Backend + Android app |
| Muhammad Faathin Naufal | 00000130562 | Android app + UI/UX design |
| Gerald Alfons Nathaniel Werdiyanto | 00000119185 | Android app + UI/UX design |

- **Backend** (Aditya): Express + Socket.IO (emergency API, real-time dispatch, TTS service), integrasi Gemini AI, Supabase (Postgres) + pencarian Haversine.
- **Android app** (dibagi rata): layar Chat/Faskes/Riwayat/Incident Detail/Kontak Darurat, navigasi NavHost + argument passing, form + validasi, ViewModel + StateFlow, integrasi Socket.IO/GPS/TTS/STT + widget SOS.
- **UI/UX** (Faathin + Gerald): custom Material 3 theme (color scheme, tipografi Inter, shape system), mockup layar.

---

## 📲 Try It Now (Download APK)

> ### [⬇️ Download S!GAP.apk](https://github.com/Morax8/SIGAP/releases/download/v1.4.1/SIGAP.apk)
> Android 7.0+ · ±19 MB · the backend is already running on our server — **no setup required**

**How to install:**
1. Open the link above on an Android phone → the APK downloads.
2. Open the APK file. If you see an *"install from unknown sources"* warning, allow it — that's standard for any APK outside the Play Store.
3. Open the app → follow the onboarding → grant **Location**, **Microphone**, and **Phone** permissions (all three power core features, they are not optional).

> ⚠️ **Important:** the phone calls the app places are **real**. For demo/judging purposes, every call is routed to our team's demo number (not an actual hospital), so it's safe to try.

---

## 🎬 Things to Try

### 1. Voice emergency report (the core feature)
On the **Darurat** (Emergency) screen, **hold the big microphone button** and say, for example:

> *"Tolong, ada orang tidak sadarkan diri dan sepertinya tidak bernapas"*
> ("Help, someone is unconscious and doesn't seem to be breathing")

then release. The AI speaks first-aid instructions, grabs GPS automatically, shows a card with the nearest hospital, then **places the call immediately**. For unclear situations (e.g. *"my friend fell"*), the AI asks one clarifying question first before deciding.

Can't speak? Tap the **keyboard** icon to type instead.

> Note: speech recognition and the AI dispatcher currently work in **Indonesian**.

### 2. Crash detection
**Shake or drop the phone** (simulating an accident impact). The phone vibrates + speaks a warning with a 10-second countdown — if not cancelled, an emergency report is sent automatically. Designed for accident victims who never get the chance to touch their phone.

### 3. Home-screen widget
Add the **S!GAP** widget to your home screen → one tap opens the app already listening. Fewer steps when every second counts.

### 4. Faskes & Riwayat
The **Faskes** (Facilities) tab lists the hospitals nearest to you within your region's radius (Jabodetabek only; if none are in range, it tells you to call 119 instead of dialling a far-away hospital). The **Riwayat** (History) tab keeps a record of every incident you've reported. It works offline: history lives in an on-device Room database, and changes are sent to Supabase by WorkManager as soon as there is internet. Open a report to add a follow-up **note** and set its **status** (*Berlangsung* / *Selesai*), or delete it. A status row shows whether everything is synced or how many changes are waiting.

### 5. Profile, medical info & family
Open the **Profil** tab (fourth tab in the bottom bar):
- **Profil medis**: chronic conditions, allergies, regular medication, blood type, pregnancy. Optional (also offered as step 3 of onboarding). Only if you switch on **"Bagikan ke AI saat melapor"** is a short summary (no name, phone or address) sent to the AI, and only for reports marked **Untuk saya**. It is never stored on the server.
- **Untuk saya / Orang lain**: toggle on the Darurat screen (default *Untuk saya*). Choose *Orang lain* when helping someone else, so your medical profile isn't used.
- **Kontak darurat**: up to 3 people. After a report *for yourself*, **Kabari keluarga** opens WhatsApp/SMS with your report and a map link; you press Send yourself (no SMS permission needed).
- **Info medis di layar kunci**: a guide to Android's built-in emergency info, readable from the lock screen.
- **FAQ & Tentang S!GAP**, **Kebijakan privasi** (draft, needs team review before a Play Store release) and **Hapus semua data saya** (deletes your reports on the server and everything on the phone).

All personal data on the phone is encrypted with an Android Keystore key and excluded from cloud backup.

---

## 🏗️ Architecture

```
┌─────────────────────┐   Socket.IO    ┌──────────────────────────┐
│  Android App         │ ◄────────────► │  Node.js Backend (VPS)    │
│  Kotlin + Compose    │                │  Express + Socket.IO      │
│  On-device STT/TTS   │                │     │            │        │
│  GPS + Auto-call     │                │  Gemini AI   Supabase     │
│  Crash detection     │                │  (dispatcher) (hospitals  │
│  Widget (Glance)     │                │               Haversine) │
└─────────────────────┘                └──────────────────────────┘
```

- **App** (`Apps/`): Kotlin, Jetpack Compose, MVVM (screen → ViewModel → `IncidentRepository` → Room + `IncidentApi`), offline-first history (see below), on-device SpeechRecognizer + TextToSpeech (id-ID) so voice responses are instant with no network round-trip, Socket.IO client, accelerometer-based crash detection, Glance widget.
- **Backend** (`API/`): Express + Socket.IO, Gemini as the AI dispatcher (with a prompt that forbids long-winded questions in critical situations), Supabase (Postgres) with the hospital table (Haversine distance search) and the incident history table (`POST/GET/DELETE /api/incidents`). There is no login: each installation generates a random token and sends it as `Authorization: Bearer <token>`; the server stores only its SHA-256 hash, so a phone can only read or delete its own reports.

### Offline-first history

| Piece | Where |
|---|---|
| Local database (single source of truth for the UI) | Room: `data/local/` (`IncidentEntity`, `IncidentDao`, `SiagaDatabase`) |
| Remote source (CRUD) | `data/remote/IncidentApi.kt` → `POST /api/incidents`, `GET /api/incidents`, `PATCH /api/incidents/:id`, `DELETE /api/incidents/:id`, `DELETE /api/incidents` |
| Queue + conflict rules | `data/IncidentRepository.kt` |
| Automatic sync | WorkManager: `data/sync/IncidentSync.kt` (runs only when connected; retried with back-off; plus a 15-minute periodic pull) |

- Every change (create, edit note/status, delete) is written to Room first and marked *pending*, so it works with no internet.
- **Duplicates:** report IDs are UUIDs made on the phone, and `POST` is an upsert per ID, so re-sending never creates a second row.
- **Conflicts:** last write wins, using the `updated_at` the phone records when the user edits. The server ignores an older edit and returns its newer version, which the phone then adopts.
- **Deletes** are kept as hidden tombstones until the server confirms.
- Report, instruction and note text in Room are encrypted with the same Keystore key as the rest of the app's data.

---

## 🛠️ Running the Backend Yourself (optional)

The APK above already points to our server, so this section is only needed if you want to run everything locally.

**Prerequisites:** Node.js 18+, a Supabase project (Postgres).

```bash
cd API
npm install
```

Create `API/.env`:

```env
PORT=3000
GEMINI_API_KEY=your_gemini_api_key        # https://aistudio.google.com/apikey
DATABASE_URL=postgresql://postgres.[PROJECT-REF]:[PASSWORD]@aws-0-[REGION].pooler.supabase.com:5432/postgres
DEMO_PHONE=08119711322                     # all calls are routed here
ADMIN_KEY=some-long-random-string          # optional: enables /api/test-gemini and /api/models (send it as x-admin-key); without it they return 404
```

On start the server adds the `owner_hash`, `note`, `status` and `updated_at` columns to an existing `incidents` table if needed (safe to run repeatedly).

> **Deploy order:** deploy the backend first, then release the new APK. The new app sends reports as an object and reads history with a token; an old server does not understand either. Old APKs keep working against the new server (they can still send reports), but their history list will be empty because reading now requires a token.

> Use the **Session pooler** connection string from Supabase (Dashboard → **Connect** → Session pooler). The direct `db.<ref>.supabase.co` host is IPv6-only on the free tier.

Seed the database (creates the `hospitals` table + sample hospitals for the Tangerang area):

```bash
npm run seed
```

Run it:

```bash
node server.js
```

Finally, point the app at your local server: change `BASE_URL` in
`Apps/app/src/main/java/com/example/siaga/data/ServerConfig.kt`, then build from Android Studio
or `cd Apps && ./gradlew installDebug`.

> Note: `DEMO_PHONE` exists so the auto-call never reaches a real hospital during testing. Only leave it empty if you truly want to use the real hospital numbers from the database.

---

## 📁 Repo Structure

| Folder | Contents |
|---|---|
| `Apps/` | Android app (Kotlin + Jetpack Compose) |
| `API/` | Node.js backend (Express + Socket.IO + Gemini + Supabase) |
| `release/SIGAP.apk` | Ready-to-install APK |
