package id.bagus.kotaksegitiga

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Workspaces
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import id.bagus.kotaksegitiga.ui.layar.LayarAkun
import id.bagus.kotaksegitiga.ui.layar.LayarGrup
import id.bagus.kotaksegitiga.ui.layar.LayarProyek
import id.bagus.kotaksegitiga.ui.layar.LayarVonis
import id.bagus.kotaksegitiga.ui.tema.TemaKotakSegitiga

private data class Tab(val label: String, val ikon: ImageVector)

private val daftarTab = listOf(
    Tab("Akun", Icons.Filled.AccountCircle),
    Tab("Grup", Icons.Filled.Forum),
    Tab("Proyek", Icons.Filled.Workspaces),
    Tab("Vonis", Icons.Filled.CheckCircle)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TemaKotakSegitiga {
                AplikasiKotakSegitiga()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AplikasiKotakSegitiga() {
    var tabTerpilih by remember { mutableIntStateOf(0) }
    Scaffold(
        topBar = { TopAppBar(title = { Text("Kotak Segitiga") }) },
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
        androidx.compose.foundation.layout.Box(Modifier.padding(bantalan)) {
            when (tabTerpilih) {
                0 -> LayarAkun()
                1 -> LayarGrup()
                2 -> LayarProyek()
                else -> LayarVonis()
            }
        }
    }
}
