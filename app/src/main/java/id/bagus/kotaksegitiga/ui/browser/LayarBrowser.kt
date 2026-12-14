package id.bagus.kotaksegitiga.ui.browser

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.HttpAuthHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebSettings
import android.webkit.WebViewClient
import android.webkit.ConsoleMessage
import android.webkit.GeolocationPermissions
import android.webkit.PermissionRequest
import android.webkit.SafeBrowsingResponse
import android.webkit.ServiceWorkerController
import android.webkit.SslErrorHandler
import android.webkit.WebResourceResponse
import android.net.http.SslError
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewFeature
import android.os.Message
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
import androidx.compose.runtime.key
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
import id.bagus.kotaksegitiga.sesi.flushCookieAkun
import id.bagus.kotaksegitiga.sesi.pasangProfil
import id.bagus.kotaksegitiga.sesi.terimaCookieAkun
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


/**
 * Konfigurasi WebView untuk situs aplikasi modern (muse.ai).
 * Dipakai WebView utama DAN popup OAuth supaya tidak ada perbedaan.
 *
 * Pelajaran v0.4.2 (Google bisa, Muse hitam):
 * - Tema aplikasi gelap memicu penggelapan otomatis WebView; situs yang
 *   sudah gelap (muse.ai) jadi hitam-di-atas-hitam. Matikan force dark.
 * - useWideViewPort/loadWithOverviewMode membuat layout desktop 980px;
 *   aplikasi responsif Muse salah hitung tinggi. Pakai viewport mobile.
 * - Cookie pihak ketiga dipasang ke profil akun (terimaCookieAkun).
 */
@SuppressLint("SetJavaScriptEnabled")
private fun konfigurasiWebView(wv: WebView, akun: Akun) {
    pasangProfil(wv, akun)
    wv.setBackgroundColor(android.graphics.Color.WHITE)
    wv.setLayerType(android.view.View.LAYER_TYPE_HARDWARE, null)
    val st = wv.settings
    st.javaScriptEnabled = true
    st.domStorageEnabled = true
    @Suppress("DEPRECATION") st.databaseEnabled = true
    st.loadsImagesAutomatically = true
    st.blockNetworkImage = false
    st.blockNetworkLoads = false
    st.cacheMode = WebSettings.LOAD_DEFAULT
    st.mediaPlaybackRequiresUserGesture = false
    st.userAgentString = st.userAgentString
        .replace("; wv", "")
        .replace(Regex(" Version/[0-9.]+"), "")
    st.useWideViewPort = false
    st.loadWithOverviewMode = false
    st.setSupportZoom(true)
    st.builtInZoomControls = true
    st.displayZoomControls = false
    st.textZoom = 100
    st.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
    st.javaScriptCanOpenWindowsAutomatically = true
    st.setSupportMultipleWindows(true)
    st.allowFileAccess = false
    st.allowContentAccess = true
    st.setGeolocationEnabled(false)
    if (android.os.Build.VERSION.SDK_INT >= 26) st.safeBrowsingEnabled = true
    if (WebViewFeature.isFeatureSupported(WebViewFeature.FORCE_DARK)) {
        WebSettingsCompat.setForceDark(st, WebSettingsCompat.FORCE_DARK_OFF)
    }
    if (WebViewFeature.isFeatureSupported(WebViewFeature.ALGORITHMIC_DARKENING)) {
        WebSettingsCompat.setAlgorithmicDarkeningAllowed(st, false)
    }
    // Service worker (PWA muse.ai): izinkan akses konten, jangan blokir jaringan.
    runCatching {
        val sw = ServiceWorkerController.getInstance().serviceWorkerWebSettings
        sw.allowContentAccess = true
        sw.allowFileAccess = false
        sw.blockNetworkLoads = false
    }
    st.layoutAlgorithm = WebSettings.LayoutAlgorithm.NORMAL
    // Hero muse.ai muncul lewat animasi/IntersectionObserver: renderer
    // tidak boleh dijeda karena WebView dianggap tidak terlihat di Compose.
    wv.setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false)
    st.setOffscreenPreRaster(true)
    terimaCookieAkun(wv, akun)
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun LayarBrowserAkun(akun: Akun, onTutup: () -> Unit) {
    val context = LocalContext.current
    var alamat by remember { mutableStateOf("https://muse.ai") }
    var memuat by remember { mutableStateOf(false) }
    var progres by remember { mutableStateOf(0) }
    var generasiWebView by remember { mutableStateOf(0) }
    var galat by remember { mutableStateOf<String?>(null) }
    var proxySiap by remember { mutableStateOf(false) }
    var proxyDitolak by remember { mutableStateOf(false) }
    val terisolasi = remember { multiProfilDidukung() }
    var webView by remember { mutableStateOf<WebView?>(null) }
    var pintasanTampil by remember { mutableStateOf(false) }
    var dialogIp by remember { mutableStateOf<String?>(null) }
    var sudahMuatBersih by remember { mutableStateOf(false) }
    val vpnAktif = remember {
        runCatching {
            val cm = context.getSystemService(
                android.content.Context.CONNECTIVITY_SERVICE
            ) as android.net.ConnectivityManager
            val caps = cm.getNetworkCapabilities(cm.activeNetwork)
            caps?.hasTransport(
                android.net.NetworkCapabilities.TRANSPORT_VPN
            ) == true
        }.getOrDefault(false)
    }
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
                        AssistChip(
                            onClick = {
                                // Mode kompatibilitas Muse: UA desktop
                                // Chrome + viewport lebar + muat bersih.
                                // Jalan keluar bila tampilan mobile Muse
                                // tetap hitam di WebView perangkat ini.
                                pintasanTampil = false
                                sudahMuatBersih = true
                                galat = null
                                webView?.let { wv ->
                                    wv.settings.userAgentString =
                                        "Mozilla/5.0 (X11; Linux x86_64) " +
                                        "AppleWebKit/537.36 (KHTML, like Gecko) " +
                                        "Chrome/131.0.0.0 Safari/537.36"
                                    wv.settings.useWideViewPort = true
                                    wv.settings.loadWithOverviewMode = true
                                    wv.clearCache(true)
                                    alamat = "https://muse.ai/"
                                    wv.loadUrl("https://muse.ai/")
                                }
                            },
                            label = { Text("Mode kompatibilitas Muse") },
                            modifier = Modifier.height(44.dp)
                        )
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
        if (vpnAktif) {
            Surface(color = MaterialTheme.colorScheme.errorContainer) {
                Text(
                    "VPN/WARP sedang aktif untuk seluruh HP. Bila Muse " +
                        "tampil hitam, matikan WARP di Pengaturan lalu " +
                        "muat ulang — IP Cloudflare bisa ditolak muse.ai.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.fillMaxWidth().padding(Spasi.grupKecil)
                )
            }
        }
        if (memuat) {
            LinearProgressIndicator(
                progress = { (progres.coerceIn(0, 100)) / 100f },
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                "Memuat halaman… $progres%",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = Spasi.grup, vertical = 2.dp)
            )
        }
        galat?.let { pesan ->
            Surface(color = MaterialTheme.colorScheme.errorContainer) {
                Row(
                    Modifier.fillMaxWidth().padding(Spasi.grup),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        pesan,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f)
                    )
                    Button(onClick = {
                        galat = null
                        sudahMuatBersih = true
                        val wv = webView
                        if (wv == null) generasiWebView++
                        else {
                            wv.clearCache(true)
                            alamat = "https://muse.ai/"
                            wv.loadUrl("https://muse.ai/")
                        }
                    }) { Text("Muse bersih") }
                    Button(onClick = {
                        galat = null
                        val wv = webView
                        if (wv == null) generasiWebView++ else wv.reload()
                    }) { Text("Coba lagi") }
                }
            }
        }
        when {
            proxyDitolak -> Box(
                Modifier.fillMaxWidth().weight(1f).padding(Spasi.tepiLayar),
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
            !proxySiap -> Box(
                Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("Menyiapkan profil dan proxy akun…",
                    style = MaterialTheme.typography.bodyLarge)
            }
            else -> key(generasiWebView) { AndroidView(
                // weight(1f), BUKAN fillMaxSize: di dalam Column fillMaxSize
                // membuat WebView setinggi layar penuh + kepala, konten
                // tengah muse.ai (100vh) jatuh di bawah lipatan = hitam.
                modifier = Modifier.fillMaxWidth().weight(1f),
                factory = { ctx ->
                    WebView(ctx).apply {
                        konfigurasiWebView(this, akun)
                        // Sekali di v0.4.3: buang cache HTTP basi dari muatan
                        // hitam versi lama (service worker/asset lama bisa
                        // menyajikan cangkang kosong terus). Cookie dan
                        // penyimpanan login TIDAK disentuh.
                        val prefs = ctx.getSharedPreferences(
                            "browser", android.content.Context.MODE_PRIVATE
                        )
                        if (!prefs.getBoolean("cache_bersih_043", false)) {
                            clearCache(true)
                            prefs.edit().putBoolean("cache_bersih_043", true).apply()
                        }
                        webChromeClient = object : WebChromeClient() {
                            override fun onConsoleMessage(
                                consoleMessage: ConsoleMessage?
                            ): Boolean {
                                // Galat JS halaman dicatat untuk diagnosis,
                                // tidak ditampilkan sebagai banner spam.
                                if (consoleMessage?.messageLevel() ==
                                    ConsoleMessage.MessageLevel.ERROR
                                ) {
                                    android.util.Log.w(
                                        "KotakSegitiga",
                                        "JS: " + (consoleMessage.message() ?: "")
                                    )
                                }
                                return true
                            }

                            override fun onPermissionRequest(request: PermissionRequest?) {
                                // Hanya media terproteksi (DRM) yang diizinkan;
                                // kamera/mikrofon ditolak (tidak ada izinnya),
                                // supaya permintaan tidak menggantung halaman.
                                val diizinkan = request?.resources?.filter {
                                    it == PermissionRequest.RESOURCE_PROTECTED_MEDIA_ID
                                }?.toTypedArray() ?: emptyArray()
                                if (diizinkan.isNotEmpty()) request?.grant(diizinkan)
                                else request?.deny()
                            }

                            override fun onGeolocationPermissionsShowPrompt(
                                origin: String?,
                                callback: GeolocationPermissions.Callback?
                            ) {
                                callback?.invoke(origin, false, false)
                            }

                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                progres = newProgress
                                memuat = newProgress in 1..99
                            }

                            // Popup OAuth / target=_blank: muat di WebView
                            // utama akun ini (profil sama), jangan mati diam.
                            override fun onCreateWindow(
                                view: WebView?, isDialog: Boolean,
                                isUserGesture: Boolean, resultMsg: Message?
                            ): Boolean {
                                val induk = view ?: return false
                                val anak = WebView(induk.context)
                                konfigurasiWebView(anak, akun)
                                anak.webChromeClient = object : WebChromeClient() {
                                    override fun onCloseWindow(window: WebView?) {
                                        window?.destroy()
                                    }
                                }
                                anak.webViewClient = object : WebViewClient() {
                                    // Popup OAuth dibiarkan menyelesaikan alurnya
                                    // sendiri di profil yang sama (opener/POST
                                    // tidak dirusak). Begitu mendarat kembali
                                    // di muse.ai, serahkan ke WebView utama.
                                    override fun onPageFinished(v: WebView?, url: String?) {
                                        flushCookieAkun(akun)
                                        val host = url?.let {
                                            runCatching { Uri.parse(it).host }.getOrNull()
                                        }
                                        if (host == "muse.ai" && url != null) {
                                            induk.loadUrl(url)
                                            v?.destroy()
                                        }
                                    }
                                }
                                val transport = resultMsg?.obj as? WebView.WebViewTransport
                                transport?.webView = anak
                                resultMsg?.sendToTarget()
                                return true
                            }
                        }
                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(
                                view: WebView?, url: String?, favicon: Bitmap?
                            ) {
                                memuat = true; galat = null
                                url?.let { alamat = it }
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                memuat = false
                                flushCookieAkun(akun)
                                // Deteksi halaman Muse kosong (hitam, hanya
                                // pill bawah): ukur teks terlihat setelah
                                // halaman menetap, lalu muat bersih sekali
                                // tanpa parameter (aymh_complete dsb).
                                val host = url?.let {
                                    runCatching { Uri.parse(it).host }.getOrNull()
                                }
                                if (host == "muse.ai" && view != null) {
                                    // Chat grup tetap di grup: percakapan
                                    // khusus grup disembunyikan dari daftar
                                    // chat akun di aplikasi ini (penyaringan
                                    // tampilan; di muse.ai resmi percakapan
                                    // itu tetap ada di akun tersebut).
                                    view.evaluateJavascript(
                                        "(function(){var penanda=" +
                                            "'[Grup Kotak Segitiga]';" +
                                            "function saring(){document" +
                                            ".querySelectorAll('a,li,[role=" +
                                            "\'listitem\'],[role=\'button\']')" +
                                            ".forEach(function(el){if(el" +
                                            ".textContent&&el.textContent" +
                                            ".indexOf(penanda)>=0){el.style" +
                                            ".display='none';}});}" +
                                            "saring();new MutationObserver" +
                                            "(saring).observe(document.body," +
                                            "{childList:true,subtree:true});" +
                                            "})()",
                                        null
                                    )
                                    view.postDelayed({
                                        view.evaluateJavascript(
                                            "(function(){var t=document.body?" +
                                                "document.body.innerText:'';" +
                                                "return (t||'').trim().length;})()"
                                        ) { hasil ->
                                            val panjang = hasil?.toIntOrNull() ?: -1
                                            if (panjang in 0..80) {
                                                if (!sudahMuatBersih) {
                                                    sudahMuatBersih = true
                                                    view.clearCache(true)
                                                    alamat = "https://muse.ai/"
                                                    view.loadUrl("https://muse.ai/")
                                                } else {
                                                    galat = "Halaman Muse tampil " +
                                                        "kosong/hitam. Ketuk Muse " +
                                                        "bersih, dan bila WARP " +
                                                        "aktif matikan dulu WARP " +
                                                        "di Pengaturan."
                                                }
                                            }
                                        }
                                    }, 1500)
                                }
                            }

                            override fun onRenderProcessGone(
                                view: WebView?, detail: RenderProcessGoneDetail?
                            ): Boolean {
                                // Proses render mati = halaman hitam kosong.
                                // Buang WebView rusak, tampilkan galat + Coba lagi
                                // yang membuat WebView baru.
                                memuat = false
                                webView = null
                                galat = "Halaman berhenti ditampilkan (proses " +
                                    "render WebView mati). Ketuk Coba lagi untuk " +
                                    "memuat ulang."
                                return true
                            }

                            override fun shouldOverrideUrlLoading(
                                view: WebView?, request: WebResourceRequest?
                            ): Boolean {
                                val url = request?.url?.toString() ?: return false
                                if (url.startsWith("http://") ||
                                    url.startsWith("https://") ||
                                    url.startsWith("about:") ||
                                    url.startsWith("data:") ||
                                    url.startsWith("blob:")
                                ) return false
                                // Skema luar (intent:, tel:, mailto:, market:)
                                // jangan membuat halaman kosong diam.
                                galat = "Tautan ini membuka aplikasi lain dan " +
                                    "tidak dimuat di browser akun: " +
                                    url.substringBefore(':') + ":…"
                                return true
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

                            override fun onReceivedHttpError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                errorResponse: WebResourceResponse?
                            ) {
                                if (request?.isForMainFrame == true &&
                                    (errorResponse?.statusCode ?: 0) >= 400
                                ) {
                                    memuat = false
                                    galat = "Situs menolak halaman ini " +
                                        "(HTTP ${errorResponse?.statusCode}) di " +
                                        "${request.url?.host ?: ""}. Ketuk Coba lagi; " +
                                        "bila tetap, kirim screenshot ini."
                                }
                            }

                            override fun onReceivedSslError(
                                view: WebView?,
                                handler: SslErrorHandler?,
                                error: SslError?
                            ) {
                                handler?.cancel()
                                memuat = false
                                galat = "Sertifikat keamanan situs tidak valid, " +
                                    "pemuatan dibatalkan demi keamanan."
                            }

                            override fun onSafeBrowsingHit(
                                view: WebView?,
                                request: WebResourceRequest?,
                                threatType: Int,
                                callback: SafeBrowsingResponse?
                            ) {
                                callback?.backToSafety(true)
                                galat = "Halaman ditandai berbahaya oleh Safe " +
                                    "Browsing dan tidak dimuat."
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
                        onResume()
                        resumeTimers()
                        loadUrl(alamat)
                    }
                }
            ) }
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
