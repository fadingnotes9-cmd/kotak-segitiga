package id.bagus.kotaksegitiga.ui.komponen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.bagus.kotaksegitiga.data.Akun
import id.bagus.kotaksegitiga.data.PilihanAksen
import id.bagus.kotaksegitiga.data.PilihanIkonPreset
import id.bagus.kotaksegitiga.ui.tema.Spasi

fun ikonPreset(id: String?): ImageVector? = when (id) {
    "orang" -> Icons.Filled.Person
    "wajah" -> Icons.Filled.Face
    "petir" -> Icons.Filled.Bolt
    "kode" -> Icons.Filled.Code
    "kerja" -> Icons.Filled.Work
    "headphone" -> Icons.Filled.Headphones
    else -> null
}

// Avatar tiga lapis pola referensi: foto galeri -> ikon preset -> inisial,
// selalu di atas aksen warna akun. Foto nyata masuk tahap 2.
@Composable
fun AvatarAkun(
    akun: Akun,
    ukuran: Int = 48,
    diAtasAksen: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val latar = if (diAtasAksen) Color.White.copy(alpha = 0.22f)
        else akun.aksen.copy(alpha = 0.16f)
    val isi = if (diAtasAksen) Color.White else akun.aksen
    Box(
        modifier = Modifier
            .size(ukuran.dp)
            .clip(CircleShape)
            .background(latar)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        contentAlignment = Alignment.Center
    ) {
        val ikon = ikonPreset(akun.ikonPreset)
        if (ikon != null) {
            Icon(ikon, contentDescription = akun.nama, tint = isi,
                modifier = Modifier.size((ukuran * 0.52f).dp))
        } else {
            Text(
                text = akun.inisial, color = isi,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// Kepala layar editorial ala referensi: judul besar + keterangan kecil.
@Composable
fun KepalaLayar(judul: String, keterangan: String) {
    Column {
        Text(judul, style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(2.dp))
        Text(
            keterangan,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// Kartu dompet besar bergradasi aksen (deck geser di layar Akun).
@Composable
fun KartuDompetAkun(akun: Akun, onKetuk: () -> Unit, onKetukAvatar: () -> Unit) {
    val gradasi = Brush.linearGradient(
        listOf(akun.aksen, akun.aksen.copy(alpha = 0.72f))
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(188.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(gradasi)
            .clickable { onKetuk() }
            .padding(20.dp)
    ) {
        // Segitiga play samar, tanda Kotak Segitiga.
        Text(
            "▶", color = Color.White.copy(alpha = 0.16f),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.align(Alignment.BottomEnd)
        )
        Column(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AvatarAkun(akun, ukuran = 52, diAtasAksen = true, onClick = onKetukAvatar)
                Spacer(Modifier.width(Spasi.grup))
                Column(Modifier.weight(1f)) {
                    Text(
                        akun.nama, color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "${akun.jenis.label}  •  ${akun.paket}",
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                if (akun.belumDibaca > 0) {
                    Badge(containerColor = Color.White, contentColor = akun.aksen) {
                        Text("${akun.belumDibaca}", fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            akun.sisaMingguanPersen?.let { sisa ->
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        "$sisa%", color = Color.White,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(Modifier.width(Spasi.grupKecil))
                    Text(
                        "sisa kuota mingguan",
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }
                Spacer(Modifier.height(Spasi.grupKecil))
                LinearProgressIndicator(
                    progress = { sisa / 100f },
                    modifier = Modifier.fillMaxWidth().height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.30f)
                )
            } ?: Text(
                "Ketuk untuk detail sesi",
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(Spasi.grupKecil))
            Text(
                buildString {
                    append(akun.status.label)
                    append("  •  Terakhir dibuka ${akun.terakhirDibuka}")
                    akun.wilayahProxy?.let { append("  •  $it") }
                },
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

// Tile mini ringkas di bawah deck.
@Composable
fun TileAkun(akun: Akun, terpilih: Boolean, onKetuk: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable { onKetuk() },
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = if (terpilih)
            androidx.compose.foundation.BorderStroke(1.5.dp, akun.aksen)
        else
            androidx.compose.foundation.BorderStroke(
                1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
            )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Spasi.dalamKartu, vertical = 12.dp)
                .heightIn(min = Spasi.sentuhMin),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvatarAkun(akun, ukuran = 44)
            Spacer(Modifier.width(Spasi.grup))
            Column(Modifier.weight(1f)) {
                Text(akun.nama, style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold)
                Text(
                    "${akun.jenis.label}  •  ${akun.terakhirDibuka}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (akun.belumDibaca > 0) {
                Badge { Text("${akun.belumDibaca}") }
                Spacer(Modifier.width(Spasi.grupKecil))
            }
            akun.sisaMingguanPersen?.let { sisa ->
                Text(
                    "$sisa%",
                    style = MaterialTheme.typography.titleMedium,
                    color = when {
                        sisa <= 10 -> Color(0xFFDC2626)
                        sisa <= 30 -> Color(0xFFD97706)
                        else -> Color(0xFF059669)
                    }
                )
            }
        }
    }
}

// Popup detail kuota ketuk-kartu: mingguan + tambahan, pola referensi.
@Composable
fun DialogKuota(akun: Akun, onTutup: () -> Unit) {
    AlertDialog(
        onDismissRequest = onTutup,
        confirmButton = { TextButton(onClick = onTutup) { Text("Tutup") } },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AvatarAkun(akun, ukuran = 44)
                Spacer(Modifier.width(Spasi.grup))
                Column {
                    Text(akun.nama, style = MaterialTheme.typography.titleMedium)
                    Text(
                        akun.paket,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column {
                akun.mingguanTerpakaiPersen?.let { terpakai ->
                    BarisKuota("Mingguan", terpakai, akun.aksen)
                    akun.mingguanReset?.let {
                        Text(it, style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(Spasi.grup))
                }
                akun.tambahanTerpakaiPersen?.let { terpakai ->
                    BarisKuota("Tambahan", terpakai, akun.aksen)
                }
                akun.tambahanSisa?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium)
                }
                if (akun.mingguanTerpakaiPersen == null &&
                    akun.tambahanTerpakaiPersen == null
                ) {
                    Text(
                        "Akun situs web, tidak ada kuota token.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Spacer(Modifier.height(Spasi.grup))
                akun.wilayahProxy?.let { wilayah ->
                    Text(
                        buildString {
                            append("Proxy: $wilayah")
                            akun.ipTerlihat?.let { append("  •  IP $it") }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                akun.terakhirSinkron?.let {
                    Text(it, style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    )
}

@Composable
private fun BarisKuota(label: String, terpakaiPersen: Int, aksen: Color) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold)
        Text("$terpakaiPersen% terpakai", style = MaterialTheme.typography.bodyMedium)
    }
    Spacer(Modifier.height(4.dp))
    LinearProgressIndicator(
        progress = { terpakaiPersen / 100f },
        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
        color = aksen,
        trackColor = MaterialTheme.colorScheme.surfaceVariant
    )
}

// Lembar ganti avatar & warna kartu, satu tempat seperti referensi.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LembarAvatarWarna(
    akun: Akun,
    onPilihIkon: (String) -> Unit,
    onPilihAksen: (Color) -> Unit,
    onTutup: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onTutup) {
        Column(
            Modifier.fillMaxWidth()
                .padding(horizontal = Spasi.tepiLayar)
                .padding(bottom = Spasi.bagian)
        ) {
            Text("Ganti Avatar & Warna Kartu",
                style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                "Foto dari galeri menyusul tahap 2. Sekarang ikon preset dan aksen warna.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(Spasi.grup))
            Row(horizontalArrangement = Arrangement.spacedBy(Spasi.grupKecil)) {
                PilihanIkonPreset.forEach { id ->
                    val contoh = akun.copy(ikonPreset = if (id == "inisial") null else id)
                    Box(
                        Modifier.size(48.dp).clip(CircleShape)
                            .border(
                                width = if ((akun.ikonPreset ?: "inisial") == id) 2.dp else 0.dp,
                                color = akun.aksen, shape = CircleShape
                            )
                            .clickable { onPilihIkon(id) },
                        contentAlignment = Alignment.Center
                    ) { AvatarAkun(contoh, ukuran = 44) }
                }
            }
            Spacer(Modifier.height(Spasi.grup))
            Row(horizontalArrangement = Arrangement.spacedBy(Spasi.grupKecil)) {
                PilihanAksen.forEach { warna ->
                    Box(
                        Modifier.size(44.dp).clip(CircleShape).background(warna)
                            .border(
                                width = if (akun.aksen == warna) 3.dp else 0.dp,
                                color = MaterialTheme.colorScheme.onSurface,
                                shape = CircleShape
                            )
                            .clickable { onPilihAksen(warna) }
                    )
                }
            }
        }
    }
}

@Composable
fun CatatanContoh() {
    Text(
        text = "Data contoh — data asli masuk per tahap.",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = Spasi.grup)
    )
}
