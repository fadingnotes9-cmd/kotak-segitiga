package id.bagus.kotaksegitiga.data

import androidx.compose.ui.graphics.Color

// Model data sederhana mengikuti pola referensi Muse Multi:
// semua akun adalah akun Muse, tidak ada jenis akun yang membingungkan.
// Pembeda kita: chat grup + kartu skill (tahap 3).

enum class StatusAkun(val label: String) {
    AKTIF("Aktif"),
    BARU("Baru")
}

data class Akun(
    val id: String,
    val nama: String,
    val aksen: Color,
    val ikonPreset: String? = null,       // lapis 2 avatar
    val fotoPath: String? = null,         // lapis 1 avatar
    val status: StatusAkun = StatusAkun.BARU,
    val paket: String = "Paket gratis",
    val terakhirDibuka: String = "Belum dibuka",
    val belumDibaca: Int = 0,
    // Kuota popup token: Weekly + Additional. Null = belum sinkron,
    // ditampilkan jujur, tidak pernah persen contoh seolah nyata.
    val mingguanTerpakaiPersen: Int? = null,
    val mingguanReset: String? = null,
    val tambahanTerpakaiPersen: Int? = null,
    val tambahanSisa: String? = null,
    val terakhirSinkron: String? = null,
    val ipTerlihat: String? = null,
    // Proxy per akun (kata sandi TIDAK di sini, di penyimpanan terenkripsi)
    val proxyHost: String? = null,
    val proxyPort: Int? = null,
    val proxyPengguna: String? = null,
    val proxyAktif: Boolean = false,
    // Latar kartu: id preset ("latar-...") atau path foto custom internal
    val latarKartu: String? = null,
    // Ikut chat grup lewat protokol langsung: mati bawaan, dinyalakan
    // sadar per akun (jalur tidak resmi, risiko pembatasan akun).
    val ikutGrup: Boolean = false
) {
    val inisial: String
        get() = nama.trim().split(" ").filter { it.isNotBlank() }
            .take(2).joinToString("") { it.first().uppercase() }
            .ifBlank { "?" }

    val sisaMingguanPersen: Int?
        get() = mingguanTerpakaiPersen?.let { 100 - it }

    val kuotaTersinkron: Boolean
        get() = mingguanTerpakaiPersen != null || tambahanTerpakaiPersen != null

    // Label proxy HANYA dari pengaturan nyata akun.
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

data class PesanGrup(
    val pengirim: String,
    val isi: String,
    val dariSaya: Boolean = false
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

// ---- Contoh awal (hanya sebelum ada akun nyata; kuota kosong = belum sinkron) ----
object DataContoh {
    val akun = listOf(
        Akun(
            "a1", "SUMO", PilihanAksen[0],
            ikonPreset = "petir", status = StatusAkun.BARU
        ),
        Akun(
            "a2", "BagusUlya", PilihanAksen[3],
            ikonPreset = "wajah", status = StatusAkun.BARU
        )
    )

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

    // Pesan contoh ruang grup; chat grup nyata menyusul tahap 3.
    val pesanGrup = listOf(
        PesanGrup("Bagus", "Kita buat mirip referensi saja, pembedanya chat grup dan transfer skill."),
        PesanGrup("SUMO", "Siap, Bagus. Struktur disederhanakan, halaman proyek dihapus.", dariSaya = true),
        PesanGrup("BagusUlya", "Kartu skill di bawah ini contohnya, semua anggota bisa melihat dan memasang.")
    )
}
