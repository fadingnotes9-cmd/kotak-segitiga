package id.bagus.kotaksegitiga.ui.browser

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.CookieManager
import android.webkit.HttpAuthHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.app.DownloadManager
import android.net.Uri
import android.os.Environment
import android.webkit.URLUtil
import android.widget.Toast
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.rememberCoroutineScope
import id.bagus.kotaksegitiga.data.cekIpKeluar
import id.bagus.kotaksegitiga.sesi.cookieAkun
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import id.bagus.kotaksegitiga.data.Akun
import id.bagus.kotaksegitiga.data.ambilSandiProxy
import id.bagus.kotaksegitiga.sesi.bersihkanProxy
import id.bagus.kotaksegitiga.sesi.multiProfilDidukung
import id.bagus.kotaksegitiga.sesi.pasangProfil
import id.bagus.kotaksegitiga.sesi.proxyDidukung
import id.bagus.kotaksegitiga.sesi.terapkanProxy
import id.bagus.kotaksegitiga.ui.komponen.AvatarAkun
import id.bagus.kotaksegitiga.ui.tema.Spasi

private val pintasan = listOf(
    "Muse" to "https://muse.ai",
    "Claude" to "https://claude.ai",
    "Google" to "https://www.google.com",
    "ChatGPT" to "https://chatgpt.com",
    "Instagram" to "https://www.instagram.com",
    "TikTok" to "https://www.tiktok.com",
    "Facebook" to "https://www.facebook.com"
)

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun LayarBrowserAkun(akun: Akun, onTutup: () -> Unit) {
    val context = LocalContext.current
    var alamat by remember { mutableStateOf("https://muse.ai") }
    var memuat by remember { mutableStateOf(false) }
    var galat by remember { mutableStateOf<String?>(null) }
    var proxySiap by remember { mutableStateOf(false) }
    var proxyDitolak by remember { mutableStateOf(false) }
    val terisolasi = remember { multiProfilDidukung() }
    var webView by remember { mutableStateOf<WebView?>(null) }
    var pintasanTampil by remember { mutableStateOf(false) }
    var dialogIp by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun normalisasi(teks: String): String {
        val t = teks.trim()
        return when {
            t.startsWith("http://") || t.startsWith("https://") -> t
            t.contains(".") && !t.contains(" ") -> "https://$t"
            else -> "https://www.google.com/search?q=" +
                java.net.URLEncoder.encode(t, "UTF-8")
        }
    }

    LaunchedEffect(akun.id) {
        terapkanProxy(akun) { ok ->
            if (ok) proxySiap = true else proxyDitolak = true
        }
    }
    DisposableEffect(akun.id) {
        onDispose {
            webView?.destroy()
            bersihkanProxy()
        }
    }
    BackHandler {
        val wv = webView
        if (wv != null && wv.canGoBack()) wv.goBack() else onTutup()
    }

    Column(Modifier.fillMaxSize()) {
        // Kepala browser ramping dua baris (target <=15% tinggi layar):
        // baris akun + baris alamat; pintasan terlipat, dibuka seperlunya.
        Surface(color = MaterialTheme.colorScheme.surface) {
            Column(
                Modifier.statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth().height(44.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AvatarAkun(akun, ukuran = 32)
                    Spacer(Modifier.width(Spasi.grupKecil))
                    Column(Modifier.weight(1f)) {
                        Text(
                            akun.nama,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            akun.labelProxy +
                                if (terisolasi) "  •  profil terisolasi"
                                else "  •  profil TIDAK terisolasi",
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                            color = if (terisolasi)
                                MaterialTheme.colorScheme.onSurfaceVariant
                            else MaterialTheme.colorScheme.error
                        )
                    }
                    IconButton(
                        onClick = { webView?.let { if (it.canGoBack()) it.goBack() } },
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                    IconButton(
                        onClick = { webView?.reload() },
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Muat ulang")
                    }
                    IconButton(onClick = onTutup, modifier = Modifier.size(44.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "Tutup browser")
                    }
                }
                Row(
                    Modifier.fillMaxWidth().height(44.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spasi.grupKecil)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Box(
                            Modifier.fillMaxSize().padding(horizontal = 12.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (alamat.isEmpty()) {
                                Text(
                                    "Alamat situs",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            BasicTextField(
                                value = alamat,
                                onValueChange = { alamat = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                                keyboardActions = KeyboardActions(onGo = {
                                    val url = normalisasi(alamat); alamat = url
                                    if (proxySiap) webView?.loadUrl(url)
                                }),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    FilterChip(
                        selected = false,
                        onClick = {
                            dialogIp = "Mengecek IP keluar akun ${akun.nama}…"
                            scope.launch {
                                val hasil = withContext(Dispatchers.IO) {
                                    cekIpKeluar(context, akun)
                                }
                                dialogIp = hasil.fold(
                                    onSuccess = { ip ->
                                        "IP keluar akun ${akun.nama}:\n$ip\n" +
                                            if (akun.proxyAktif) "(lewat proxy)"
                                            else "(koneksi langsung, tanpa proxy)"
                                    },
                                    onFailure = { e ->
                                        "Cek IP gagal: ${e.message ?: "galat jaringan"}." +
                                            if (akun.proxyAktif)
                                                " Proxy mungkin mati; TIDAK dialihkan ke IP asli."
                                            else " Periksa koneksi internet."
                                    }
                                )
                            }
                        },
                        label = { Text("Cek IP") },
                        modifier = Modifier.height(44.dp)
                    )
                    FilterChip(
                        selected = pintasanTampil,
                        onClick = { pintasanTampil = !pintasanTampil },
                        label = { Text("Pintasan") },
                        modifier = Modifier.height(44.dp)
                    )
                }
                if (pintasanTampil) {
                    Row(
                        Modifier.fillMaxWidth().height(44.dp)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(Spasi.grupKecil),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        pintasan.forEach { (label, url) ->
                            AssistChip(
                                onClick = {
                                    alamat = url
                                    pintasanTampil = false
                                    if (proxySiap) webView?.loadUrl(url)
                                },
                                label = { Text(label) },
                                modifier = Modifier.height(44.dp)
                            )
                        }
                    }
                }
            }
        }
        if (memuat) LinearProgressIndicator(Modifier.fillMaxWidth())
        galat?.let { pesan ->
            Surface(color = MaterialTheme.colorScheme.errorContainer) {
                Text(
                    pesan,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.fillMaxWidth().padding(Spasi.grup)
                )
            }
        }
        when {
            proxyDitolak -> Box(
                Modifier.fillMaxSize().padding(Spasi.tepiLayar),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "Proxy akun ini aktif, tetapi WebView perangkat ini tidak " +
                            "mendukung proxy override. Pemuatan DIBLOKIR supaya tidak " +
                            "jatuh diam-diam ke koneksi langsung/IP asli.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(Modifier.height(Spasi.grup))
                    Button(onClick = onTutup) { Text("Tutup") }
                }
            }
            !proxySiap -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Menyiapkan profil dan proxy akun…",
                    style = MaterialTheme.typography.bodyLarge)
            }
            else -> AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        pasangProfil(this, akun)
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.loadsImagesAutomatically = true
                        settings.mediaPlaybackRequiresUserGesture = false
                        CookieManager.getInstance().setAcceptCookie(true)
                        CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                        webChromeClient = WebChromeClient()
                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(
                                view: WebView?, url: String?, favicon: Bitmap?
                            ) {
                                memuat = true; galat = null
                                url?.let { alamat = it }
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                memuat = false
                                CookieManager.getInstance().flush()
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: WebResourceError?
                            ) {
                                if (request?.isForMainFrame == true) {
                                    memuat = false
                                    galat = "Gagal memuat: ${error?.description ?: "galat jaringan"}." +
                                        if (akun.proxyAktif)
                                            " Proxy akun mungkin mati — koneksi TIDAK dialihkan ke IP asli."
                                        else ""
                                }
                            }

                            override fun onReceivedHttpAuthRequest(
                                view: WebView?,
                                handler: HttpAuthHandler?,
                                host: String?,
                                realm: String?
                            ) {
                                val pengguna = akun.proxyPengguna
                                if (akun.proxyAktif && !pengguna.isNullOrBlank() &&
                                    host == akun.proxyHost
                                ) {
                                    handler?.proceed(
                                        pengguna,
                                        ambilSandiProxy(context, akun.id)
                                    )
                                } else {
                                    handler?.cancel()
                                }
                            }
                        }
                        setDownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
                            try {
                                val namaBerkas = URLUtil.guessFileName(
                                    url, contentDisposition, mimeType
                                )
                                val permintaan = DownloadManager.Request(Uri.parse(url))
                                    .setMimeType(mimeType)
                                    .addRequestHeader("User-Agent", userAgent)
                                    .setTitle(namaBerkas)
                                    .setDescription("Unduhan akun ${akun.nama}")
                                    .setNotificationVisibility(
                                        DownloadManager.Request
                                            .VISIBILITY_VISIBLE_NOTIFY_COMPLETED
                                    )
                                    .setDestinationInExternalPublicDir(
                                        Environment.DIRECTORY_DOWNLOADS, namaBerkas
                                    )
                                cookieAkun(akun, url)?.let { cookie ->
                                    permintaan.addRequestHeader("Cookie", cookie)
                                }
                                val dm = context.getSystemService(
                                    android.content.Context.DOWNLOAD_SERVICE
                                ) as DownloadManager
                                dm.enqueue(permintaan)
                                Toast.makeText(
                                    context, "Unduhan dimulai: $namaBerkas",
                                    Toast.LENGTH_LONG
                                ).show()
                            } catch (e: Exception) {
                                Toast.makeText(
                                    context,
                                    "Unduhan gagal: ${e.message ?: "galat"}",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                        webView = this
                        loadUrl(alamat)
                    }
                }
            )
        }
        if (!terisolasi) {
            Surface(color = MaterialTheme.colorScheme.errorContainer) {
                Text(
                    "Perangkat/WebView ini tidak mendukung multi-profile: cookie akun " +
                        "berbagi profil bawaan. Jangan login akun berbeda di sini sampai " +
                        "WebView diperbarui.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.fillMaxWidth().padding(Spasi.grupKecil)
                )
            }
        }
        dialogIp?.let { pesan ->
            AlertDialog(
                onDismissRequest = { dialogIp = null },
                title = { Text("Cek IP") },
                text = { Text(pesan, style = MaterialTheme.typography.bodyLarge) },
                confirmButton = {
                    TextButton(onClick = { dialogIp = null }) { Text("Tutup") }
                }
            )
        }
        if (akun.proxyAktif && !proxyDidukung()) {
            // Sudah ditangani layar blokir di atas; baris ini pengingat jujur.
            Text(
                "Proxy override tidak didukung perangkat ini.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = Spasi.tepiLayar)
            )
        }
    }
}
