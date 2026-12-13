package id.bagus.kotaksegitiga.ui.komponen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.bagus.kotaksegitiga.data.Akun
import id.bagus.kotaksegitiga.ui.tema.Spasi

// Avatar tiga lapis: foto galeri -> ikon preset -> inisial.
// Tahap 1 menampilkan inisial beraksen; foto nyata masuk tahap 2.
@Composable
fun AvatarAkun(akun: Akun, ukuran: Int = 48) {
    Box(
        modifier = Modifier
            .size(ukuran.dp)
            .clip(CircleShape)
            .background(akun.aksen.copy(alpha = 0.22f)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = akun.inisial,
            color = akun.aksen,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun KartuAkun(akun: Akun) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(Spasi.dalamKartu)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AvatarAkun(akun)
                Spacer(Modifier.width(Spasi.grup))
                Column(modifier = Modifier.weight(1f)) {
                    Text(akun.nama, style = MaterialTheme.typography.titleMedium)
                    Text(
                        akun.jenis.label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                akun.sisaKuotaPersen?.let { sisa ->
                    Text(
                        "$sisa%",
                        style = MaterialTheme.typography.titleMedium,
                        color = when {
                            sisa <= 10 -> Color(0xFFF87171)
                            sisa <= 30 -> Color(0xFFFBBF24)
                            else -> Color(0xFF34D399)
                        }
                    )
                }
            }
            akun.sisaKuotaPersen?.let { sisa ->
                Spacer(Modifier.height(Spasi.grupKecil))
                LinearProgressIndicator(
                    progress = { sisa / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = akun.aksen,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
            akun.wilayahProxy?.let { wilayah ->
                Spacer(Modifier.height(Spasi.grupKecil))
                Text(
                    text = buildString {
                        append("Proxy: $wilayah")
                        akun.ipTerlihat?.let { append("  •  IP $it") }
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun JudulBagian(teks: String) {
    Text(
        text = teks,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(bottom = Spasi.grupKecil)
    )
}

@Composable
fun CatatanContoh() {
    Text(
        text = "Data contoh tahap kerangka — data asli masuk per tahap.",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = Spasi.grup)
    )
}
