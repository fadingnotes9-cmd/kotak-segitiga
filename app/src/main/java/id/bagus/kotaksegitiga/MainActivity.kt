package id.bagus.kotaksegitiga

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.Surface
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import id.bagus.kotaksegitiga.data.Akun
import id.bagus.kotaksegitiga.data.StatusAkun
import id.bagus.kotaksegitiga.data.catatAktivitasHariIni
import id.bagus.kotaksegitiga.data.PilihanAksen
import id.bagus.kotaksegitiga.data.PilihanLatarPreset
import id.bagus.kotaksegitiga.data.hapusSandiProxy
import id.bagus.kotaksegitiga.data.muatAkun
import id.bagus.kotaksegitiga.data.muatLatarAplikasi
import id.bagus.kotaksegitiga.data.simpanAkun
import id.bagus.kotaksegitiga.data.simpanLatarAplikasi
import id.bagus.kotaksegitiga.data.JenisApproval
import id.bagus.kotaksegitiga.data.simpanSaklar
import id.bagus.kotaksegitiga.sesi.hapusProfilAkun
import id.bagus.kotaksegitiga.sesi.resetSesiAkun
import id.bagus.kotaksegitiga.ui.browser.LayarBrowserAkun
import id.bagus.kotaksegitiga.ui.komponen.bitmapDariPath
import id.bagus.kotaksegitiga.ui.komponen.gradasiLatarPreset
import id.bagus.kotaksegitiga.ui.layar.LayarAkun
import id.bagus.kotaksegitiga.ui.layar.LayarMonitor
import id.bagus.kotaksegitiga.ui.layar.LayarPengaturan
import id.bagus.kotaksegitiga.ui.layar.LayarGrup
import id.bagus.kotaksegitiga.ui.tema.ModeTema
import id.bagus.kotaksegitiga.ui.tema.TemaKotakSegitiga
import java.io.File

// Empat tab sederhana pola referensi Muse Multi, pembeda kita di Grup:
// Akun, Monitor, Grup, Pengaturan. Tidak ada halaman Proyek/Vonis/Sesi.
private data class Tab(val label: String, val ikon: ImageVector)

private val daftarTab = listOf(
    Tab("Akun", Icons.Filled.AccountCircle),
    Tab("Monitor", Icons.Filled.MonitorHeart),
    Tab("Grup", Icons.Filled.Groups),
    Tab("Pengaturan", Icons.Filled.Settings)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var modeTema by remember { mutableStateOf(ModeTema.SISTEM) }
            TemaKotakSegitiga(mode = modeTema) {
                AplikasiKotakSegitiga(
                    modeTema = modeTema,
                    onModeTema = { modeTema = it }
                )
            }
        }
    }
}

@Composable
private fun AplikasiKotakSegitiga(modeTema: ModeTema, onModeTema: (ModeTema) -> Unit) {
    val context = LocalContext.current
    var tabTerpilih by remember { mutableIntStateOf(0) }
    val daftarAkun = remember { mutableStateListOf<Akun>().apply { addAll(muatAkun(context)) } }
    var akunBrowser by remember { mutableStateOf<Akun?>(null) }
    var latarAplikasi by remember { mutableStateOf(muatLatarAplikasi(context)) }

    fun simpan() = simpanAkun(context, daftarAkun)

    // Latar aplikasi global: preset gradasi atau foto custom + overlay redup
    // otomatis supaya teks tetap terbaca.
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
    Box(Modifier.fillMaxSize()) {
        val latar = latarAplikasi
        if (latar != null && latar in PilihanLatarPreset) {
            Box(
                Modifier.fillMaxSize()
                    .background(gradasiLatarPreset(latar, PilihanAksen[0]))
            )
            Box(
                Modifier.fillMaxSize()
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.72f))
            )
        } else if (latar != null) {
            val foto = bitmapDariPath(latar)
            if (foto != null) {
                Image(
                    bitmap = foto, contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    Modifier.fillMaxSize()
                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.78f))
                )
            }
        }

        val browser = akunBrowser
        if (browser != null) {
            LayarBrowserAkun(akun = browser, onTutup = { akunBrowser = null })
            return@Box
        }

        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                NavigationBar {
                    daftarTab.forEachIndexed { indeks, tab ->
                        NavigationBarItem(
                            selected = tabTerpilih == indeks,
                            onClick = { tabTerpilih = indeks },
                            icon = { Icon(tab.ikon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        ) { bantalan ->
            Box(Modifier.padding(bantalan)) {
                when (tabTerpilih) {
                    0 -> LayarAkun(
                        daftarAkun = daftarAkun,
                        onUbahAkun = { baru ->
                            val i = daftarAkun.indexOfFirst { it.id == baru.id }
                            if (i >= 0) daftarAkun[i] = baru
                            simpan()
                        },
                        onTambahAkun = { daftarAkun.add(it); simpan() },
                        onHapusAkun = { akun ->
                            daftarAkun.removeAll { it.id == akun.id }
                            hapusSandiProxy(context, akun.id)
                            akun.fotoPath?.let { runCatching { File(it).delete() } }
                            akun.latarKartu?.takeIf { it !in PilihanLatarPreset }
                                ?.let { runCatching { File(it).delete() } }
                            simpan()
                        },
                        onBukaBrowser = { akun ->
                            val baru = akun.copy(
                                status = StatusAkun.AKTIF,
                                terakhirDibuka = "Baru saja"
                            )
                            val i = daftarAkun.indexOfFirst { it.id == baru.id }
                            if (i >= 0) daftarAkun[i] = baru
                            simpan()
                            catatAktivitasHariIni(context)
                            akunBrowser = baru
                        }
                    )
                    1 -> LayarMonitor(
                        daftarAkun = daftarAkun,
                        onEksekusiApproval = { approval ->
                            when (approval.jenis) {
                                JenisApproval.HAPUS_AKUN -> {
                                    val akun = daftarAkun.firstOrNull {
                                        it.id == approval.akunId
                                    }
                                    if (akun == null) {
                                        "Akun sudah tidak ada, tidak ada yang dihapus."
                                    } else {
                                        hapusProfilAkun(akun)
                                        daftarAkun.removeAll { it.id == akun.id }
                                        hapusSandiProxy(context, akun.id)
                                        akun.fotoPath?.let {
                                            runCatching { File(it).delete() }
                                        }
                                        simpan()
                                        "Akun ${akun.nama} dihapus sesuai approval."
                                    }
                                }
                                JenisApproval.RESET_SESI -> {
                                    val akun = daftarAkun.firstOrNull {
                                        it.id == approval.akunId
                                    }
                                    when {
                                        akun == null ->
                                            "Akun sudah tidak ada."
                                        resetSesiAkun(akun) ->
                                            "Sesi ${akun.nama} direset sesuai approval; " +
                                                "akun lain tidak terganggu."
                                        else ->
                                            "Reset tidak tersedia: WebView perangkat " +
                                                "ini tidak mendukung multi-profile."
                                    }
                                }
                                JenisApproval.NYALAKAN_VPN -> {
                                    simpanSaklar(context, "vpn_disetujui", true)
                                    "VPN disetujui. Buka Pengaturan, tekan " +
                                        "Nyalakan Uji VPN untuk menjalankannya."
                                }
                            }
                        }
                    )
                    2 -> LayarGrup(
                        daftarAkun = daftarAkun,
                        onUbahAkun = { baru ->
                            val i = daftarAkun.indexOfFirst { it.id == baru.id }
                            if (i >= 0) daftarAkun[i] = baru
                            simpan()
                        }
                    )
                    else -> LayarPengaturan(
                        modeTema = modeTema,
                        onModeTema = onModeTema,
                        latarAplikasi = latarAplikasi,
                        onLatarAplikasi = {
                            latarAplikasi = it
                            simpanLatarAplikasi(context, it)
                        }
                    )
                }
            }
        }
    }
}
}
