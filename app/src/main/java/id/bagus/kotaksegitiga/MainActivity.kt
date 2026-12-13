package id.bagus.kotaksegitiga

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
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
import androidx.compose.ui.graphics.vector.ImageVector
import id.bagus.kotaksegitiga.data.DataContoh
import id.bagus.kotaksegitiga.ui.layar.LayarAkun
import id.bagus.kotaksegitiga.ui.layar.LayarMonitor
import id.bagus.kotaksegitiga.ui.layar.LayarPengaturan
import id.bagus.kotaksegitiga.ui.layar.LayarSesi
import id.bagus.kotaksegitiga.ui.tema.ModeTema
import id.bagus.kotaksegitiga.ui.tema.TemaKotakSegitiga

// Empat tab pola referensi Muse Multi: Akun, Monitor, Sesi, Pengaturan.
// Fitur kantor kita (Grup, Proyek, Vonis) hidup di dalam tab Sesi.
private data class Tab(val label: String, val ikon: ImageVector)

private val daftarTab = listOf(
    Tab("Akun", Icons.Filled.AccountCircle),
    Tab("Monitor", Icons.Filled.MonitorHeart),
    Tab("Sesi", Icons.Filled.Devices),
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
    var tabTerpilih by remember { mutableIntStateOf(0) }
    val daftarAkun = remember { mutableStateListOf(*DataContoh.akun.toTypedArray()) }
    Scaffold(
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
                    },
                    onTambahAkun = { daftarAkun.add(it) }
                )
                1 -> LayarMonitor(daftarAkun)
                2 -> LayarSesi(daftarAkun)
                else -> LayarPengaturan(modeTema, onModeTema)
            }
        }
    }
}
