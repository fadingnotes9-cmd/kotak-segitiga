package id.bagus.kotaksegitiga.ui.layar

import android.app.ActivityManager
import android.content.Context
import android.os.Environment
import android.os.StatFs
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import id.bagus.kotaksegitiga.data.Akun
import id.bagus.kotaksegitiga.data.DataContoh
import id.bagus.kotaksegitiga.data.Grup
import id.bagus.kotaksegitiga.data.PilihanAksen
import id.bagus.kotaksegitiga.data.PilihanLatarPreset
import id.bagus.kotaksegitiga.data.StatusAkun
import id.bagus.kotaksegitiga.data.ambilSandiProxy
import id.bagus.kotaksegitiga.data.cekIpKeluar
import id.bagus.kotaksegitiga.data.ujiVpnAkun
import id.bagus.kotaksegitiga.vpn.WarpVpn
import id.bagus.kotaksegitiga.data.muatAktivitas7Hari
import id.bagus.kotaksegitiga.data.muatSaklar
import id.bagus.kotaksegitiga.data.simpanFotoInternal
import id.bagus.kotaksegitiga.data.simpanSaklar
import id.bagus.kotaksegitiga.data.simpanSandiProxy
import id.bagus.kotaksegitiga.data.ukurLatensiMuse
import id.bagus.kotaksegitiga.sesi.hapusProfilAkun
import id.bagus.kotaksegitiga.sesi.multiProfilDidukung
import id.bagus.kotaksegitiga.sesi.resetSesiAkun
import id.bagus.kotaksegitiga.ui.komponen.AvatarAkun
import id.bagus.kotaksegitiga.ui.komponen.DialogKuota
import id.bagus.kotaksegitiga.ui.komponen.KartuDompetAkun
import id.bagus.kotaksegitiga.ui.komponen.KepalaLayar
import id.bagus.kotaksegitiga.ui.komponen.LembarAvatarWarna
import id.bagus.kotaksegitiga.ui.komponen.TileAkun
import id.bagus.kotaksegitiga.ui.komponen.gradasiLatarPreset
import id.bagus.kotaksegitiga.ui.komponen.labelLatarPreset
import id.bagus.kotaksegitiga.ui.tema.ModeTema
import id.bagus.kotaksegitiga.ui.tema.Spasi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Struktur sederhana pola referensi Muse Multi:
// Akun, Monitor, Grup (pembeda kita), Pengaturan.
// Tidak ada halaman Proyek/Vonis/Sesi yang membingungkan.

// ---------------- Tab Akun: deck dompet + tile mini ----------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayarAkun(
    daftarAkun: List<Akun>,
    onUbahAkun: (Akun) -> Unit,
    onTambahAkun: (Akun) -> Unit,
    onHapusAkun: (Akun) -> Unit = {},
    onBukaBrowser: (Akun) -> Unit = {}
) {
    val context = LocalContext.current
    var filter by remember { mutableStateOf("Semua") }
    var akunDetail by remember { mutableStateOf<Akun?>(null) }
    var akunAvatar by remember { mutableStateOf<Akun?>(null) }
    var tampilTambah by remember { mutableStateOf(false) }
    var akunProxy by remember { mutableStateOf<Akun?>(null) }
    var dialogIp by remember { mutableStateOf<String?>(null) }
    var dialogPesan by remember { mutableStateOf<String?>(null) }
    var konfirmasiHapus by remember { mutableStateOf<Akun?>(null) }
    val scope = rememberCoroutineScope()

    val peluncurFotoAvatar = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val akun = akunAvatar
        if (uri != null && akun != null) {
            val path = simpanFotoInternal(context, uri, "avatar_${akun.id}.jpg", 512)
            if (path != null) {
                val baru = akun.copy(fotoPath = path)
                onUbahAkun(baru); akunAvatar = baru
            }
        }
    }
    val peluncurFotoLatar = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val akun = akunAvatar
        if (uri != null && akun != null) {
            val path = simpanFotoInternal(context, uri, "latar_${akun.id}.jpg", 1280)
            if (path != null) {
                val baru = akun.copy(latarKartu = path)
                onUbahAkun(baru); akunAvatar = baru
            }
        }
    }

    val tersaring = when (filter) {
        "Aktif" -> daftarAkun.filter { it.status == StatusAkun.AKTIF }
        "Baru" -> daftarAkun.filter { it.status == StatusAkun.BARU }
        else -> daftarAkun
    }
    val pagerState = rememberPagerState(pageCount = { tersaring.size.coerceAtLeast(1) })

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = Spasi.tepiLayar),
            verticalArrangement = Arrangement.spacedBy(Spasi.grup)
        ) {
            item { Spacer(Modifier.height(Spasi.grupKecil)) }
            item {
                KepalaLayar(
                    "Akun",
                    "${daftarAkun.size} akun Muse  •  geser kartu, ketuk untuk detail kuota"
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
                        "Tidak ada akun pada filter ini. Ketuk tombol + untuk menambah akun Muse.",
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
                // Tile mini ringkas di bawah deck, pola referensi.
                items(tersaring, key = { it.id }) { akun ->
                    val indeks = tersaring.indexOf(akun)
                    TileAkun(
                        akun = akun,
                        terpilih = pagerState.currentPage == indeks,
                        onKetuk = {
                            scope.launch { pagerState.animateScrollToPage(indeks) }
                            akunDetail = akun
                        }
                    )
                }
            }
            item { Spacer(Modifier.height(96.dp)) }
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
        DialogKuota(
            akun = akun,
            onTutup = { akunDetail = null },
            onBukaBrowser = { akunDetail = null; onBukaBrowser(akun) },
            onAturProxy = { akunProxy = akun },
            onCekIp = {
                dialogIp = "Mengecek IP keluar akun ${akun.nama}…"
                scope.launch {
                    val hasil = withContext(Dispatchers.IO) { cekIpKeluar(context, akun) }
                    dialogIp = hasil.fold(
                        onSuccess = { ip ->
                            val baru = akun.copy(ipTerlihat = ip)
                            onUbahAkun(baru)
                            akunDetail = baru
                            "IP keluar akun ${akun.nama}:\n$ip\n" +
                                if (akun.proxyAktif) "(lewat proxy ${akun.labelProxy.removePrefix("Proxy ")})"
                                else "(koneksi langsung, tanpa proxy)"
                        },
                        onFailure = { e ->
                            "Cek IP gagal: ${e.message ?: "galat jaringan"}.\n" +
                                if (akun.proxyAktif)
                                    "Proxy mungkin mati; TIDAK dialihkan ke IP asli."
                                else "Periksa koneksi internet."
                        }
                    )
                }
            },
            onUjiVpn = {
                dialogIp = "Menguji VPN/proxy akun ${akun.nama}…"
                scope.launch {
                    val hasil = withContext(Dispatchers.IO) { ujiVpnAkun(context, akun) }
                    dialogIp = hasil.fold(
                        onSuccess = { it },
                        onFailure = { e -> e.message ?: "Uji VPN gagal." }
                    )
                }
            },
            onResetSesi = {
                dialogPesan = if (resetSesiAkun(akun))
                    "Sesi ${akun.nama} direset. Cookie dan penyimpanan profil akun ini " +
                        "dihapus; akun lain tidak terganggu."
                else
                    "Reset tidak tersedia: WebView perangkat ini tidak mendukung " +
                        "multi-profile."
            },
            onHapus = { konfirmasiHapus = akun }
        )
    }
    dialogIp?.let { pesan ->
        AlertDialog(
            onDismissRequest = { dialogIp = null },
            title = { Text("Cek IP / Uji VPN") },
            text = { Text(pesan, style = MaterialTheme.typography.bodyLarge) },
            confirmButton = {
                TextButton(onClick = { dialogIp = null }) { Text("Tutup") }
            }
        )
    }
    dialogPesan?.let { pesan ->
        AlertDialog(
            onDismissRequest = { dialogPesan = null },
            title = { Text("Reset sesi") },
            text = { Text(pesan, style = MaterialTheme.typography.bodyLarge) },
            confirmButton = {
                TextButton(onClick = { dialogPesan = null }) { Text("Tutup") }
            }
        )
    }
    akunProxy?.let { akun ->
        LembarProxy(
            akun = akun,
            onSimpan = { host, port, pengguna, sandi, aktif ->
                simpanSandiProxy(context, akun.id, sandi)
                val baru = akun.copy(
                    proxyHost = host.ifBlank { null },
                    proxyPort = port,
                    proxyPengguna = pengguna.ifBlank { null },
                    proxyAktif = aktif && host.isNotBlank() && port != null,
                    ipTerlihat = null
                )
                onUbahAkun(baru)
                akunProxy = null
                akunDetail = baru
            },
            onTutup = { akunProxy = null }
        )
    }
    konfirmasiHapus?.let { akun ->
        AlertDialog(
            onDismissRequest = { konfirmasiHapus = null },
            title = { Text("Hapus akun ${akun.nama}?") },
            text = {
                Text(
                    "Profil browser, cookie, foto, dan kredensial proxy akun ini " +
                        "dihapus dari HP. Tindakan ini tidak bisa dibatalkan."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    hapusProfilAkun(akun)
                    onHapusAkun(akun)
                    konfirmasiHapus = null
                    akunDetail = null
                }) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { konfirmasiHapus = null }) { Text("Batal") }
            }
        )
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
            onTutup = { akunAvatar = null },
            onPilihFoto = {
                peluncurFotoAvatar.launch(
                    PickVisualMediaRequest(
                        ActivityResultContracts.PickVisualMedia.ImageOnly
                    )
                )
            },
            onHapusFoto = {
                val baru = akun.copy(fotoPath = null)
                onUbahAkun(baru); akunAvatar = baru
            },
            onPilihLatarPreset = { id ->
                val baru = akun.copy(latarKartu = id)
                onUbahAkun(baru); akunAvatar = baru
            },
            onPilihLatarFoto = {
                peluncurFotoLatar.launch(
                    PickVisualMediaRequest(
                        ActivityResultContracts.PickVisualMedia.ImageOnly
                    )
                )
            }
        )
    }
    if (tampilTambah) {
        LembarTambahAkun(
            onSimpan = { nama, aksen ->
                onTambahAkun(
                    Akun(
                        id = "a${System.currentTimeMillis()}",
                        nama = nama, aksen = aksen,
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
            Text("Tambah Akun Muse", style = MaterialTheme.typography.titleMedium)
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
                        if (aksen == warna) Text(
                            "✓", color = Color.White, fontWeight = FontWeight.Bold
                        )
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
                "Setelah tersimpan, ketuk kartu lalu Buka Muse untuk login. " +
                    "Tiap akun punya profil browser terisolasi sendiri.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = Spasi.grupKecil)
            )
        }
    }
}

// Lembar atur proxy per akun. Kata sandi disimpan terenkripsi Keystore.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LembarProxy(
    akun: Akun,
    onSimpan: (String, Int?, String, String, Boolean) -> Unit,
    onTutup: () -> Unit
) {
    val context = LocalContext.current
    var host by remember { mutableStateOf(akun.proxyHost ?: "") }
    var port by remember { mutableStateOf(akun.proxyPort?.toString() ?: "") }
    var pengguna by remember { mutableStateOf(akun.proxyPengguna ?: "") }
    var sandi by remember { mutableStateOf(ambilSandiProxy(context, akun.id)) }
    var aktif by remember { mutableStateOf(akun.proxyAktif) }
    ModalBottomSheet(onDismissRequest = onTutup) {
        Column(
            Modifier.fillMaxWidth()
                .padding(horizontal = Spasi.tepiLayar)
                .padding(bottom = Spasi.bagian)
        ) {
            Text("VPN/Proxy — ${akun.nama}", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                "VPN per akun di aplikasi ini berjalan sebagai proxy per akun; " +
                    "VPN Android sistem hanya bisa satu untuk seluruh HP, tidak " +
                    "bisa beda per akun. Satu akun satu alamat stabil. Kata sandi " +
                    "disimpan terenkripsi Android Keystore. Proxy gagal tidak " +
                    "dialihkan diam-diam ke IP asli.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(Spasi.grupKecil))
            Text(
                "Contoh format isian: host proxy.contoh.com, port 8080, " +
                    "pengguna dan kata sandi dari penyedia. Tempel konfigurasi " +
                    "menerima format host:port atau pengguna:sandi@host:port.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(Spasi.grupKecil))
            val clipboard = LocalClipboardManager.current
            var pesanTempel by remember { mutableStateOf<String?>(null) }
            OutlinedButton(
                onClick = {
                    val teks = clipboard.getText()?.text?.trim().orEmpty()
                    val bersih = teks.removePrefix("http://").removePrefix("https://")
                    val bagian = bersih.substringAfterLast('@')
                    val kredensial = bersih.substringBeforeLast('@', "")
                    val hostPort = bagian.split(":")
                    if (hostPort.size == 2 && hostPort[1].toIntOrNull() != null) {
                        host = hostPort[0].trim()
                        port = hostPort[1].trim()
                        if (kredensial.contains(":")) {
                            pengguna = kredensial.substringBefore(":")
                            sandi = kredensial.substringAfter(":")
                        }
                        aktif = true
                        pesanTempel = "Konfigurasi tertempel. Periksa lalu Simpan, " +
                            "kemudian Uji VPN dari popup akun."
                    } else {
                        pesanTempel = "Clipboard tidak berisi format " +
                            "host:port atau pengguna:sandi@host:port."
                    }
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) { Text("Tempel konfigurasi dari clipboard") }
            pesanTempel?.let {
                Text(it, style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp))
            }
            Spacer(Modifier.height(Spasi.grupKecil))
            Text(
                "Cara aman mendapatkan VPN/proxy uji coba: ambil dari penyedia " +
                    "resmi berbayar/uji coba resmi mereka, satu akun satu alamat " +
                    "stabil, jangan ganti-ganti IP. Jangan pakai proxy publik " +
                    "gratis acak: lalu lintas akunmu bisa dibaca pemiliknya dan " +
                    "akun bisa dibatasi. Aplikasi ini tidak menanam proxy atau " +
                    "kredensial bawaan.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(Spasi.grup))
            BarisSaklar("VPN/Proxy aktif untuk akun ini", aktif) { aktif = it }
            Spacer(Modifier.height(Spasi.grupKecil))
            OutlinedTextField(
                value = host, onValueChange = { host = it },
                label = { Text("Host proxy (mis. proxy.contoh.com)") },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(Spasi.grupKecil))
            OutlinedTextField(
                value = port, onValueChange = { port = it.filter { c -> c.isDigit() } },
                label = { Text("Port (mis. 8080)") },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(Spasi.grupKecil))
            OutlinedTextField(
                value = pengguna, onValueChange = { pengguna = it },
                label = { Text("Pengguna (bila ada)") },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(Spasi.grupKecil))
            OutlinedTextField(
                value = sandi, onValueChange = { sandi = it },
                label = { Text("Kata sandi (bila ada)") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(Spasi.grup))
            Button(
                onClick = {
                    onSimpan(host.trim(), port.toIntOrNull(), pengguna.trim(), sandi, aktif)
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) { Text("Simpan VPN/Proxy") }
        }
    }
}

// ---------------- Tab Monitor: angka nyata perangkat ----------------

@Composable
fun LayarMonitor(daftarAkun: List<Akun>) {
    val context = LocalContext.current
    var latensi by remember { mutableStateOf<String>("Mengukur…") }
    LaunchedEffect(Unit) {
        latensi = withContext(Dispatchers.IO) { ukurLatensiMuse() }
            .fold(
                onSuccess = { "$it ms" },
                onFailure = { "Tidak terjangkau" }
            )
    }
    val ramTerpakai = remember {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val info = ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)
        val terpakaiGb = (info.totalMem - info.availMem) / 1_073_741_824.0
        val totalGb = info.totalMem / 1_073_741_824.0
        "%.1f / %.1f GB".format(terpakaiGb, totalGb)
    }
    val ruangBebas = remember {
        runCatching {
            val stat = StatFs(Environment.getDataDirectory().path)
            "%.1f GB".format(stat.availableBytes / 1_073_741_824.0)
        }.getOrDefault("—")
    }
    val aktivitas = remember { muatAktivitas7Hari(context) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = Spasi.tepiLayar),
        verticalArrangement = Arrangement.spacedBy(Spasi.grup)
    ) {
        item { Spacer(Modifier.height(Spasi.grupKecil)) }
        item { KepalaLayar("Monitor", "Kondisi HP dan akun, dibaca lokal") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(Spasi.grup)) {
                KartuAngka("RAM HP terpakai", ramTerpakai, Modifier.weight(1f))
                KartuAngka("Ruang bebas", ruangBebas, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(Spasi.grup)) {
                KartuAngka("Latensi muse.ai", latensi, Modifier.weight(1f))
                KartuAngka(
                    "Belum dibaca",
                    "${daftarAkun.sumOf { it.belumDibaca }} pesan",
                    Modifier.weight(1f)
                )
            }
        }
        item {
            KartuPanel("Aktivitas 7 hari (buka akun)") {
                val maks = (aktivitas.maxOfOrNull { it.second } ?: 0).coerceAtLeast(1)
                Row(
                    Modifier.fillMaxWidth().height(120.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    aktivitas.forEach { (label, nilai) ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "$nilai",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                            Box(
                                Modifier.width(22.dp)
                                    .height((16 + 64 * nilai / maks).dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(
                                        if (nilai == maks && nilai > 0)
                                            MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        item {
            KartuPanel("Sisa kuota mingguan per akun") {
                if (daftarAkun.isEmpty()) {
                    Text(
                        "Belum ada akun.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                daftarAkun.forEach { akun ->
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = Spasi.sentuhMin)
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AvatarAkun(akun, ukuran = 36)
                        Spacer(Modifier.width(Spasi.grup))
                        Text(
                            akun.nama, Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        val sisa = akun.sisaMingguanPersen
                        if (sisa != null) {
                            Text(
                                "$sisa%",
                                style = MaterialTheme.typography.titleMedium,
                                color = akun.aksen
                            )
                        } else {
                            Text(
                                "Belum sinkron",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        item {
            Text(
                if (multiProfilDidukung())
                    "Sesi login terisolasi per akun (multi-profile WebView aktif)."
                else
                    "WebView perangkat ini tidak mendukung multi-profile: sesi akun " +
                        "berbagi profil bawaan. Perbarui Android System WebView/Chrome.",
                style = MaterialTheme.typography.labelSmall,
                color = if (multiProfilDidukung())
                    MaterialTheme.colorScheme.onSurfaceVariant
                else MaterialTheme.colorScheme.error
            )
        }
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
            Text(
                label, style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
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

// ---------------- Tab Grup: pembeda kita ----------------

@Composable
fun LayarGrup() {
    var grupTerbuka by remember { mutableStateOf<Grup?>(null) }
    val grup = grupTerbuka
    if (grup != null) {
        RuangGrup(grup, onKembali = { grupTerbuka = null })
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = Spasi.tepiLayar),
        verticalArrangement = Arrangement.spacedBy(Spasi.grup)
    ) {
        item { Spacer(Modifier.height(Spasi.grupKecil)) }
        item {
            KepalaLayar(
                "Grup",
                "Chat grup antar Muse dan API, kartu skill bisa dipasang semua anggota"
            )
        }
        items(DataContoh.grup, key = { it.id }) { g ->
            Surface(
                modifier = Modifier.fillMaxWidth().clickable { grupTerbuka = g },
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                )
            ) {
                Column(Modifier.padding(Spasi.dalamKartu)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            g.nama, style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )
                        if (g.belumDibaca > 0) Badge { Text("${g.belumDibaca}") }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Mandor: ${g.mandor}  •  ${g.anggota.joinToString(", ")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(Spasi.grupKecil))
                    Text(g.pesanTerakhir, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
        item {
            Text(
                "Daftar grup masih contoh. Chat grup nyata menyusul tahap 3.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item { Spacer(Modifier.height(Spasi.bagian)) }
    }
}

@Composable
private fun RuangGrup(grup: Grup, onKembali: () -> Unit) {
    var skillTerpasang by remember { mutableStateOf(false) }
    var tampilIsiSkill by remember { mutableStateOf(false) }
    BackHandler { onKembali() }
    Column(Modifier.fillMaxSize().padding(horizontal = Spasi.tepiLayar)) {
        Spacer(Modifier.height(Spasi.grupKecil))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onKembali, modifier = Modifier.size(44.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
            }
            Column(Modifier.weight(1f)) {
                Text(grup.nama, style = MaterialTheme.typography.titleMedium)
                Text(
                    "Mandor: ${grup.mandor}  •  ${grup.anggota.joinToString(", ")}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(Spasi.grup))
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(Spasi.grup)
        ) {
            items(DataContoh.pesanGrup) { pesan ->
                Column(
                    Modifier.fillMaxWidth(),
                    horizontalAlignment = if (pesan.dariSaya) Alignment.End
                    else Alignment.Start
                ) {
                    Text(
                        pesan.pengirim,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(2.dp))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (pesan.dariSaya)
                            MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            pesan.isi,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(
                                horizontal = Spasi.dalamKartu, vertical = 10.dp
                            )
                        )
                    }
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
                        Text(
                            "Kartu Skill", style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "standar-detail-gajah v2",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            "Standar visual siapa tahu. Semua anggota grup bisa " +
                                "melihat isi dan memasangnya.\n" +
                                if (skillTerpasang)
                                    "Terpasang: SUMO, BagusUlya"
                                else
                                    "Terpasang: SUMO  •  belum: BagusUlya",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(Spasi.grup))
                        Row(horizontalArrangement = Arrangement.spacedBy(Spasi.grupKecil)) {
                            Button(
                                onClick = { skillTerpasang = true },
                                enabled = !skillTerpasang,
                                modifier = Modifier.heightIn(min = Spasi.sentuhMin)
                            ) { Text(if (skillTerpasang) "Sudah terpasang" else "Pasang") }
                            OutlinedButton(
                                onClick = { tampilIsiSkill = true },
                                modifier = Modifier.heightIn(min = Spasi.sentuhMin)
                            ) { Text("Lihat isi") }
                        }
                    }
                }
            }
            item {
                Text(
                    "Ruang contoh. Chat grup nyata (anggota menjawab paralel, " +
                        "mengalir seperti chat pribadi) menyusul tahap 3.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item { Spacer(Modifier.height(Spasi.bagian)) }
        }
    }
    if (tampilIsiSkill) {
        AlertDialog(
            onDismissRequest = { tampilIsiSkill = false },
            title = { Text("standar-detail-gajah v2") },
            text = {
                Text(
                    "Isi skill (contoh): set berlapis padat digambar baru tiap judul, " +
                        "visual mengikuti narasi kata per kata, subtitle frasa utuh " +
                        "kata kunci kuning, sinkron dari timestamp VO asli, render " +
                        "deterministik -14 LUFS. Pemindaian keamanan wajib sebelum " +
                        "skill aktif pada tahap 4."
                )
            },
            confirmButton = {
                TextButton(onClick = { tampilIsiSkill = false }) { Text("Tutup") }
            }
        )
    }
}

// ---------------- Tab Pengaturan ramping ----------------

@Composable
fun LayarPengaturan(
    modeTema: ModeTema,
    onModeTema: (ModeTema) -> Unit,
    latarAplikasi: String? = null,
    onLatarAplikasi: (String?) -> Unit = {}
) {
    val context = LocalContext.current
    val peluncurLatar = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val path = simpanFotoInternal(context, uri, "latar_aplikasi.jpg", 1600)
            if (path != null) onLatarAplikasi(path)
        }
    }
    var pantauLatar by remember { mutableStateOf(muatSaklar(context, "pantau_latar", true)) }
    var bunyiGeser by remember { mutableStateOf(muatSaklar(context, "bunyi_geser", false)) }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = Spasi.tepiLayar),
        verticalArrangement = Arrangement.spacedBy(Spasi.grup)
    ) {
        item { Spacer(Modifier.height(Spasi.grupKecil)) }
        item { KepalaLayar("Pengaturan", "Sedikit dan fokus, seperti referensi") }
        item {
            KartuPanel("Tema") {
                ModeTema.entries.forEach { mode ->
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = Spasi.sentuhMin)
                            .clickable { onModeTema(mode) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            mode.label, Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        if (modeTema == mode) {
                            Text(
                                "✓", color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
        item {
            KartuPanel("Latar aplikasi") {
                Text(
                    "Preset atau foto custom dari galeri. Overlay redup otomatis " +
                        "menjaga teks tetap terbaca.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(Spasi.grup))
                listOf(PilihanLatarPreset.take(4), PilihanLatarPreset.drop(4))
                    .forEach { baris ->
                        Row(horizontalArrangement = Arrangement.spacedBy(Spasi.grupKecil)) {
                            baris.forEach { id ->
                                Box(
                                    Modifier.size(56.dp, 44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(gradasiLatarPreset(id, PilihanAksen[0]))
                                        .border(
                                            width = if (latarAplikasi == id) 3.dp else 0.dp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable { onLatarAplikasi(id) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        labelLatarPreset(id), color = Color.White,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(Spasi.grupKecil))
                    }
                Row(horizontalArrangement = Arrangement.spacedBy(Spasi.grupKecil)) {
                    OutlinedButton(
                        onClick = {
                            peluncurLatar.launch(
                                PickVisualMediaRequest(
                                    ActivityResultContracts.PickVisualMedia.ImageOnly
                                )
                            )
                        },
                        modifier = Modifier.heightIn(min = Spasi.sentuhMin)
                    ) { Text("Foto custom") }
                    if (latarAplikasi != null) {
                        OutlinedButton(
                            onClick = { onLatarAplikasi(null) },
                            modifier = Modifier.heightIn(min = Spasi.sentuhMin)
                        ) { Text("Tanpa latar") }
                    }
                }
            }
        }
        item {
            KartuPanel("Kantor") {
                BarisSaklar("Pantau pesan latar belakang", pantauLatar) {
                    pantauLatar = it; simpanSaklar(context, "pantau_latar", it)
                }
                BarisSaklar("Bunyi geser kartu", bunyiGeser) {
                    bunyiGeser = it; simpanSaklar(context, "bunyi_geser", it)
                }
            }
        }
        item {
            KartuPanel("Uji VPN WARP (satu HP)") {
                var statusWarp by remember {
                    mutableStateOf(
                        if (WarpVpn.tersambung) "Status: tersambung"
                        else "Status: terputus"
                    )
                }
                var ipSebelum by remember { mutableStateOf<String?>(null) }
                var ipSesudah by remember { mutableStateOf<String?>(null) }
                val scopeWarp = rememberCoroutineScope()
                fun nyalakanWarp() {
                    statusWarp = "Mendaftarkan perangkat WARP dan menyalakan tunnel…"
                    scopeWarp.launch {
                        ipSebelum = withContext(Dispatchers.IO) {
                            runCatching {
                                java.net.URL("https://api.ipify.org")
                                    .readText().trim()
                            }.getOrNull()
                        }
                        val hasil = withContext(Dispatchers.IO) {
                            WarpVpn.nyalakan(context)
                        }
                        statusWarp = hasil.fold(
                            onSuccess = { "Status: tersambung (WARP satu HP)" },
                            onFailure = { e -> e.message ?: "Uji VPN WARP gagal." }
                        )
                        if (hasil.isSuccess) {
                            kotlinx.coroutines.delay(2500)
                            ipSesudah = withContext(Dispatchers.IO) {
                                runCatching {
                                    java.net.URL("https://api.ipify.org")
                                        .readText().trim()
                                }.getOrNull()
                            }
                        }
                    }
                }
                val peluncurIzinVpn = rememberLauncherForActivityResult(
                    ActivityResultContracts.StartActivityForResult()
                ) { hasil ->
                    if (hasil.resultCode == android.app.Activity.RESULT_OK) {
                        nyalakanWarp()
                    } else {
                        statusWarp = "Izin VPN ditolak. Uji VPN tidak dinyalakan."
                    }
                }
                Text(
                    "WARP berlaku satu HP untuk semua akun, bukan beda per " +
                        "akun. Untuk beda alamat per akun pakai VPN/Proxy di " +
                        "popup tiap akun. Izin VPN Android hanya diminta saat " +
                        "tombol ini ditekan. Pendaftaran WARP gratis memakai " +
                        "jalur yang bisa berubah sewaktu-waktu; bila gagal, " +
                        "alasannya tampil apa adanya.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(Spasi.grupKecil))
                Text(statusWarp, style = MaterialTheme.typography.bodyLarge)
                ipSebelum?.let {
                    Text("IP sebelum: $it", style = MaterialTheme.typography.bodyMedium)
                }
                ipSesudah?.let {
                    Text(
                        "IP sesudah tersambung: $it",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Spacer(Modifier.height(Spasi.grup))
                Row(horizontalArrangement = Arrangement.spacedBy(Spasi.grupKecil)) {
                    Button(
                        onClick = {
                            val izin = android.net.VpnService.prepare(context)
                            if (izin != null) peluncurIzinVpn.launch(izin)
                            else nyalakanWarp()
                        },
                        modifier = Modifier.heightIn(min = Spasi.sentuhMin)
                    ) { Text("Nyalakan Uji VPN") }
                    OutlinedButton(
                        onClick = {
                            scopeWarp.launch {
                                val hasil = withContext(Dispatchers.IO) {
                                    WarpVpn.matikan(context)
                                }
                                statusWarp = hasil.fold(
                                    onSuccess = { "Status: terputus" },
                                    onFailure = { e -> e.message ?: "Gagal mematikan." }
                                )
                                ipSesudah = null
                            }
                        },
                        modifier = Modifier.heightIn(min = Spasi.sentuhMin)
                    ) { Text("Matikan") }
                }
            }
        }
        item {
            KartuPanel("Tentang") {
                Text("Kotak Segitiga 0.4.2", style = MaterialTheme.typography.bodyLarge)
                Text(
                    "Multi-akun Muse seperti referensi, pembedanya chat grup dan " +
                        "transfer skill. Login browser terisolasi dan proxy per akun.",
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
