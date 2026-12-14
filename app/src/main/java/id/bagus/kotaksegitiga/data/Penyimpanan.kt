package id.bagus.kotaksegitiga.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.InetSocketAddress
import java.net.Proxy
import java.net.URL
import java.util.Base64

// Penyimpanan lokal persisten tahap 2.
// - Akun: JSON di penyimpanan internal aplikasi (allowBackup=false).
// - Kata sandi proxy: EncryptedSharedPreferences, kunci induk Android Keystore.
// - Foto avatar/latar: diperkecil, disimpan internal per akun.

private const val BERKAS_AKUN = "akun.json"
private const val PREF_RAHASIA = "rahasia_kotak_segitiga"
private const val PREF_UMUM = "umum_kotak_segitiga"

fun muatAkun(context: Context): MutableList<Akun> {
    val berkas = File(context.filesDir, BERKAS_AKUN)
    if (!berkas.exists()) {
        // Pertama kali: contoh awal supaya Bagus langsung bisa mencoba,
        // setelah itu semua perubahan tersimpan persisten.
        val awal = DataContoh.akun.toMutableList()
        simpanAkun(context, awal)
        return awal
    }
    return try {
        val arr = JSONArray(berkas.readText())
        MutableList(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            Akun(
                id = o.getString("id"),
                nama = o.getString("nama"),
                aksen = Color(o.optInt("aksen", PilihanAksen[0].toArgb())),
                ikonPreset = o.optString("ikonPreset").ifBlank { null },
                fotoPath = o.optString("fotoPath").ifBlank { null },
                status = runCatching { StatusAkun.valueOf(o.optString("status", "AKTIF")) }
                    .getOrDefault(StatusAkun.AKTIF),
                paket = o.optString("paket", "Paket gratis"),
                terakhirDibuka = o.optString("terakhirDibuka", "Belum dibuka"),
                belumDibaca = o.optInt("belumDibaca", 0),
                mingguanTerpakaiPersen = if (o.has("mingguan")) o.optInt("mingguan") else null,
                mingguanReset = o.optString("mingguanReset").ifBlank { null },
                tambahanTerpakaiPersen = if (o.has("tambahan")) o.optInt("tambahan") else null,
                tambahanSisa = o.optString("tambahanSisa").ifBlank { null },
                terakhirSinkron = o.optString("terakhirSinkron").ifBlank { null },
                ipTerlihat = o.optString("ipTerlihat").ifBlank { null },
                proxyHost = o.optString("proxyHost").ifBlank { null },
                proxyPort = if (o.has("proxyPort")) o.optInt("proxyPort") else null,
                proxyPengguna = o.optString("proxyPengguna").ifBlank { null },
                proxyAktif = o.optBoolean("proxyAktif", false),
                latarKartu = o.optString("latarKartu").ifBlank { null },
                ikutGrup = o.optBoolean("ikutGrup", false)
            )
        }
    } catch (e: Exception) {
        DataContoh.akun.toMutableList()
    }
}

fun simpanAkun(context: Context, daftar: List<Akun>) {
    val arr = JSONArray()
    daftar.forEach { a ->
        arr.put(JSONObject().apply {
            put("id", a.id); put("nama", a.nama)
            put("aksen", a.aksen.toArgb())
            a.ikonPreset?.let { put("ikonPreset", it) }
            a.fotoPath?.let { put("fotoPath", it) }
            put("status", a.status.name); put("paket", a.paket)
            put("terakhirDibuka", a.terakhirDibuka); put("belumDibaca", a.belumDibaca)
            a.mingguanTerpakaiPersen?.let { put("mingguan", it) }
            a.mingguanReset?.let { put("mingguanReset", it) }
            a.tambahanTerpakaiPersen?.let { put("tambahan", it) }
            a.tambahanSisa?.let { put("tambahanSisa", it) }
            a.terakhirSinkron?.let { put("terakhirSinkron", it) }
            a.ipTerlihat?.let { put("ipTerlihat", it) }
            a.proxyHost?.let { put("proxyHost", it) }
            a.proxyPort?.let { put("proxyPort", it) }
            a.proxyPengguna?.let { put("proxyPengguna", it) }
            put("proxyAktif", a.proxyAktif)
            a.latarKartu?.let { put("latarKartu", it) }
            put("ikutGrup", a.ikutGrup)
        })
    }
    File(context.filesDir, BERKAS_AKUN).writeText(arr.toString())
}

// ---- Kata sandi proxy terenkripsi (Keystore) ----

private fun prefRahasia(context: Context) = EncryptedSharedPreferences.create(
    context,
    PREF_RAHASIA,
    MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
)

fun simpanSandiProxy(context: Context, akunId: String, sandi: String) {
    prefRahasia(context).edit().apply {
        if (sandi.isBlank()) remove("proxy_$akunId") else putString("proxy_$akunId", sandi)
    }.apply()
}

fun ambilSandiProxy(context: Context, akunId: String): String =
    runCatching { prefRahasia(context).getString("proxy_$akunId", "") ?: "" }
        .getOrDefault("")

fun simpanRahasia(context: Context, kunci: String, nilai: String) {
    prefRahasia(context).edit().putString(kunci, nilai).apply()
}

fun ambilRahasia(context: Context, kunci: String): String =
    runCatching { prefRahasia(context).getString(kunci, "") ?: "" }.getOrDefault("")

fun hapusSandiProxy(context: Context, akunId: String) {
    runCatching { prefRahasia(context).edit().remove("proxy_$akunId").apply() }
}

// ---- Latar aplikasi global (preset id atau path foto) ----

fun muatLatarAplikasi(context: Context): String? =
    context.getSharedPreferences(PREF_UMUM, Context.MODE_PRIVATE)
        .getString("latar_aplikasi", null)

fun simpanLatarAplikasi(context: Context, nilai: String?) {
    context.getSharedPreferences(PREF_UMUM, Context.MODE_PRIVATE).edit().apply {
        if (nilai == null) remove("latar_aplikasi") else putString("latar_aplikasi", nilai)
    }.apply()
}

// ---- Foto galeri: perkecil dan simpan internal ----

fun simpanFotoInternal(
    context: Context,
    uri: Uri,
    namaBerkas: String,
    sisiMaks: Int
): String? {
    return try {
        val mentah = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it)
        } ?: return null
        val skala = minOf(1f, sisiMaks.toFloat() / maxOf(mentah.width, mentah.height))
        val kecil = if (skala < 1f) Bitmap.createScaledBitmap(
            mentah,
            (mentah.width * skala).toInt().coerceAtLeast(1),
            (mentah.height * skala).toInt().coerceAtLeast(1),
            true
        ) else mentah
        val tujuan = File(context.filesDir, namaBerkas)
        FileOutputStream(tujuan).use { kecil.compress(Bitmap.CompressFormat.JPEG, 85, it) }
        tujuan.absolutePath
    } catch (e: Exception) {
        null
    }
}

// ---- Cek IP keluar akun (lewat proxy akun bila aktif) ----
// Proxy gagal = galat jelas, TIDAK jatuh ke koneksi langsung.
fun cekIpKeluar(context: Context, akun: Akun): Result<String> =
    cekIp(context, akun, paksaProxy = false)

// Uji VPN/proxy akun: IP sebelum (koneksi langsung) vs sesudah (lewat
// proxy akun). Gagal = pesan jelas, TIDAK jatuh diam-diam ke IP asli.
fun ujiVpnAkun(context: Context, akun: Akun): Result<String> {
    if (akun.proxyHost.isNullOrBlank() || akun.proxyPort == null) {
        return Result.failure(IllegalStateException(
            "VPN/proxy akun ini belum diisi. Ketuk Atur VPN/Proxy, isi host " +
                "dan port dari penyedia resmi, lalu uji lagi."))
    }
    val sebelum = cekIp(context, akun.copy(proxyAktif = false), paksaProxy = false)
    val sesudah = cekIp(context, akun, paksaProxy = true)
    return sesudah.fold(
        onSuccess = { ipSesudah ->
            val ipSebelum = sebelum.getOrNull() ?: "(tidak terbaca)"
            if (ipSesudah == ipSebelum) Result.failure(IllegalStateException(
                "IP sebelum: $ipSebelum\nIP sesudah: $ipSesudah\n" +
                    "GAGAL: IP tidak berubah, proxy tidak bekerja untuk akun ini."))
            else Result.success(
                "IP sebelum (langsung): $ipSebelum\n" +
                    "IP sesudah (VPN/proxy akun): $ipSesudah\n" +
                    "LOLOS: alamat keluar akun ini berbeda lewat proxy-nya.")
        },
        onFailure = { e ->
            Result.failure(IllegalStateException(
                "IP sebelum (langsung): ${sebelum.getOrNull() ?: "(tidak terbaca)"}\n" +
                    "GAGAL lewat VPN/proxy: ${e.message ?: "galat jaringan"}.\n" +
                    "Koneksi TIDAK dialihkan diam-diam ke IP asli. Periksa host, " +
                    "port, pengguna, dan kata sandi proxy."))
        }
    )
}

private fun cekIp(context: Context, akun: Akun, paksaProxy: Boolean): Result<String> {
    val lewatProxy = paksaProxy || akun.proxyAktif
    return try {
        val url = URL("https://api.ipify.org")
        val koneksi = if (lewatProxy && !akun.proxyHost.isNullOrBlank() &&
            akun.proxyPort != null
        ) {
            val proxy = Proxy(
                Proxy.Type.HTTP,
                InetSocketAddress(akun.proxyHost, akun.proxyPort)
            )
            url.openConnection(proxy) as HttpURLConnection
        } else {
            url.openConnection() as HttpURLConnection
        }
        koneksi.connectTimeout = 8000
        koneksi.readTimeout = 8000
        if (lewatProxy && !akun.proxyPengguna.isNullOrBlank()) {
            val sandi = ambilSandiProxy(context, akun.id)
            val token = Base64.getEncoder()
                .encodeToString("${akun.proxyPengguna}:$sandi".toByteArray())
            koneksi.setRequestProperty("Proxy-Authorization", "Basic $token")
        }
        val kode = koneksi.responseCode
        if (kode !in 200..299) {
            return Result.failure(IllegalStateException("Server menjawab HTTP $kode"))
        }
        val ip = koneksi.inputStream.bufferedReader().readText().trim()
        if (ip.isBlank()) Result.failure(IllegalStateException("Jawaban IP kosong"))
        else Result.success(ip)
    } catch (e: Exception) {
        Result.failure(e)
    }
}


// ---- Preferensi sederhana (tema saklar pengaturan) ----

fun muatSaklar(context: Context, kunci: String, bawaan: Boolean): Boolean =
    context.getSharedPreferences(PREF_UMUM, Context.MODE_PRIVATE)
        .getBoolean(kunci, bawaan)

fun simpanSaklar(context: Context, kunci: String, nilai: Boolean) {
    context.getSharedPreferences(PREF_UMUM, Context.MODE_PRIVATE)
        .edit().putBoolean(kunci, nilai).apply()
}

// ---- Aktivitas nyata: hitung buka browser akun per hari (7 hari) ----

private fun kunciHari(offsetHari: Int): String {
    val kal = java.util.Calendar.getInstance()
    kal.add(java.util.Calendar.DAY_OF_YEAR, -offsetHari)
    return "aktivitas_%04d-%02d-%02d".format(
        kal.get(java.util.Calendar.YEAR),
        kal.get(java.util.Calendar.MONTH) + 1,
        kal.get(java.util.Calendar.DAY_OF_MONTH)
    )
}

fun catatAktivitasHariIni(context: Context) {
    val pref = context.getSharedPreferences(PREF_UMUM, Context.MODE_PRIVATE)
    val kunci = kunciHari(0)
    pref.edit().putInt(kunci, pref.getInt(kunci, 0) + 1).apply()
}

/** 7 hari terakhir, lama ke baru: label hari Indonesia + jumlah buka akun. */
fun muatAktivitas7Hari(context: Context): List<Pair<String, Int>> {
    val pref = context.getSharedPreferences(PREF_UMUM, Context.MODE_PRIVATE)
    val namaHari = listOf("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab")
    return (6 downTo 0).map { offset ->
        val kal = java.util.Calendar.getInstance()
        kal.add(java.util.Calendar.DAY_OF_YEAR, -offset)
        val label = namaHari[kal.get(java.util.Calendar.DAY_OF_WEEK) - 1]
        label to pref.getInt(kunciHari(offset), 0)
    }
}

// ---- Latensi muse.ai (probe ringan, dipanggil dari IO) ----

fun ukurLatensiMuse(): Result<Long> {
    return try {
        val mulai = System.nanoTime()
        val koneksi = URL("https://muse.ai").openConnection() as HttpURLConnection
        koneksi.connectTimeout = 8000
        koneksi.readTimeout = 8000
        koneksi.requestMethod = "HEAD"
        koneksi.responseCode
        koneksi.disconnect()
        Result.success((System.nanoTime() - mulai) / 1_000_000)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
