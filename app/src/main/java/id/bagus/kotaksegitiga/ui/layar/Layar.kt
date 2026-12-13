package id.bagus.kotaksegitiga.ui.layar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.bagus.kotaksegitiga.data.Akun
import id.bagus.kotaksegitiga.data.DataContoh
import id.bagus.kotaksegitiga.data.JenisAkun
import id.bagus.kotaksegitiga.data.PilihanAksen
import id.bagus.kotaksegitiga.data.StatusAkun
import id.bagus.kotaksegitiga.ui.komponen.AvatarAkun
import id.bagus.kotaksegitiga.ui.komponen.CatatanContoh
import id.bagus.kotaksegitiga.ui.komponen.DialogKuota
import id.bagus.kotaksegitiga.ui.komponen.KartuDompetAkun
import id.bagus.kotaksegitiga.ui.komponen.KepalaLayar
import id.bagus.kotaksegitiga.ui.komponen.LembarAvatarWarna
import id.bagus.kotaksegitiga.ui.komponen.TileAkun
import id.bagus.kotaksegitiga.ui.tema.ModeTema
import id.bagus.kotaksegitiga.ui.tema.Spasi
import kotlinx.coroutines.launch

// ---------------- Tab Akun: deck dompet + tile, pola referensi ----------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayarAkun(
    daftarAkun: List<Akun>,
    onUbahAkun: (Akun) -> Unit,
    onTambahAkun: (Akun) -> Unit
) {
    var filter by remember { mutableStateOf("Semua") }
    var akunDetail by remember { mutableStateOf<Akun?>(null) }
    var akunAvatar by remember { mutableStateOf<Akun?>(null) }
    var tampilTambah by remember { mutableStateOf(false) }
    val tersaring = when (filter) {
        "Aktif" -> daftarAkun.filter { it.status == StatusAkun.AKTIF }
        "Baru" -> daftarAkun.filter { it.status == StatusAkun.BARU }
        else -> daftarAkun
    }
    val pagerState = rememberPagerState(pageCount = { tersaring.size.coerceAtLeast(1) })
    val scope = rememberCoroutineScope()

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = Spasi.tepiLayar),
            verticalArrangement = Arrangement.spacedBy(Spasi.grup)
        ) {
            item { Spacer(Modifier.height(Spasi.grupKecil)) }
            item {
                KepalaLayar(
                    "Akun",
                    "${daftarAkun.size} akun  •  geser kartu, ketuk untuk detail kuota"
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(Spasi.grupKecil)) {
                    listOf("Semua", "Aktif", "Baru").forEach { nama ->
                        FilterChip(
                            selected = filter == nama,
                            onClick = { filter = nama },
                            label = { Text(nama) },
                            modifier = Modifier.heightIn(min = Spasi.sentuhMin)
                        )
                    }
                }
            }
            if (tersaring.isEmpty()) {
                item {
                    Text(
                        "Tidak ada akun pada filter ini.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                item {
                    HorizontalPager(
                        state = pagerState,
                        contentPadding = PaddingValues(end = 28.dp),
                        pageSpacing = Spasi.grup
                    ) { halaman ->
                        val akun = tersaring[halaman]
                        KartuDompetAkun(
                            akun = akun,
                            onKetuk = { akunDetail = akun },
                            onKetukAvatar = { akunAvatar = akun }
                        )
                    }
                }
                item {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        tersaring.forEachIndexed { indeks, akun ->
                            Box(
                                Modifier.size(8.dp).clip(CircleShape)
                                    .background(
                                        if (pagerState.currentPage == indeks) akun.aksen
                                        else MaterialTheme.colorScheme.outline
                                    )
                            )
                            Spacer(Modifier.width(6.dp))
                        }
                    }
                }
                items(tersaring, key = { it.id }) { akun ->
                    TileAkun(
                        akun = akun,
                        terpilih = tersaring.getOrNull(pagerState.currentPage)?.id == akun.id,
                        onKetuk = {
                            scope.launch {
                                pagerState.animateScrollToPage(tersaring.indexOf(akun))
                            }
                            akunDetail = akun
                        }
                    )
                }
            }
            item { CatatanContoh() }
            item { Spacer(Modifier.height(88.dp)) }
        }
        FloatingActionButton(
            onClick = { tampilTambah = true },
            modifier = Modifier.align(Alignment.BottomEnd)
                .padding(end = Spasi.tepiLayar, bottom = Spasi.tepiLayar)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Tambah akun")
        }
    }

    akunDetail?.let { akun ->
        DialogKuota(akun = akun, onTutup = { akunDetail = null })
    }
    akunAvatar?.let { akun ->
        LembarAvatarWarna(
            akun = akun,
            onPilihIkon = { id ->
                val baru = akun.copy(ikonPreset = if (id == "inisial") null else id)
                onUbahAkun(baru); akunAvatar = baru
            },
            onPilihAksen = { warna ->
                val baru = akun.copy(aksen = warna)
                onUbahAkun(baru); akunAvatar = baru
            },
            onTutup = { akunAvatar = null }
        )
    }
    if (tampilTambah) {
        LembarTambahAkun(
            onSimpan = { nama, aksen ->
                onTambahAkun(
                    Akun(
                        id = "a${System.currentTimeMillis()}",
                        nama = nama, jenis = JenisAkun.CLAUDE, aksen = aksen,
                        status = StatusAkun.BARU, terakhirDibuka = "Belum dibuka"
                    )
                )
                tampilTambah = false
            },
            onTutup = { tampilTambah = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LembarTambahAkun(onSimpan: (String, Color) -> Unit, onTutup: () -> Unit) {
    var nama by remember { mutableStateOf("") }
    var aksen by remember { mutableStateOf(PilihanAksen[0]) }
    ModalBottomSheet(onDismissRequest = onTutup) {
        Column(
            Modifier.fillMaxWidth()
                .padding(horizontal = Spasi.tepiLayar)
                .padding(bottom = Spasi.bagian)
        ) {
            Text("Tambah Akun", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(Spasi.grup))
            OutlinedTextField(
                value = nama, onValueChange = { nama = it },
                label = { Text("Nama akun") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(Spasi.grup))
            Text("Aksen warna kartu", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(Spasi.grupKecil))
            Row(horizontalArrangement = Arrangement.spacedBy(Spasi.grupKecil)) {
                PilihanAksen.forEach { warna ->
                    Box(
                        Modifier.size(44.dp).clip(CircleShape).background(warna)
                            .clickable { aksen = warna },
                        contentAlignment = Alignment.Center
                    ) {
                        if (aksen == warna) Text("✓", color = Color.White,
                            fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(Spasi.grup))
            Button(
                onClick = { if (nama.isNotBlank()) onSimpan(nama.trim(), aksen) },
                enabled = nama.isNotBlank(),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) { Text("Simpan akun") }
            Text(
                "Login sesi nyata masuk tahap 2.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = Spasi.grupKecil)
            )
        }
    }
}

// ---------------- Tab Monitor: telemetri lokal, pola referensi ----------------

@Composable
fun LayarMonitor(daftarAkun: List<Akun>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = Spasi.tepiLayar),
        verticalArrangement = Arrangement.spacedBy(Spasi.grup)
    ) {
        item { Spacer(Modifier.height(Spasi.grupKecil)) }
        item { KepalaLayar("Monitor", "Kondisi aplikasi dan akun, dibaca lokal") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(Spasi.grup)) {
                KartuAngka("RAM aplikasi", "128 MB", Modifier.weight(1f))
                KartuAngka("Ruang bebas", "18,4 GB", Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(Spasi.grup)) {
                KartuAngka("Latensi muse.ai", "212 ms", Modifier.weight(1f))
                KartuAngka(
                    "Belum dibaca",
                    "${daftarAkun.sumOf { it.belumDibaca }} pesan",
                    Modifier.weight(1f)
                )
            }
        }
        item {
            KartuPanel("Aktivitas 7 hari") {
                val maks = DataContoh.aktivitas7Hari.max().toFloat()
                Row(
                    Modifier.fillMaxWidth().height(120.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    DataContoh.aktivitas7Hari.forEachIndexed { i, nilai ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                Modifier.width(22.dp)
                                    .height((28 + 72 * nilai / maks).dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(
                                        if (nilai == maks.toInt())
                                            MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                DataContoh.labelHari[i],
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        item {
            KartuPanel("Sisa kuota mingguan") {
                daftarAkun.filter { it.sisaMingguanPersen != null }.forEach { akun ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AvatarAkun(akun, ukuran = 36)
                        Spacer(Modifier.width(Spasi.grup))
                        Text(akun.nama, Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "${akun.sisaMingguanPersen}%",
                            style = MaterialTheme.typography.titleMedium,
                            color = akun.aksen
                        )
                    }
                }
            }
        }
        item { CatatanContoh() }
        item { Spacer(Modifier.height(Spasi.bagian)) }
    }
}

@Composable
private fun KartuAngka(label: String, nilai: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
        )
    ) {
        Column(Modifier.padding(Spasi.dalamKartu)) {
            Text(nilai, style = MaterialTheme.typography.headlineSmall)
            Text(label, style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun KartuPanel(judul: String, isi: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
        )
    ) {
        Column(Modifier.padding(Spasi.dalamKartu)) {
            Text(judul, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(Spasi.grup))
            isi()
        }
    }
}

// ---------------- Tab Sesi: Grup / Proyek / Vonis / Sesi akun ----------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayarSesi(daftarAkun: List<Akun>) {
    var bagian by remember { mutableIntStateOf(0) }
    val labelBagian = listOf("Grup", "Proyek", "Vonis", "Sesi")
    Column(Modifier.fillMaxSize().padding(horizontal = Spasi.tepiLayar)) {
        Spacer(Modifier.height(Spasi.grupKecil))
        KepalaLayar("Sesi", "Ruang kerja kantor dan sesi login per akun")
        Spacer(Modifier.height(Spasi.grup))
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            labelBagian.forEachIndexed { indeks, label ->
                SegmentedButton(
                    selected = bagian == indeks,
                    onClick = { bagian = indeks },
                    shape = SegmentedButtonDefaults.itemShape(indeks, labelBagian.size),
                    modifier = Modifier.heightIn(min = Spasi.sentuhMin)
                ) { Text(label) }
            }
        }
        Spacer(Modifier.height(Spasi.grup))
        when (bagian) {
            0 -> DaftarGrup()
            1 -> DaftarProyek()
            2 -> DaftarVonis()
            else -> DaftarSesiAkun(daftarAkun)
        }
    }
}

@Composable
private fun DaftarGrup() {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(Spasi.grup)) {
        items(DataContoh.grup, key = { it.id }) { grup ->
            KartuPanel(grup.nama) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Mandor: ${grup.mandor}  •  ${grup.anggota.joinToString(", ")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    if (grup.belumDibaca > 0) Badge { Text("${grup.belumDibaca}") }
                }
                Spacer(Modifier.height(Spasi.grupKecil))
                Text(grup.pesanTerakhir, style = MaterialTheme.typography.bodyLarge)
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(Modifier.padding(Spasi.dalamKartu)) {
                    Text("Kartu Skill", style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(4.dp))
                    Text("standar-detail-gajah v2",
                        style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Standar visual siapa tahu. Terverifikasi otomatis • " +
                            "terpasang: SUMO • belum: BagusUlya",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(Spasi.grup))
                    Row(horizontalArrangement = Arrangement.spacedBy(Spasi.grupKecil)) {
                        Button(onClick = {}, modifier = Modifier.heightIn(min = Spasi.sentuhMin)) {
                            Text("Pasang")
                        }
                        OutlinedButton(onClick = {},
                            modifier = Modifier.heightIn(min = Spasi.sentuhMin)) {
                            Text("Lihat isi")
                        }
                    }
                }
            }
        }
        item { CatatanContoh() }
        item { Spacer(Modifier.height(Spasi.bagian)) }
    }
}

@Composable
private fun DaftarProyek() {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(Spasi.grup)) {
        items(DataContoh.proyek, key = { it.id }) { proyek ->
            KartuPanel(proyek.nama) {
                Text(proyek.status, style = MaterialTheme.typography.bodyLarge)
                Text(
                    "${proyek.stok}  •  ${proyek.jadwalBerikutnya}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
            Text("Papan Slot", style = MaterialTheme.typography.titleMedium)
        }
        items(DataContoh.slot) { slot ->
            Row(
                Modifier.fillMaxWidth().heightIn(min = Spasi.sentuhMin),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(slot.jam, style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.width(64.dp))
                Column(Modifier.weight(1f)) {
                    Text(slot.isi, style = MaterialTheme.typography.bodyLarge)
                    Text(slot.lini, style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                AssistChip(
                    onClick = {},
                    label = { Text(if (slot.terisi) "Terisi" else "Kosong") }
                )
            }
        }
        item { CatatanContoh() }
        item { Spacer(Modifier.height(Spasi.bagian)) }
    }
}

@Composable
private fun DaftarVonis() {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(Spasi.grup)) {
        item {
            Text("Menunggu keputusan Bagus",
                style = MaterialTheme.typography.titleMedium)
        }
        items(DataContoh.antrean, key = { it.id }) { item ->
            KartuPanel(item.judul) {
                Text(item.jenis.label, style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(4.dp))
                Text(item.keterangan, style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(Spasi.grup))
                Row(horizontalArrangement = Arrangement.spacedBy(Spasi.grupKecil)) {
                    Button(onClick = {}, modifier = Modifier.heightIn(min = Spasi.sentuhMin)) {
                        Text("Cocok")
                    }
                    OutlinedButton(onClick = {},
                        modifier = Modifier.heightIn(min = Spasi.sentuhMin)) {
                        Text("Ulangi")
                    }
                }
            }
        }
        item { CatatanContoh() }
        item { Spacer(Modifier.height(Spasi.bagian)) }
    }
}

@Composable
private fun DaftarSesiAkun(daftarAkun: List<Akun>) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(Spasi.grup)) {
        item {
            Text(
                "Sesi login terisolasi per akun. Reset dan hapus sesi nyata masuk tahap 2.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        items(daftarAkun, key = { it.id }) { akun ->
            KartuPanel(akun.nama) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AvatarAkun(akun, ukuran = 40)
                    Spacer(Modifier.width(Spasi.grup))
                    Column(Modifier.weight(1f)) {
                        Text(akun.status.label,
                            style = MaterialTheme.typography.bodyLarge)
                        Text(
                            buildString {
                                append("Terakhir dibuka ${akun.terakhirDibuka}")
                                akun.wilayahProxy?.let { append("  •  $it") }
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(Spasi.grup))
                Row(horizontalArrangement = Arrangement.spacedBy(Spasi.grupKecil)) {
                    OutlinedButton(onClick = {},
                        modifier = Modifier.heightIn(min = Spasi.sentuhMin)) {
                        Text("Reset sesi")
                    }
                    OutlinedButton(onClick = {},
                        modifier = Modifier.heightIn(min = Spasi.sentuhMin)) {
                        Text("Hapus profil")
                    }
                }
            }
        }
        item { CatatanContoh() }
        item { Spacer(Modifier.height(Spasi.bagian)) }
    }
}

// ---------------- Tab Pengaturan ----------------

@Composable
fun LayarPengaturan(modeTema: ModeTema, onModeTema: (ModeTema) -> Unit) {
    var pantauLatar by remember { mutableStateOf(true) }
    var bunyiGeser by remember { mutableStateOf(false) }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = Spasi.tepiLayar),
        verticalArrangement = Arrangement.spacedBy(Spasi.grup)
    ) {
        item { Spacer(Modifier.height(Spasi.grupKecil)) }
        item { KepalaLayar("Pengaturan", "Sedikit dan fokus, seperti referensi") }
        item {
            KartuPanel("Tampilan") {
                ModeTema.entries.forEach { mode ->
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = Spasi.sentuhMin)
                            .clickable { onModeTema(mode) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(mode.label, Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyLarge)
                        if (modeTema == mode) {
                            Text("✓", color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        item {
            KartuPanel("Kantor") {
                BarisSaklar("Pantau pesan latar belakang", pantauLatar) { pantauLatar = it }
                BarisSaklar("Bunyi geser kartu", bunyiGeser) { bunyiGeser = it }
            }
        }
        item {
            KartuPanel("Tentang") {
                Text("Kotak Segitiga 0.2.0",
                    style = MaterialTheme.typography.bodyLarge)
                Text(
                    "Ruang multi-AI: chat grup, kartu skill, login browser " +
                        "terisolasi per akun, proxy per akun.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item { Spacer(Modifier.height(Spasi.bagian)) }
    }
}

@Composable
private fun BarisSaklar(label: String, aktif: Boolean, onUbah: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = Spasi.sentuhMin),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Switch(checked = aktif, onCheckedChange = onUbah)
    }
}
