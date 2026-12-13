package id.bagus.kotaksegitiga.vpn

import android.content.Context
import com.wireguard.android.backend.GoBackend
import com.wireguard.android.backend.Tunnel
import com.wireguard.config.Config
import com.wireguard.crypto.KeyPair
import id.bagus.kotaksegitiga.data.ambilRahasia
import id.bagus.kotaksegitiga.data.simpanRahasia
import org.json.JSONObject
import java.io.BufferedReader
import java.io.ByteArrayInputStream
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import java.util.UUID

// Uji VPN WARP satu HP: WireGuard resmi + pendaftaran perangkat
// Cloudflare WARP gratis. Kunci privat dibuat di HP, disimpan
// terenkripsi Keystore, hanya kunci publik yang dikirim saat
// pendaftaran. Jalur pendaftaran bisa berubah sewaktu-waktu;
// kegagalan dilaporkan apa adanya, tidak pura-pura tersambung.
object WarpVpn {
    private var backend: GoBackend? = null
    @Volatile var tersambung: Boolean = false
        private set

    private val tunnel = object : Tunnel {
        override fun getName(): String = "warp-uji"
        override fun onStateChange(newState: Tunnel.State) {
            tersambung = newState == Tunnel.State.UP
        }
    }

    private fun backend(context: Context): GoBackend =
        backend ?: GoBackend(context.applicationContext).also { backend = it }

    /** Nyalakan tunnel. Panggil hanya setelah izin VPN sistem diberikan. */
    fun nyalakan(context: Context): Result<String> = try {
        val konfigurasi = ambilAtauDaftar(context)
        val config = Config.parse(ByteArrayInputStream(konfigurasi.toByteArray()))
        backend(context).setState(tunnel, Tunnel.State.UP, config)
        tersambung = true
        Result.success("Tunnel WARP menyala.")
    } catch (e: Exception) {
        tersambung = false
        Result.failure(IllegalStateException(
            "Uji VPN WARP gagal: ${e.message ?: e.javaClass.simpleName}. " +
                "Pendaftaran WARP memakai jalur yang bisa berubah sewaktu-waktu; " +
                "coba lagi nanti. Tidak ada status tersambung palsu."))
    }

    fun matikan(context: Context): Result<String> = try {
        backend(context).setState(tunnel, Tunnel.State.DOWN, null)
        tersambung = false
        Result.success("Tunnel WARP dimatikan.")
    } catch (e: Exception) {
        Result.failure(IllegalStateException(
            "Memmatikan WARP gagal: ${e.message ?: e.javaClass.simpleName}"))
    }

    private fun ambilAtauDaftar(context: Context): String {
        ambilRahasia(context, "warp_konfigurasi").takeIf { it.isNotBlank() }
            ?.let { return it }
        val pasanganKunci = KeyPair()
        val kunciPrivat = pasanganKunci.privateKey.toBase64()
        val kunciPublik = pasanganKunci.publicKey.toBase64()
        val badan = JSONObject()
            .put("key", kunciPublik)
            .put("install_id", UUID.randomUUID().toString())
            .put("fcm_token", "")
            .put("tos", Instant.now().toString())
            .put("type", "Android")
            .put("locale", "en_US")
            .toString()
        val koneksi = URL("https://api.cloudflareclient.com/v0a2158/reg")
            .openConnection() as HttpURLConnection
        koneksi.requestMethod = "POST"
        koneksi.connectTimeout = 15000
        koneksi.readTimeout = 15000
        koneksi.doOutput = true
        koneksi.setRequestProperty("Content-Type", "application/json")
        koneksi.setRequestProperty("CF-Client-Version", "a-6.10-2158")
        koneksi.setRequestProperty("User-Agent", "okhttp/3.12.1")
        koneksi.outputStream.use { it.write(badan.toByteArray()) }
        val kode = koneksi.responseCode
        val teks = (if (kode in 200..299) koneksi.inputStream else koneksi.errorStream)
            ?.bufferedReader()?.use(BufferedReader::readText).orEmpty()
        if (kode !in 200..299) {
            throw IllegalStateException(
                "Pendaftaran WARP ditolak server (HTTP $kode).")
        }
        val akar = JSONObject(teks)
        val config = akar.getJSONObject("config")
        val peer = config.getJSONArray("peers").getJSONObject(0)
        val alamat = config.getJSONObject("interface").getJSONObject("addresses")
        val v4 = alamat.optString("v4")
        val v6 = alamat.optString("v6")
        val endpoint = peer.getJSONObject("endpoint").optString("host")
            .ifBlank { "engage.cloudflareclient.com:2408" }
        val konfigurasi = buildString {
            appendLine("[Interface]")
            appendLine("PrivateKey = $kunciPrivat")
            appendLine("Address = ${listOf(v4, v6).filter { it.isNotBlank() }.joinToString(", ")}")
            appendLine("DNS = 1.1.1.1, 1.0.0.1")
            appendLine("MTU = 1280")
            appendLine("[Peer]")
            appendLine("PublicKey = ${peer.getString("public_key")}")
            appendLine("Endpoint = $endpoint")
            appendLine("AllowedIPs = 0.0.0.0/0, ::/0")
            appendLine("PersistentKeepalive = 25")
        }
        simpanRahasia(context, "warp_konfigurasi", konfigurasi)
        return konfigurasi
    }
}
