package id.bagus.kotaksegitiga.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

// Klien chat OpenAI-compatible untuk anggota API grup.
// Contoh DeepSeek: endpoint https://api.deepseek.com/v1, model deepseek-chat.
// Jawaban mengalir (SSE) potongan demi potongan ke onPotongan.
// Kunci API dibaca dari penyimpanan terenkripsi Keystore, tidak pernah
// ditulis ke berkas grup atau log.

fun kunciApiAnggota(context: Context, anggotaId: String): String =
    ambilRahasia(context, "api_$anggotaId")

fun simpanKunciApiAnggota(context: Context, anggotaId: String, kunci: String) {
    simpanRahasia(context, "api_$anggotaId", kunci)
}

/**
 * Kirim pesan ke satu anggota API. Panggil dari Dispatchers.IO.
 * [konteksSistem] berisi skill terpasang anggota itu.
 * [riwayat] ringkas: pasangan (peran, isi) peran "user"/"assistant".
 * Mengembalikan teks jawaban penuh, atau galat beralasan jelas.
 */
fun kirimKeAnggotaApi(
    context: Context,
    anggota: AnggotaApi,
    konteksSistem: String,
    riwayat: List<Pair<String, String>>,
    pesanBaru: String,
    onPotongan: (String) -> Unit
): Result<String> {
    val kunci = kunciApiAnggota(context, anggota.id)
    if (kunci.isBlank()) {
        return Result.failure(IllegalStateException(
            "Kunci API ${anggota.nama} belum diisi. Ketuk anggota di grup, " +
                "isi kunci API-nya, lalu kirim lagi."))
    }
    val dasar = anggota.endpoint.trim().trimEnd('/')
    if (!dasar.startsWith("https://")) {
        return Result.failure(IllegalStateException(
            "Endpoint ${anggota.nama} harus https, contoh https://api.deepseek.com/v1"))
    }
    val urlChat = if (dasar.endsWith("/chat/completions")) dasar
        else "$dasar/chat/completions"

    val pesan = JSONArray()
    if (konteksSistem.isNotBlank()) {
        pesan.put(JSONObject().apply {
            put("role", "system"); put("content", konteksSistem)
        })
    }
    riwayat.takeLast(20).forEach { (peran, isi) ->
        pesan.put(JSONObject().apply {
            put("role", peran); put("content", isi.take(4000))
        })
    }
    pesan.put(JSONObject().apply {
        put("role", "user"); put("content", pesanBaru)
    })

    val badan = JSONObject().apply {
        put("model", anggota.model.ifBlank { "deepseek-chat" })
        put("messages", pesan)
        put("stream", true)
    }

    var koneksi: HttpURLConnection? = null
    return try {
        koneksi = (URL(urlChat).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 20000
            readTimeout = 120000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Authorization", "Bearer $kunci")
            setRequestProperty("Accept", "text/event-stream")
        }
        koneksi.outputStream.use { it.write(badan.toString().toByteArray()) }
        val kode = koneksi.responseCode
        if (kode !in 200..299) {
            val galat = runCatching {
                BufferedReader(InputStreamReader(koneksi.errorStream)).readText()
            }.getOrDefault("")
            val sebab = runCatching {
                JSONObject(galat).optJSONObject("error")?.optString("message")
            }.getOrNull()?.ifBlank { null } ?: galat.take(200)
            return Result.failure(IllegalStateException(
                "API ${anggota.nama} menjawab HTTP $kode: $sebab"))
        }
        val penuh = StringBuilder()
        BufferedReader(InputStreamReader(koneksi.inputStream)).use { pembaca ->
            var baris = pembaca.readLine()
            while (baris != null) {
                val bersih = baris.trim()
                if (bersih.startsWith("data:")) {
                    val data = bersih.removePrefix("data:").trim()
                    if (data == "[DONE]") break
                    val potongan = runCatching {
                        JSONObject(data)
                            .optJSONArray("choices")
                            ?.optJSONObject(0)
                            ?.optJSONObject("delta")
                            ?.optString("content")
                            ?: JSONObject(data)
                                .optJSONArray("choices")
                                ?.optJSONObject(0)
                                ?.optJSONObject("message")
                                ?.optString("content")
                            ?: ""
                    }.getOrDefault("")
                    if (potongan.isNotEmpty()) {
                        penuh.append(potongan)
                        onPotongan(penuh.toString())
                    }
                } else if (bersih.startsWith("{")) {
                    // Sebagian penyedia mengabaikan stream dan menjawab JSON utuh.
                    val isi = runCatching {
                        JSONObject(bersih)
                            .optJSONArray("choices")
                            ?.optJSONObject(0)
                            ?.optJSONObject("message")
                            ?.optString("content") ?: ""
                    }.getOrDefault("")
                    if (isi.isNotEmpty()) {
                        penuh.append(isi)
                        onPotongan(penuh.toString())
                    }
                }
                baris = pembaca.readLine()
            }
        }
        if (penuh.isBlank()) {
            Result.failure(IllegalStateException(
                "API ${anggota.nama} menjawab kosong. Periksa nama model " +
                    "(${anggota.model}) dan saldo/kunci API."))
        } else {
            Result.success(penuh.toString())
        }
    } catch (e: Exception) {
        Result.failure(IllegalStateException(
            "Gagal menghubungi API ${anggota.nama}: ${e.message ?: "galat jaringan"}"))
    } finally {
        runCatching { koneksi?.disconnect() }
    }
}
