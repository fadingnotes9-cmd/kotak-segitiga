package id.bagus.kotaksegitiga.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

// Data nyata tab Grup v0.5.0: anggota API, pesan, polling, kartu skill,
// stok konten, dan antrean approval. Semua tersimpan lokal persisten.
// Kunci API TIDAK di berkas ini: di EncryptedSharedPreferences (Keystore)
// lewat simpanRahasia/ambilRahasia dengan kunci "api_<idAnggota>".

data class AnggotaApi(
    val id: String,
    val nama: String,
    val endpoint: String,   // mis. https://api.deepseek.com/v1
    val model: String       // mis. deepseek-chat
)

enum class JenisPesan { TEKS, POLLING, SKILL, SISTEM }

data class PesanChat(
    val id: String,
    val grupId: String,
    val pengirim: String,
    val isi: String,
    val waktu: Long,
    val dariSaya: Boolean = false,
    val jenis: JenisPesan = JenisPesan.TEKS,
    val refId: String? = null   // id polling / kartu skill
)

data class Polling(
    val id: String,
    val grupId: String,
    val pertanyaan: String,
    val pilihan: List<String>,
    // nama pemilih -> indeks pilihan
    val suara: Map<String, Int> = emptyMap()
) {
    fun persen(indeks: Int): Int {
        if (suara.isEmpty()) return 0
        return suara.values.count { it == indeks } * 100 / suara.size
    }
    fun jumlah(indeks: Int): Int = suara.values.count { it == indeks }
}

data class KartuSkill(
    val id: String,
    val grupId: String,
    val nama: String,
    val isi: String,
    // id anggota API yang sudah memasang
    val terpasangDi: Set<String> = emptySet()
)

enum class StatusStok(val label: String) {
    STOK("Stok"), TERJADWAL("Terjadwal"), TAYANG("Tayang")
}

data class StokKonten(
    val id: String,
    val judul: String,
    val status: StatusStok = StatusStok.STOK
)

enum class JenisApproval(val label: String) {
    HAPUS_AKUN("Hapus akun"),
    RESET_SESI("Reset sesi akun"),
    NYALAKAN_VPN("Nyalakan VPN WARP")
}

enum class StatusApproval(val label: String) {
    MENUNGGU("Menunggu"), DISETUJUI("Disetujui"), DITOLAK("Ditolak")
}

data class Approval(
    val id: String,
    val jenis: JenisApproval,
    val keterangan: String,
    val akunId: String? = null,
    val waktu: Long,
    val status: StatusApproval = StatusApproval.MENUNGGU
)

// Satu grup kantor tetap; anggota API ditambah Bagus sendiri.
const val GRUP_UTAMA_ID = "grup-utama"
const val GRUP_UTAMA_NAMA = "Grup 1 — Kantor"

private const val BERKAS_GRUP = "grup.json"

data class KeadaanGrup(
    val anggota: List<AnggotaApi> = emptyList(),
    val pesan: List<PesanChat> = emptyList(),
    val polling: List<Polling> = emptyList(),
    val skill: List<KartuSkill> = emptyList(),
    val stok: List<StokKonten> = emptyList(),
    val approval: List<Approval> = emptyList()
)

fun muatKeadaanGrup(context: Context): KeadaanGrup {
    val berkas = File(context.filesDir, BERKAS_GRUP)
    if (!berkas.exists()) return KeadaanGrup()
    return try {
        val o = JSONObject(berkas.readText())
        KeadaanGrup(
            anggota = o.optJSONArray("anggota").keDaftar { a ->
                AnggotaApi(
                    a.getString("id"), a.getString("nama"),
                    a.optString("endpoint"), a.optString("model")
                )
            },
            pesan = o.optJSONArray("pesan").keDaftar { p ->
                PesanChat(
                    id = p.getString("id"),
                    grupId = p.optString("grupId", GRUP_UTAMA_ID),
                    pengirim = p.optString("pengirim"),
                    isi = p.optString("isi"),
                    waktu = p.optLong("waktu"),
                    dariSaya = p.optBoolean("dariSaya"),
                    jenis = runCatching { JenisPesan.valueOf(p.optString("jenis")) }
                        .getOrDefault(JenisPesan.TEKS),
                    refId = p.optString("refId").ifBlank { null }
                )
            },
            polling = o.optJSONArray("polling").keDaftar { p ->
                val suaraObj = p.optJSONObject("suara") ?: JSONObject()
                val suara = mutableMapOf<String, Int>()
                suaraObj.keys().forEach { k -> suara[k] = suaraObj.optInt(k) }
                Polling(
                    id = p.getString("id"),
                    grupId = p.optString("grupId", GRUP_UTAMA_ID),
                    pertanyaan = p.optString("pertanyaan"),
                    pilihan = p.optJSONArray("pilihan").keDaftarString(),
                    suara = suara
                )
            },
            skill = o.optJSONArray("skill").keDaftar { s ->
                KartuSkill(
                    id = s.getString("id"),
                    grupId = s.optString("grupId", GRUP_UTAMA_ID),
                    nama = s.optString("nama"),
                    isi = s.optString("isi"),
                    terpasangDi = s.optJSONArray("terpasangDi")
                        .keDaftarString().toSet()
                )
            },
            stok = o.optJSONArray("stok").keDaftar { s ->
                StokKonten(
                    s.getString("id"), s.optString("judul"),
                    runCatching { StatusStok.valueOf(s.optString("status")) }
                        .getOrDefault(StatusStok.STOK)
                )
            },
            approval = o.optJSONArray("approval").keDaftar { a ->
                Approval(
                    id = a.getString("id"),
                    jenis = runCatching { JenisApproval.valueOf(a.optString("jenis")) }
                        .getOrDefault(JenisApproval.HAPUS_AKUN),
                    keterangan = a.optString("keterangan"),
                    akunId = a.optString("akunId").ifBlank { null },
                    waktu = a.optLong("waktu"),
                    status = runCatching { StatusApproval.valueOf(a.optString("status")) }
                        .getOrDefault(StatusApproval.MENUNGGU)
                )
            }
        )
    } catch (e: Exception) {
        KeadaanGrup()
    }
}

fun simpanKeadaanGrup(context: Context, k: KeadaanGrup) {
    val o = JSONObject().apply {
        put("anggota", JSONArray().apply {
            k.anggota.forEach { a ->
                put(JSONObject().apply {
                    put("id", a.id); put("nama", a.nama)
                    put("endpoint", a.endpoint); put("model", a.model)
                })
            }
        })
        put("pesan", JSONArray().apply {
            k.pesan.takeLast(500).forEach { p ->
                put(JSONObject().apply {
                    put("id", p.id); put("grupId", p.grupId)
                    put("pengirim", p.pengirim); put("isi", p.isi)
                    put("waktu", p.waktu); put("dariSaya", p.dariSaya)
                    put("jenis", p.jenis.name)
                    p.refId?.let { put("refId", it) }
                })
            }
        })
        put("polling", JSONArray().apply {
            k.polling.forEach { p ->
                put(JSONObject().apply {
                    put("id", p.id); put("grupId", p.grupId)
                    put("pertanyaan", p.pertanyaan)
                    put("pilihan", JSONArray(p.pilihan))
                    put("suara", JSONObject().apply {
                        p.suara.forEach { (nama, idx) -> put(nama, idx) }
                    })
                })
            }
        })
        put("skill", JSONArray().apply {
            k.skill.forEach { s ->
                put(JSONObject().apply {
                    put("id", s.id); put("grupId", s.grupId)
                    put("nama", s.nama); put("isi", s.isi)
                    put("terpasangDi", JSONArray(s.terpasangDi.toList()))
                })
            }
        })
        put("stok", JSONArray().apply {
            k.stok.forEach { s ->
                put(JSONObject().apply {
                    put("id", s.id); put("judul", s.judul)
                    put("status", s.status.name)
                })
            }
        })
        put("approval", JSONArray().apply {
            k.approval.takeLast(100).forEach { a ->
                put(JSONObject().apply {
                    put("id", a.id); put("jenis", a.jenis.name)
                    put("keterangan", a.keterangan)
                    a.akunId?.let { put("akunId", it) }
                    put("waktu", a.waktu); put("status", a.status.name)
                })
            }
        })
    }
    File(context.filesDir, BERKAS_GRUP).writeText(o.toString())
}

// Tambah permintaan approval dari mana pun (hapus akun, reset sesi, VPN).
fun mintaApproval(
    context: Context,
    jenis: JenisApproval,
    keterangan: String,
    akunId: String? = null
): Approval {
    val k = muatKeadaanGrup(context)
    val baru = Approval(
        id = "ap${System.currentTimeMillis()}",
        jenis = jenis, keterangan = keterangan, akunId = akunId,
        waktu = System.currentTimeMillis()
    )
    simpanKeadaanGrup(context, k.copy(approval = k.approval + baru))
    return baru
}

// Mention: "@Nama" di awal/di mana pun mengarahkan hanya ke anggota itu.
// Mengembalikan anggota yang disebut; kosong = semua menjawab.
fun anggotaDisebut(pesan: String, anggota: List<AnggotaApi>): List<AnggotaApi> =
    anggota.filter { a ->
        pesan.contains("@${a.nama}", ignoreCase = true) ||
            pesan.contains("@${a.nama.replace(" ", "")}", ignoreCase = true)
    }

private fun <T> JSONArray?.keDaftar(ubah: (JSONObject) -> T): List<T> {
    if (this == null) return emptyList()
    return List(length()) { i -> ubah(getJSONObject(i)) }
}

private fun JSONArray?.keDaftarString(): List<String> {
    if (this == null) return emptyList()
    return List(length()) { i -> optString(i) }
}
