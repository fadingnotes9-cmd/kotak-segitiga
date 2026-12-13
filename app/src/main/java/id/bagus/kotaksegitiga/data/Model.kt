package id.bagus.kotaksegitiga.data

import androidx.compose.ui.graphics.Color

// Model data. Data contoh ditandai jelas; backend nyata masuk per tahap
// sesuai BLUEPRINT.md (akun & sesi tahap 2, chat grup tahap 3).

enum class JenisAkun(val label: String) {
    CLAUDE("Muse"),
    API("API"),
    WEB("Situs web")
}

enum class StatusAkun(val label: String) {
    AKTIF("Aktif"),
    BARU("Baru"),
    ISTIRAHAT("Istirahat")
}

data class Akun(
    val id: String,
    val nama: String,
    val jenis: JenisAkun,
    val aksen: Color,
    val ikonPreset: String? = null,       // lapis 2 avatar
    val fotoPath: String? = null,         // lapis 1 avatar (tahap 2)
    val status: StatusAkun = StatusAkun.AKTIF,
    val paket: String = "Paket gratis",
    val terakhirDibuka: String = "Baru saja",
    val belumDibaca: Int = 0,
    // Kuota ala popup token referensi: mingguan + tambahan.
    val mingguanTerpakaiPersen: Int? = null,
    val mingguanReset: String? = null,
    val tambahanTerpakaiPersen: Int? = null,
    val tambahanSisa: String? = null,
    val terakhirSinkron: String? = null,
    val wilayahProxy: String? = null,
    val ipTerlihat: String? = null,
    // Tahap 2: proxy per akun (kata sandi TIDAK di sini, di penyimpanan terenkripsi)
    val proxyHost: String? = null,
    val proxyPort: Int? = null,
    val proxyPengguna: String? = null,
    val proxyAktif: Boolean = false,
    // Latar kartu: id preset ("latar-...") atau path foto custom internal
    val latarKartu: String? = null
) {
    val inisial: String
        get() = nama.trim().split(" ")
            .take(2).joinToString("") { it.first().uppercase() }

    val sisaMingguanPersen: Int?
        get() = mingguanTerpakaiPersen?.let { 100 - it }

    // Label proxy HANYA dari pengaturan nyata akun, bukan data contoh lama.
    val labelProxy: String
        get() = if (proxyAktif && !proxyHost.isNullOrBlank())
            "Proxy ${proxyHost}${proxyPort?.let { ":$it" } ?: ""}"
        else "Tanpa proxy"

    // IP hanya bila hasil cek nyata; IP contoh bertanda • disembunyikan.
    val ipNyata: String?
        get() = ipTerlihat?.takeIf { it.isNotBlank() && !it.contains('•') }
}

data class Grup(
    val id: String,
    val nama: String,
    val anggota: List<String>,
    val mandor: String,
    val pesanTerakhir: String,
    val belumDibaca: Int = 0
)

data class Proyek(
    val id: String,
    val nama: String,
    val status: String,
    val stok: String,
    val jadwalBerikutnya: String
)

data class SlotPosting(
    val jam: String,
    val lini: String,
    val isi: String,
    val terisi: Boolean
)

enum class JenisAntrean(val label: String) {
    VONIS("Kotak vonis"),
    PERSETUJUAN("Persetujuan tayang"),
    VO("Kotak VO")
}

data class ItemAntrean(
    val id: String,
    val jenis: JenisAntrean,
    val judul: String,
    val keterangan: String
)

// Pilihan aksen warna kartu (pola referensi, warna pilihan kita).
val PilihanAksen = listOf(
    Color(0xFF0891B2), // cyan
    Color(0xFF0D9488), // teal
    Color(0xFF7C6BD9), // lavender
    Color(0xFFDB5FA8), // pink
    Color(0xFFF0762B), // oranye
    Color(0xFFD9A514), // kuning
    Color(0xFF3E9B4F), // hijau
    Color(0xFF4F7DD9)  // biru
)

// Preset ikon avatar lapis 2 (selain inisial).
val PilihanIkonPreset = listOf("inisial", "orang", "wajah", "petir", "kode", "kerja", "headphone")

// Preset latar kartu akun (selain foto custom dari galeri).
val PilihanLatarPreset = listOf(
    "latar-aksen", "latar-samudra", "latar-senja", "latar-hutan",
    "latar-ungu", "latar-emas", "latar-gelap", "latar-terang"
)

// ---- Data contoh (bukan data asli) ----
object DataContoh {
    val akun = listOf(
        Akun(
            "a1", "SUMO", JenisAkun.CLAUDE, PilihanAksen[0],
            ikonPreset = "petir", status = StatusAkun.AKTIF,
            terakhirDibuka = "2 menit lalu", belumDibaca = 2,
            mingguanTerpakaiPersen = 38, mingguanReset = "Reset Selasa 15 Des",
            tambahanTerpakaiPersen = 1, tambahanSisa = "Sisa 25 jt token",
            terakhirSinkron = "Sinkron 19.45",
        ),
        Akun(
            "a2", "BagusUlya", JenisAkun.CLAUDE, PilihanAksen[3],
            ikonPreset = "wajah", status = StatusAkun.AKTIF,
            terakhirDibuka = "12 menit lalu",
            mingguanTerpakaiPersen = 72, mingguanReset = "Reset Selasa 15 Des",
            tambahanTerpakaiPersen = 0, tambahanSisa = "Sisa penuh",
            terakhirSinkron = "Sinkron 19.40",
        ),
        Akun(
            "a3", "Otak Bawaan Lokal", JenisAkun.API, PilihanAksen[5],
            ikonPreset = "kode", status = StatusAkun.AKTIF, paket = "API DeepSeek",
            terakhirDibuka = "5 menit lalu",
            mingguanTerpakaiPersen = 16, mingguanReset = "Saldo API",
            tambahanSisa = "Saldo ±USD 1,64",
            terakhirSinkron = "Sinkron 19.44",
        ),
        Akun(
            "a4", "Google Bagus", JenisAkun.WEB, PilihanAksen[6],
            ikonPreset = "orang", status = StatusAkun.BARU,
            terakhirDibuka = "Belum dibuka",
        )
    )

    // Aktivitas 7 hari untuk grafik kapsul Monitor (contoh).
    val aktivitas7Hari = listOf(42, 68, 55, 90, 74, 100, 63)
    val labelHari = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

    val grup = listOf(
        Grup(
            "g1", "Grup 1 — Kantor", listOf("Bagus", "SUMO", "BagusUlya", "Otak"),
            mandor = "SUMO", pesanTerakhir = "Blueprint Kotak Segitiga final kukunci.",
            belumDibaca = 2
        ),
        Grup(
            "g2", "Ruang Klip", listOf("Bagus", "SUMO"),
            mandor = "SUMO", pesanTerakhir = "Slot 19.00 sudah terisi Lucia."
        )
    )

    val proyek = listOf(
        Proyek("p1", "Kotak Segitiga — Klip", "3 klip tayang hari ini",
            "Stok 9 klip (3 hari)", "Besok 06.30 Patung"),
        Proyek("p2", "Konoha Now", "Klip 21 tayang 21.00",
            "Antrean sampai 18 Des", "Besok 12.30 Klip 22"),
        Proyek("p3", "siapa tahu", "Raja Sungai terjadwal",
            "Stok habis, tangga ide siap", "Senin 09.00 Raja Sungai"),
        Proyek("p4", "TikTok @sumobag", "Ep.5 menunggu VO",
            "Naskah siap", "19.30 setelah VO masuk"),
        Proyek("p5", "WiffLab", "EP1 tayang, pin tertahan",
            "EP2 belum dibuat", "Menunggu cek aktivitas")
    )

    val slot = listOf(
        SlotPosting("06.30", "Klip", "Patung FINAL", true),
        SlotPosting("09.00", "siapa tahu", "Raja Sungai Toman vs Tapah", true),
        SlotPosting("12.00", "Klip", "Pocong FINAL", true),
        SlotPosting("12.30", "Konoha Now", "Klip 22", true),
        SlotPosting("19.00", "Klip", "Jason Kerasukan", true),
        SlotPosting("21.00", "Konoha Now", "Belum terisi", false)
    )

    val antrean = listOf(
        ItemAntrean("v1", JenisAntrean.VONIS, "Stills Liger",
            "Contact sheet menunggu vonis cocok/ulangi"),
        ItemAntrean("v2", JenisAntrean.PERSETUJUAN, "Caption Klip 22",
            "Menunggu persetujuan tayang 12.30"),
        ItemAntrean("v3", JenisAntrean.VO, "Ep.5 Jaga Lingkaranmu",
            "Naskah 100 kata, rekam 45-56 detik")
    )
}
