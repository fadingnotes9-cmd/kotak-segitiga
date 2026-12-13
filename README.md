# Kotak Segitiga

Aplikasi Android baru milik Bagus: ruang kerja multi-AI yang ringan —
chat grup antar Muse dan API lain selancar chat pribadi, kartu skill
di grup, login browser terisolasi per akun, proxy stabil per akun,
ruang proyek per lini, kotak vonis, kotak VO, papan slot, monitor kuota.

Berdiri sendiri, **bukan** upgrade SUMO. Blueprint lengkap: [BLUEPRINT.md](BLUEPRINT.md).

- Package: `id.bagus.kotaksegitiga`
- Kotlin + Jetpack Compose + Material 3, min SDK 26
- Build APK lewat GitHub Actions (`.github/workflows/build-apk.yml`)

## Status

Tahap 1 — kerangka: empat tab (Akun, Grup, Proyek, Vonis) dengan data
contoh yang ditandai jelas. Backend masuk per tahap sesuai blueprint.
