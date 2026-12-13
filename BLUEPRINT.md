# BLUEPRINT — Kotak Segitiga (Aplikasi Baru)

> Status: TAHAP 1 (kerangka) — 13 Desember 2026
> Perintah Bagus: "gas" di kantor grup SUMO, 13 Des 2026 malam.
> Aplikasi BARU, berdiri sendiri. **Bukan upgrade SUMO. SUMO tidak disentuh.**
> Nama: **Kotak Segitiga** — sama dengan channel klip. Ikon: kotak neon
> cyan-magenta dengan segitiga play putih (logo channel).
> Package: `id.bagus.kotaksegitiga`

---

## 1. Masalah yang diselesaikan

SUMO (Tauri + WebView) berat untuk chat grup: anggota dipanggil bergiliran,
transkrip panjang dikirim ulang tiap putaran, balasan lama. Kotak Segitiga
dibangun ramping sejak fondasi supaya **chat grup antar Muse dan API lain
selancar chat pribadi dua arah**, sambil membawa semua yang mempermudah
pekerjaan dan proyek kita.

Acuan pola: Muse Multi (APK dibedah pasif, laporan
`~/workspace/fork-multi-agent/BEDAH-MUSEMULTI.md`) — pola diadopsi
(kartu akun, avatar tiga lapis, monitor token ketuk-kartu), **kode dan aset
tidak disalin**. Yang tidak diadopsi dari pembanding: build debug yang
disebar, penyimpanan token tidak terenkripsi, `allowBackup=true`, izin
berlebihan.

## 2. Pilihan teknologi dan alasannya

| Keputusan | Pilihan | Alasan |
|---|---|---|
| Platform | Android native | HP Bagus Android; tidak ada kebutuhan iOS sekarang |
| Bahasa | Kotlin | Bahasa resmi Android, aman, ringkas |
| UI | Jetpack Compose + Material 3 | Deklaratif, satu basis kode UI, ringan dibanding WebView per akun; pola Muse Multi membuktikan Compose terasa ringan |
| Arsitektur | Satu modul `app`, paket per fitur | Modul Gradle banyak memperlambat build dan menambah kompleksitas; pisah modul hanya bila terbukti perlu |
| Min SDK | 26 (Android 8.0) | Keystore AES-GCM dan WebView modern tersedia; cakupan perangkat luas |
| Target SDK | 35 | Standar Play Store saat ini |
| Jaringan | OkHttp + coroutines | Streaming SSE untuk jawaban mengalir; proxy per akun per klien |
| Penyimpanan | Room (metadata) + DataStore (preferensi) + file terenkripsi per profil | Metadata ringan; sesi/cookie tidak masuk database utama |
| Enkripsi | AES-256-GCM, kunci induk di Android Keystore, kunci turunan per profil | Syarat keamanan fondasi Otak |
| Build | GitHub Actions (CI) | VM Muse tidak punya JDK/Android SDK; pola yang sama terbukti di SUMO |
| Tanda tangan | Kunci permanen sejak rilis pertama | Pelajaran SUMO: kunci ephemeral = update gagal pasang |

Yang sengaja **tidak** dipakai: WebView sebagai wadah UI utama (sumber berat
SUMO), framework lintas platform (tambahan lapisan), vector database /
embedding (memori merek ditunda), analitik pihak ketiga (privasi).

## 3. Modul (paket di dalam `app`)

```
id.bagus.kotaksegitiga
├─ MainActivity.kt          — pintu masuk, navigasi bawah 4 tab
├─ ui/
│  ├─ tema/Tema.kt          — sistem desain: warna, spasi kelipatan 4,
│  │                         tepi layar 16, radius 12/16/20, teks 12/13/15/17/22
│  ├─ komponen/             — AvatarAkun (tiga lapis), KartuAkun, ChipAnggota
│  ├─ akun/LayarAkun.kt     — daftar akun kartu avatar + monitor kuota ringkas
│  ├─ grup/LayarGrup.kt     — ruang grup: daftar grup, gelembung, kartu skill
│  ├─ proyek/LayarProyek.kt — ruang proyek per lini + papan slot ringkas
│  └─ vonis/LayarVonis.kt   — kotak vonis + antrean persetujuan + kotak VO
├─ data/                    — model Akun, Grup, Proyek, Skill, Slot (tahap 1: contoh)
├─ sesi/                    — (tahap 2) profil browser terisolasi per akun
├─ jaringan/                — (tahap 3) klien API streaming + proxy per akun
├─ grupchat/                — (tahap 3) mesin grup: panggil bersamaan, ringkas konteks
└─ skill/                   — (tahap 4) kartu skill: metadata, hash, pemindaian
```

Tahap 1 mengisi `ui/` dan `data/` sebagai kerangka rapi dengan data contoh
yang ditandai jelas sebagai contoh. Paket lain dibuat saat tahapnya tiba,
bukan folder kosong.

## 4. Fitur versi pertama (wajib, ringan)

### 4.1 Chat grup cepat — inti
- Anggota dipanggil **bersamaan** (paralel), bukan bergiliran.
- Jawaban **mengalir** (streaming SSE): token pertama tampil ±0,4 dtk,
  indikator mengetik per anggota.
- Konteks grup **diringkas cerdas**: ringkasan berjalan + beberapa pesan
  terakhir dikirim ke tiap anggota, bukan transkrip utuh.
- Mode: **Mandor** (bagi tugas → laporan → rangkuman) dan **Paralel**
  (semua menjawab langsung). Mandor bisa dipilih Bagus.
- Anggota: akun Muse (protokol langsung, hanya akun pekerja; akun utama
  WebView saja) dan peserta API (DeepSeek, OpenAI, Anthropic, Gemini, Grok,
  OpenAI-compatible lain).

### 4.2 Kartu skill di grup
- Skill dikirim sebagai **kartu** di grup: nama, versi, pembuat, deskripsi,
  izin yang diminta, isi yang bisa dilihat semua anggota.
- Tombol **pasang sekali ketuk** per anggota + status siapa sudah terpasang.
- Kartu persetujuan: izinkan untuk tugas ini / selalu aktif / nanti.
- Keamanan (vonis Otak: perlu pengamanan, bukan larangan): metadata wajib,
  hash SHA-256 + tanda tangan pembuat, pemindaian otomatis sebelum tampil
  (prompt injection, izin berbahaya, payload mencurigakan), label status
  verifikasi di kartu. Paket tanpa hash cocok ditolak.

### 4.3 Login browser terisolasi per akun
- Tiap akun punya profil browser sendiri: cookie jar, localStorage,
  IndexedDB, cache terpisah total. Bukti lolos: cookie profil A tidak
  terbaca di profil B.
- Situs: Google, AI web lain, media sosial. Mulai uji 2–3 situs dulu.
- Direktori data per ID profil acak, bukan username/email.

### 4.4 Proxy stabil per akun
- Satu akun satu proxy stabil; wilayah proxy konsisten dengan aktivitas akun.
  IP loncat-loncat kota memicu verifikasi/ban — dilarang rotasi acak.
- Indikator IP dan wilayah akun terlihat jelas di kartu akun; tombol cek IP
  membuktikan beda alamat antar akun.
- Tanpa fallback diam-diam ke IP asli bila proxy gagal: tampilkan galat,
  Bagus yang memutuskan.

### 4.5 Kartu akun avatar tiga lapis
- Foto galeri (diperkecil, disimpan internal) → ikon preset → inisial.
  Aksen warna per akun. Ketuk kartu membuka monitor kuota ringkas.

### 4.6 Fitur proyek kita
- **Ruang proyek per lini**: siapa tahu, Konoha Now, Kotak Segitiga klip,
  TikTok, WiffLab — status, stok, jadwal tayang per lini.
- **Kotak vonis**: stills/pratinjau menunggu keputusan, tombol cocok/ulangi.
- **Antrean persetujuan tayang satu pintu**: caption, jadwal, unggahan final
  berhenti di satu antrean; riwayat siapa menyetujui apa. Tidak ada yang
  tayang tanpa persetujuan Bagus.
- **Kotak VO**: naskah menunggu rekaman antre rapi; rekam di aplikasi,
  terkirim ke anggota yang mengerjakan.
- **Papan slot** versi ringan: daftar slot (06.30/12.00/19.00 dst) + status.
- **Monitor kuota** versi ringan: badge sisa kuota per akun, peringatan
  sebelum habis.
- **Templat perintah**: perintah sering pakai (radar momen, paket posting,
  cek channel) sekali ketuk ke anggota yang tepat.
- **Ekspor-impor konfigurasi terenkripsi**: tanpa sesi login, tanpa kunci
  mentah (allowlist, pola terbukti di SUMO 0.4).
- **Onboarding 5 menit** bahasa Indonesia: tambah akun, login, buat grup,
  pilih mandor.

### 4.7 Ditunda (berisiko berat — audit Otak)
Perpustakaan aset (file besar tetap di Drive), panel angka platform,
memori merek (cukup catatan biasa dulu), kalender interaktif drag-reschedule.
Arsip hasil v1 cukup metadata.

## 5. Keamanan fondasi (wajib lolos sebelum rilis pertama)

1. Isolasi sesi total per profil (cookie, storage, cache, service worker).
2. Cookie/token terenkripsi AES-256-GCM; kunci berbeda per profil; kunci
   induk di Android Keystore; tidak ada cookie plaintext di disk/log.
3. Binding proxy per akun sebelum koneksi pertama; tanpa fallback IP asli.
4. Log dilarang mencatat cookie, token, kata sandi, isi chat, kunci API,
   kredensial proxy. Sanitasi otomatis.
5. `allowBackup=false`, `usesCleartextTraffic=false`, build rilis
   non-debuggable, izin seminimal mungkin.
6. Kartu skill: hash + tanda tangan + pemindaian + label verifikasi.
7. Ekspor hanya terenkripsi berpassphrase (min. 12 karakter), allowlist
   field, kredensial haram ikut.
8. Risiko yang dinyatakan jujur di aplikasi: protokol langsung Muse tidak
   resmi dan multi-akun/proxy membawa risiko pembatasan akun; akun utama
   Bagus bawaan WebView saja, fitur berisiko bawaan mati.

Satu item gagal = vonis tidak layak (standar Otak).

## 6. Sistem desain

- Spasi kelipatan 4; tepi layar 16; jarak grup 8–12; jarak bagian 24.
- Teks 12/13/15/17/22. Target sentuh ≥44dp. Radius kontrol 12, kartu 16,
  lembar 20. Unsur sejenis ukuran sama.
- Panel buram penuh di semua tema termasuk mode ringan (pelajaran SUMO 0.4.3).
- Bar persen memakai lebar Compose terukur, bukan gaya inline (pelajaran
  SUMO 0.5.3 tidak berlaku di native, tapi prinsipnya sama: uji di perangkat).
- Bahasa antarmuka: Indonesia. Galat ditampilkan bahasa Indonesia dengan
  langkah berikutnya, tanpa detail internal mentah.

## 7. Urutan bangun per tahap + gerbang uji

| Tahap | Isi | Gerbang lolos |
|---|---|---|
| **1. Kerangka** (sekarang) | Blueprint, proyek Compose, ikon, 4 tab layar awal data contoh, workflow CI | Struktur valid; CI menghasilkan APK; terpasang di HP Bagus; tampilan dinilai profesional |
| 2. Akun & sesi | Tambah akun, avatar tiga lapis nyata, profil browser terisolasi, login 2–3 situs uji, proxy per akun + cek IP | Cookie A tidak terbaca di B; IP dua akun terbukti beda; sesi tidak saling menendang |
| 3. Chat grup | Peserta API + Muse pekerja, panggil bersamaan, streaming, ringkas konteks, mode mandor/paralel, monitor kuota | Grup 3 anggota menjawab terasa selancar chat pribadi; token pertama cepat; tidak ada anggota diam tanpa galat jelas |
| 4. Kartu skill | Kirim/lihat/pasang kartu skill, status per anggota, hash+tanda tangan+pemindaian | Skill contoh terpasang ke anggota lain dari grup; skill rusak/dimodifikasi ditolak |
| 5. Proyek | Ruang proyek, kotak vonis, antrean persetujuan, kotak VO, papan slot, templat perintah | Satu alur nyata (mis. vonis stills + VO) selesai dari HP tanpa bolak-balik chat |
| 6. Rilis | Ekspor-impor terenkripsi, onboarding, kunci permanen, halaman rilis, cek DJKI | Audit Otak lolos semua item §5; uji harian Bagus tanpa insiden besar |

Aturan main: satu tahap lolos gerbang dulu sebelum lanjut; insiden kecil
diperbaiki sebagai rilis kecil; SUMO tetap jalan untuk uji tujuh hari dan
tidak disentuh oleh proyek ini.

## 8. Yang dibutuhkan dari Bagus

1. **Repo GitHub baru** (mis. `fadingnotes9-cmd/kotak-segitiga`), publik atau
   privat terserah Bagus, dipilih untuk aplikasi GitHub Muse — sama seperti
   SUMO dulu, connector tidak bisa membuat repo.
2. Bila connector tidak bisa menulis `.github/workflows/` (403 seperti SUMO),
   Bagus menempel file workflow sekali dari berkas yang disiapkan.
3. Kunci tanda tangan permanen dibuat sebelum rilis pertama yang dipasang
   harian (tahap 6, atau lebih awal bila Bagus mau update tanpa uninstall).
4. Vonis tampilan kerangka tahap 1 dari HP setelah APK CI pertama jadi.
