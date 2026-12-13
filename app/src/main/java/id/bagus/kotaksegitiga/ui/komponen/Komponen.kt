package id.bagus.kotaksegitiga.ui.komponen

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.bagus.kotaksegitiga.data.Akun
import id.bagus.kotaksegitiga.data.PilihanAksen
import id.bagus.kotaksegitiga.data.PilihanIkonPreset
import id.bagus.kotaksegitiga.data.PilihanLatarPreset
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

// Muat bitmap foto internal (avatar/latar custom), diingat per path.
@Composable
fun bitmapDariPath(path: String?): androidx.compose.ui.graphics.ImageBitmap? =
    remember(path) {
        path?.let {
            runCatching { BitmapFactory.decodeFile(it)?.asImageBitmap() }.getOrNull()
        }
    }

// Gradasi preset latar kartu/aplikasi. "latar-aksen" mengikuti aksen akun.
fun gradasiLatarPreset(id: String?, aksen: Color): Brush = when (id) {
    "latar-samudra" -> Brush.linearGradient(listOf(Color(0xFF0B3B5B), Color(0xFF0891B2)))
    "latar-senja" -> Brush.linearGradient(listOf(Color(0xFF7C2D12), Color(0xFFDB5FA8)))
    "latar-hutan" -> Brush.linearGradient(listOf(Color(0xFF14532D), Color(0xFF3E9B4F)))
    "latar-ungu" -> Brush.linearGradient(listOf(Color(0xFF3B2A6B), Color(0xFF7C6BD9)))
    "latar-emas" -> Brush.linearGradient(listOf(Color(0xFF713F12), Color(0xFFD9A514)))
    "latar-gelap" -> Brush.linearGradient(listOf(Color(0xFF111827), Color(0xFF374151)))
    "latar-terang" -> Brush.linearGradient(listOf(Color(0xFFF5EFE4), Color(0xFFE8DCC8)))
    else -> Brush.linearGradient(listOf(aksen, aksen.copy(alpha = 0.72f)))
}

fun labelLatarPreset(id: String): String = when (id) {
    "latar-aksen" -> "Aksen"
    "latar-samudra" -> "Samudra"
    "latar-senja" -> "Senja"
    "latar-hutan" -> "Hutan"
    "latar-ungu" -> "Ungu"
    "latar-emas" -> "Emas"
    "latar-gelap" -> "Gelap"
    "latar-terang" -> "Terang"
    else -> id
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
        val foto = bitmapDariPath(akun.fotoPath)
        val ikon = ikonPreset(akun.ikonPreset)
        if (foto != null) {
            Image(
                bitmap = foto, contentDescription = akun.nama,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(ukuran.dp)
            )
        } else if (ikon != null) {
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
        Text(judul, style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground)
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
    val latarFoto = if (akun.latarKartu != null &&
        akun.latarKartu !in PilihanLatarPreset
    ) bitmapDariPath(akun.latarKartu) else null
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(188.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(gradasiLatarPreset(akun.latarKartu, akun.aksen))
            .clickable { onKetuk() }
    ) {
        if (akun.latarKartu == "latar-terang") {
            // Preset terang: redupkan supaya teks putih kartu tetap terbaca.
            Box(
                Modifier.fillMaxWidth().height(188.dp)
                    .background(Color.Black.copy(alpha = 0.38f))
            )
        }
        if (latarFoto != null) {
            Image(
                bitmap = latarFoto, contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(188.dp)
            )
            // Overlay redup otomatis: teks putih tetap terbaca di foto apa pun.
            Box(
                Modifier.fillMaxWidth().height(188.dp)
                    .background(Color.Black.copy(alpha = 0.42f))
            )
        }
        Box(Modifier.fillMaxWidth().height(188.dp).padding(20.dp)) {
        // Segitiga play samar, tanda Kotak Segitiga.
        Text(
            "▶", color = Color.White.copy(alpha = 0.16f),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.align(Alignment.BottomEnd)
        )
        Column(Modifier.fillMaxSize()) {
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
                        "Muse  •  ${akun.paket}",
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
                "Kuota belum sinkron — ketuk untuk detail",
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(Spasi.grupKecil))
            Text(
                buildString {
                    append(akun.status.label)
                    append(
                        if (akun.terakhirDibuka == "Belum dibuka")
                            "  •  Belum dibuka"
                        else "  •  Terakhir dibuka ${akun.terakhirDibuka}"
                    )
                    append("  •  ${akun.labelProxy}")
                },
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.labelSmall
            )
        }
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
                    "Muse  •  " + if (akun.terakhirDibuka == "Belum dibuka") "Belum dibuka" else "Terakhir dibuka ${akun.terakhirDibuka}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (akun.belumDibaca > 0) {
                Badge { Text("${akun.belumDibaca}") }
                Spacer(Modifier.width(Spasi.grupKecil))
            }
            val sisa = akun.sisaMingguanPersen
            if (sisa != null) {
                Text(
                    "$sisa%",
                    style = MaterialTheme.typography.titleMedium,
                    color = when {
                        sisa <= 10 -> Color(0xFFDC2626)
                        sisa <= 30 -> Color(0xFFD97706)
                        else -> Color(0xFF059669)
                    }
                )
            } else {
                Text(
                    "Belum sinkron",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// Popup detail kuota ketuk-kartu: mingguan + tambahan, pola referensi.
@Composable
fun DialogKuota(
    akun: Akun,
    onTutup: () -> Unit,
    onBukaBrowser: (() -> Unit)? = null,
    onAturProxy: (() -> Unit)? = null,
    onCekIp: (() -> Unit)? = null,
    onUjiVpn: (() -> Unit)? = null,
    onResetSesi: (() -> Unit)? = null,
    onHapus: (() -> Unit)? = null
) {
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
                    BarisKuota("Weekly (mingguan)", terpakai, akun.aksen)
                    akun.mingguanReset?.let {
                        Text(it, style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(Spasi.grup))
                }
                akun.tambahanTerpakaiPersen?.let { terpakai ->
                    BarisKuota("Additional (tambahan)", terpakai, akun.aksen)
                }
                akun.tambahanSisa?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium)
                }
                if (akun.mingguanTerpakaiPersen == null &&
                    akun.tambahanTerpakaiPersen == null
                ) {
                    Text(
                        "Belum sinkron — buka Muse untuk menyinkronkan kuota akun ini.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Spacer(Modifier.height(Spasi.grup))
                run {
                    Text(
                        buildString {
                            append(akun.labelProxy)
                            akun.ipNyata?.let { append("  •  IP $it") }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                akun.terakhirSinkron?.let {
                    Text(it, style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(Spasi.grupKecil))
                Text(
                    "VPN/Proxy akun ini: " + akun.labelProxy +
                        ". VPN per akun di aplikasi ini berjalan sebagai proxy " +
                        "per akun; VPN Android sistem hanya bisa satu untuk " +
                        "seluruh HP, tidak bisa beda per akun.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(Spasi.grup))
                if (onBukaBrowser != null) {
                    androidx.compose.material3.Button(
                        onClick = onBukaBrowser,
                        modifier = Modifier.fillMaxWidth().heightIn(min = Spasi.sentuhMin)
                    ) { Text("Buka Muse") }
                    Spacer(Modifier.height(Spasi.grupKecil))
                }
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spasi.grupKecil),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onAturProxy != null) {
                        androidx.compose.material3.OutlinedButton(
                            onClick = onAturProxy,
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp),
                            modifier = Modifier.weight(1f).heightIn(min = Spasi.sentuhMin)
                        ) { Text("Atur VPN/Proxy", maxLines = 1, softWrap = false) }
                    }
                    if (onCekIp != null) {
                        androidx.compose.material3.OutlinedButton(
                            onClick = onCekIp,
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp),
                            modifier = Modifier.weight(1f).heightIn(min = Spasi.sentuhMin)
                        ) { Text("Cek IP", maxLines = 1, softWrap = false) }
                    }
                }
                if (onUjiVpn != null) {
                    Spacer(Modifier.height(Spasi.grupKecil))
                    androidx.compose.material3.OutlinedButton(
                        onClick = onUjiVpn,
                        modifier = Modifier.fillMaxWidth().heightIn(min = Spasi.sentuhMin)
                    ) { Text("Uji VPN akun ini", maxLines = 1, softWrap = false) }
                }
                Spacer(Modifier.height(Spasi.grupKecil))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spasi.grupKecil),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onResetSesi != null) {
                        androidx.compose.material3.OutlinedButton(
                            onClick = onResetSesi,
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp),
                            modifier = Modifier.weight(1f).heightIn(min = Spasi.sentuhMin)
                        ) { Text("Reset sesi", maxLines = 1, softWrap = false) }
                    }
                    if (onHapus != null) {
                        TextButton(
                            onClick = onHapus,
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp),
                            modifier = Modifier.weight(1f).heightIn(min = Spasi.sentuhMin)
                        ) {
                            Text("Hapus akun", maxLines = 1, softWrap = false,
                                color = MaterialTheme.colorScheme.error)
                        }
                    }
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
    onTutup: () -> Unit,
    onPilihFoto: (() -> Unit)? = null,
    onHapusFoto: (() -> Unit)? = null,
    onPilihLatarPreset: ((String) -> Unit)? = null,
    onPilihLatarFoto: (() -> Unit)? = null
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
                "Avatar: foto galeri, ikon preset, atau inisial. " +
                    "Latar kartu: preset atau foto custom.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(Spasi.grup))
            Row(horizontalArrangement = Arrangement.spacedBy(Spasi.grupKecil)) {
                if (onPilihFoto != null) {
                    androidx.compose.material3.Button(
                        onClick = onPilihFoto,
                        modifier = Modifier.heightIn(min = Spasi.sentuhMin)
                    ) { Text("Foto avatar dari galeri") }
                }
                if (onHapusFoto != null && akun.fotoPath != null) {
                    androidx.compose.material3.OutlinedButton(
                        onClick = onHapusFoto,
                        modifier = Modifier.heightIn(min = Spasi.sentuhMin)
                    ) { Text("Hapus foto") }
                }
            }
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
            if (onPilihLatarPreset != null) {
                Spacer(Modifier.height(Spasi.grup))
                Text("Latar kartu akun", style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(Spasi.grupKecil))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Spasi.grupKecil),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    PilihanLatarPreset.take(4).forEach { id ->
                        Box(
                            Modifier.size(56.dp, 40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(gradasiLatarPreset(id, akun.aksen))
                                .border(
                                    width = if (akun.latarKartu == id) 3.dp else 0.dp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onPilihLatarPreset(id) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(labelLatarPreset(id), color = Color.White,
                                style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                Spacer(Modifier.height(Spasi.grupKecil))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Spasi.grupKecil),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    PilihanLatarPreset.drop(4).forEach { id ->
                        Box(
                            Modifier.size(56.dp, 40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(gradasiLatarPreset(id, akun.aksen))
                                .border(
                                    width = if (akun.latarKartu == id) 3.dp else 0.dp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onPilihLatarPreset(id) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(labelLatarPreset(id), color = Color.White,
                                style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
            if (onPilihLatarFoto != null) {
                Spacer(Modifier.height(Spasi.grup))
                androidx.compose.material3.OutlinedButton(
                    onClick = onPilihLatarFoto,
                    modifier = Modifier.fillMaxWidth().heightIn(min = Spasi.sentuhMin)
                ) { Text("Latar kartu dari foto galeri") }
            }
        }
    }
}

