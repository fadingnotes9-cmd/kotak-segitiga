package id.bagus.kotaksegitiga.data

import android.content.Context
import id.bagus.kotaksegitiga.sesi.cookieAkun
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.InetSocketAddress
import java.net.Proxy
import java.net.URL
import java.util.Base64

// Fondasi protokol langsung Muse, diadopsi dari cara aplikasi SUMO kita
// (protocol_muse.rs): sesi/cookie akun dari profil browser dipakai untuk
// bicara ke server Muse meniru klien web.
//
// Status jujur v0.5.1: tahap yang sudah dipindah dan bisa dibuktikan di HP
// adalah (1) cek sesi POST /api/auth/check, (2) bangunkan VM
// /api/hatch/vm/wake, (3) sewa VM /api/hatch/lease-vm, (4) token gateway
// /api/hatch/token. Tahap berikutnya di SUMO adalah sambungan Noise
// terenkripsi (Noise_XX_25519_AESGCM_SHA256) ke gateway + bingkai
// protobuf untuk kirim/terima isi pesan; itu belum dipindah utuh, jadi
// isi pesan grup belum terkirim lewat jalur ini dan aplikasi mengatakannya
// terang-terangan, tidak berpura-pura berhasil.
//
// Cookie/token tidak pernah masuk log dan hanya dikirim ke muse.ai.

const val PENANDA_GRUP = "[Grup Kotak Segitiga]"

fun judulPercakapanGrup(): String = "$PENANDA_GRUP Grup 1 — Kantor"

private fun koneksiMuse(
    context: Context,
    akun: Akun,
    jalur: String,
    cookie: String
): HttpURLConnection {
    val url = URL("https://muse.ai$jalur")
    val hostProxy = akun.proxyHost
    val portProxy = akun.proxyPort
    val koneksi = if (akun.proxyAktif && !hostProxy.isNullOrBlank() &&
        portProxy != null
    ) {
        val proxy = Proxy(
            Proxy.Type.HTTP,
            InetSocketAddress(hostProxy, portProxy)
        )
        url.openConnection(proxy) as HttpURLConnection
    } else {
        url.openConnection() as HttpURLConnection
    }
    koneksi.requestMethod = "POST"
    koneksi.connectTimeout = 15000
    koneksi.readTimeout = 30000
    koneksi.doOutput = true
    koneksi.setRequestProperty("Cookie", cookie)
    koneksi.setRequestProperty("Origin", "https://muse.ai")
    koneksi.setRequestProperty("Referer", "https://muse.ai/")
    koneksi.setRequestProperty("Accept", "application/json")
    koneksi.setRequestProperty("Content-Type", "application/json")
    koneksi.setRequestProperty("Sec-Fetch-Site", "same-origin")
    koneksi.setRequestProperty("Sec-Fetch-Mode", "cors")
    koneksi.setRequestProperty("Sec-Fetch-Dest", "empty")
    if (akun.proxyAktif && !akun.proxyPengguna.isNullOrBlank()) {
        val sandi = ambilSandiProxy(context, akun.id)
        val token = Base64.getEncoder()
            .encodeToString("${akun.proxyPengguna}:$sandi".toByteArray())
        koneksi.setRequestProperty("Proxy-Authorization", "Basic $token")
    }
    return koneksi
}

private fun postJson(
    context: Context,
    akun: Akun,
    jalur: String,
    cookie: String,
    badan: JSONObject
): Pair<Int, String> {
    val koneksi = koneksiMuse(context, akun, jalur, cookie)
    try {
        koneksi.outputStream.use { it.write(badan.toString().toByteArray()) }
        val kode = koneksi.responseCode
        val teks = runCatching {
            val aliran = if (kode in 200..299) koneksi.inputStream
            else koneksi.errorStream
            aliran?.bufferedReader()?.readText() ?: ""
        }.getOrDefault("")
        return kode to teks
    } finally {
        runCatching { koneksi.disconnect() }
    }
}

/**
 * Uji fondasi protokol langsung akun ini. Panggil dari Dispatchers.IO.
 * Mengembalikan laporan per tahap; cookie/token tidak ditampilkan.
 */
fun ujiProtokolMuse(context: Context, akun: Akun): String {
    val cookie = cookieAkun(akun, "https://muse.ai/")?.trim().orEmpty()
    if (cookie.isBlank()) {
        return "Akun ${akun.nama} belum punya sesi login di profil " +
            "browsernya. Buka tab Akun, Buka Muse, login dulu, lalu uji lagi."
    }
    val laporan = StringBuilder()
    try {
        // 1) Cek sesi
        val (kodeAuth, badanAuth) = postJson(
            context, akun, "/api/auth/check", cookie, JSONObject()
        )
        val okAuth = runCatching {
            JSONObject(badanAuth).optBoolean("ok", false)
        }.getOrDefault(false)
        if (kodeAuth == 401 || kodeAuth == 403 || !okAuth) {
            return "Tahap 1 cek sesi GAGAL (HTTP $kodeAuth): sesi akun " +
                "${akun.nama} belum login atau sudah kedaluwarsa. Login " +
                "ulang lewat browser akun, lalu uji lagi."
        }
        laporan.append("✓ Tahap 1 cek sesi: login akun ${akun.nama} terbaca server Muse.\n")

        // 2) Bangunkan VM (best-effort, seperti SUMO)
        runCatching {
            postJson(
                context, akun, "/api/hatch/vm/wake", cookie,
                JSONObject().put("retry_count", 0)
            )
        }
        laporan.append("✓ Tahap 2 bangunkan VM: permintaan terkirim.\n")

        // 3) Sewa VM
        var gateway = ""
        var vmName = ""
        var statusLease = ""
        for (vmType in listOf("standard", "hatch_vm")) {
            val (kode, badan) = postJson(
                context, akun, "/api/hatch/lease-vm", cookie,
                JSONObject().put("vmType", vmType)
            )
            if (kode == 401 || kode == 403) {
                return laporan.toString() +
                    "Tahap 3 sewa VM GAGAL (HTTP $kode): sesi ditolak server."
            }
            val v = runCatching { JSONObject(badan) }.getOrNull() ?: continue
            statusLease = v.optString("status")
            gateway = v.optString("gatewayUrl")
            vmName = v.optString("vmName")
            if (statusLease == "assigned" && gateway.isNotBlank()) break
        }
        if (statusLease != "assigned" || gateway.isBlank()) {
            return laporan.toString() +
                "Tahap 3 sewa VM belum berhasil (status: " +
                "${statusLease.ifBlank { "tidak terbaca" }}). VM akun ini " +
                "mungkin sedang disiapkan; coba lagi beberapa saat. " +
                "Ini bukan kegagalan login."
        }
        laporan.append("✓ Tahap 3 sewa VM: VM akun teralokasi (gateway terbaca).\n")

        // 4) Token gateway (nilai token tidak ditampilkan)
        val (kodeToken, badanToken) = postJson(
            context, akun, "/api/hatch/token", cookie,
            JSONObject().put("vmAddress", gateway).put("vmName", vmName)
        )
        val adaToken = runCatching {
            JSONObject(badanToken).optString("token").isNotBlank()
        }.getOrDefault(false)
        if (!adaToken) {
            return laporan.toString() +
                "Tahap 4 token gateway GAGAL (HTTP $kodeToken): server " +
                "tidak memberi token untuk VM akun ini."
        }
        laporan.append("✓ Tahap 4 token gateway: token diterima (tidak ditampilkan).\n")
        laporan.append(
            "Fondasi protokol langsung akun ${akun.nama} LOLOS sampai " +
                "token gateway. Tahap kirim/terima isi pesan (sambungan " +
                "Noise terenkripsi + protobuf, seperti SUMO) belum " +
                "dipindah utuh di versi ini."
        )
        return laporan.toString()
    } catch (e: Exception) {
        return laporan.toString() +
            "Uji protokol berhenti: ${e.message ?: "galat jaringan"}. " +
            if (akun.proxyAktif) {
                "Proxy akun aktif; bila proxy mati koneksi TIDAK dialihkan " +
                    "diam-diam ke IP asli."
            } else {
                "Periksa koneksi internet."
            }
    }
}
