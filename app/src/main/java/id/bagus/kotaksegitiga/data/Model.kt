package id.bagus.kotaksegitiga.data

import androidx.compose.ui.graphics.Color

// Model data tahap 1. Data contoh ditandai jelas; backend nyata masuk
// per tahap sesuai BLUEPRINT.md (akun & sesi tahap 2, chat grup tahap 3).

enum class JenisAkun(val label: String) {
    CLAUDE("Muse"),
    API("API"),
    WEB("Situs web")
}

data class Akun(
    val id: String,
    val nama: String,
    val jenis: JenisAkun,
    val aksen: Color,
    val ikonPreset: String? = null,      // lapis 2 avatar
    val fotoPath: String? = null,        // lapis 1 avatar (tahap 2)
    val sisaKuotaPersen: Int? = null,    // monitor kuota ringkas
    val wilayahProxy: String? = null,    // indikator proxy per akun
    val ipTerlihat: String? = null
) {
    val inisial: String
        get() = nama.trim().split(" ")
            .take(2).joinToString("") { it.first().uppercase() }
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

// ---- Data contoh tahap 1 (bukan data asli) ----
object DataContoh {
    val akun = listOf(
        Akun("a1", "SUMO", JenisAkun.CLAUDE, Color(0xFF22D3EE),
            sisaKuotaPersen = 62, wilayahProxy = "Tanpa proxy (utama)"),
        Akun("a2", "BagusUlya", JenisAkun.CLAUDE, Color(0xFFF0ABFC),
            sisaKuotaPersen = 28, wilayahProxy = "Jakarta", ipTerlihat = "103.••.••.14"),
        Akun("a3", "Otak Bawaan Lokal", JenisAkun.API, Color(0xFFFBBF24),
            sisaKuotaPersen = 84, wilayahProxy = "Singapura", ipTerlihat = "128.••.••.7"),
        Akun("a4", "Google Bagus", JenisAkun.WEB, Color(0xFF34D399),
            wilayahProxy = "Jakarta", ipTerlihat = "103.••.••.21")
    )

    val grup = listOf(
        Grup("g1", "Grup 1 — Kantor", listOf("Bagus", "SUMO", "BagusUlya", "Otak"),
            mandor = "SUMO", pesanTerakhir = "Blueprint Kotak Segitiga final kukunci.",
            belumDibaca = 2),
        Grup("g2", "Ruang Klip", listOf("Bagus", "SUMO"),
            mandor = "SUMO", pesanTerakhir = "Slot 19.00 sudah terisi Lucia.")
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
