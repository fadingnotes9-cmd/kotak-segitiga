# Kotak Segitiga

Aplikasi Android milik Bagus: multi-akun Muse sederhana seperti pola
referensi Muse Multi, pembedanya chat grup antar Muse dan API lain
serta transfer skill lewat kartu skill di grup. Login browser terisolasi
per akun, proxy stabil per akun, unduhan berkas dari browser.

Berdiri sendiri, **bukan** upgrade SUMO. Blueprint: [BLUEPRINT.md](BLUEPRINT.md).

- Package: `id.bagus.kotaksegitiga`
- Kotlin + Jetpack Compose + Material 3, min SDK 26
- Build APK lewat GitHub Actions

## Status

Versi 0.4.0 — empat tab sederhana: Akun (deck kartu geser + tile mini,
popup kuota Weekly/Additional), Monitor (RAM, ruang bebas, latensi
muse.ai, aktivitas 7 hari, kuota per akun), Grup (daftar grup, ruang
chat, kartu skill; chat nyata tahap 3), Pengaturan (tema, latar, saklar).
Tidak ada halaman Proyek/Vonis/Sesi.

Versi 0.5.1 — akun Muse bisa ikut grup lewat protokol langsung ala SUMO
(saklar Ikut grup per akun, mati bawaan, peringatan risiko), chat grup
tetap di grup (percakapan khusus grup disembunyikan dari daftar chat
akun di aplikasi), tombol Uji protokol akun ini per tahap. Kirim/terima
isi pesan akun Muse (tahap Noise + protobuf) belum dipindah utuh.
