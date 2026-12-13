package id.bagus.kotaksegitiga.sesi

import android.webkit.WebView
import androidx.webkit.ProfileStore
import androidx.webkit.ProxyConfig
import androidx.webkit.ProxyController
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import id.bagus.kotaksegitiga.data.Akun
import java.util.concurrent.Executors

// Profil browser terisolasi per akun + proxy per akun.
//
// Batas jujur Android:
// - Multi-profile WebView hanya ada bila WebView perangkat mendukung
//   (WebViewFeature.MULTI_PROFILE). Bila tidak, semua akun berbagi satu
//   profil bawaan — aplikasi menampilkannya terang-terangan di layar browser,
//   tidak berpura-pura terisolasi.
// - ProxyController berlaku untuk SELURUH proses aplikasi, bukan per profil.
//   Karena hanya satu layar browser terbuka pada satu waktu, proxy akun yang
//   sedang dibuka diterapkan saat masuk dan dibersihkan saat keluar, sehingga
//   efektifnya per akun. Dua browser akun berbeda tidak dibuka bersamaan.

private val pelaksana = Executors.newSingleThreadExecutor()

fun namaProfil(akun: Akun): String =
    "akun_" + akun.id.replace(Regex("[^A-Za-z0-9_]"), "_")

fun multiProfilDidukung(): Boolean =
    WebViewFeature.isFeatureSupported(WebViewFeature.MULTI_PROFILE)

fun proxyDidukung(): Boolean =
    WebViewFeature.isFeatureSupported(WebViewFeature.PROXY_OVERRIDE)

/** Pasang profil akun ke WebView SEBELUM memuat halaman apa pun. */
fun pasangProfil(webView: WebView, akun: Akun): Boolean {
    if (!multiProfilDidukung()) return false
    return try {
        ProfileStore.getInstance().getOrCreateProfile(namaProfil(akun))
        WebViewCompat.setProfile(webView, namaProfil(akun))
        true
    } catch (e: Exception) {
        false
    }
}

/**
 * Terapkan proxy akun. Mengembalikan false bila proxy aktif tetapi perangkat
 * tidak mendukung — pemanggil WAJIB memblokir pemuatan (tidak boleh jatuh
 * diam-diam ke koneksi langsung).
 */
fun terapkanProxy(akun: Akun, selesai: (Boolean) -> Unit) {
    if (!akun.proxyAktif || akun.proxyHost.isNullOrBlank() || akun.proxyPort == null) {
        bersihkanProxy { selesai(true) }
        return
    }
    if (!proxyDidukung()) {
        selesai(false)
        return
    }
    try {
        val config = ProxyConfig.Builder()
            .addProxyRule("${akun.proxyHost}:${akun.proxyPort}")
            .build()
        ProxyController.getInstance().setProxyOverride(config, pelaksana) {
            selesai(true)
        }
    } catch (e: Exception) {
        selesai(false)
    }
}

fun bersihkanProxy(selesai: () -> Unit = {}) {
    if (!proxyDidukung()) {
        selesai(); return
    }
    try {
        ProxyController.getInstance().clearProxyOverride(pelaksana) { selesai() }
    } catch (e: Exception) {
        selesai()
    }
}

/**
 * Cookie pihak ketiga HARUS dipasang pada CookieManager profil akun, bukan
 * CookieManager.getInstance() (profil bawaan). Auth Muse/Google memakai
 * cookie lintas domain; memasangnya ke profil bawaan membuat login di
 * profil akun gagal diam-diam sementara situs biasa (Google) tetap jalan.
 */
fun terimaCookieAkun(webView: WebView, akun: Akun) {
    try {
        if (multiProfilDidukung()) {
            val cm = ProfileStore.getInstance()
                .getOrCreateProfile(namaProfil(akun)).cookieManager
            cm.setAcceptCookie(true)
            cm.setAcceptThirdPartyCookies(webView, true)
        } else {
            val cm = android.webkit.CookieManager.getInstance()
            cm.setAcceptCookie(true)
            cm.setAcceptThirdPartyCookies(webView, true)
        }
    } catch (e: Exception) {
        runCatching {
            val cm = android.webkit.CookieManager.getInstance()
            cm.setAcceptCookie(true)
            cm.setAcceptThirdPartyCookies(webView, true)
        }
    }
}

fun flushCookieAkun(akun: Akun) {
    try {
        if (multiProfilDidukung()) {
            ProfileStore.getInstance().getProfile(namaProfil(akun))
                ?.cookieManager?.flush()
        } else {
            android.webkit.CookieManager.getInstance().flush()
        }
    } catch (e: Exception) { /* abaikan */ }
}

/** Reset sesi satu akun: cookie + penyimpanan web profil itu saja. */
fun resetSesiAkun(akun: Akun): Boolean {
    if (!multiProfilDidukung()) return false
    return try {
        val profil = ProfileStore.getInstance().getProfile(namaProfil(akun))
            ?: return true
        profil.cookieManager.removeAllCookies(null)
        profil.cookieManager.flush()
        profil.webStorage.deleteAllData()
        true
    } catch (e: Exception) {
        false
    }
}

/** Hapus profil browser akun seluruhnya (saat akun dihapus). */
fun hapusProfilAkun(akun: Akun) {
    if (!multiProfilDidukung()) return
    runCatching { ProfileStore.getInstance().deleteProfile(namaProfil(akun)) }
}

/** Cookie akun untuk unduhan berkas (DownloadManager meneruskan cookie ini). */
fun cookieAkun(akun: Akun, url: String): String? {
    return try {
        if (multiProfilDidukung()) {
            ProfileStore.getInstance().getProfile(namaProfil(akun))
                ?.cookieManager?.getCookie(url)
                ?: android.webkit.CookieManager.getInstance().getCookie(url)
        } else {
            android.webkit.CookieManager.getInstance().getCookie(url)
        }
    } catch (e: Exception) {
        runCatching { android.webkit.CookieManager.getInstance().getCookie(url) }
            .getOrNull()
    }
}
