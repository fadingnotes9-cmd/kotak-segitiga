package id.bagus.kotaksegitiga.ui.layar

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import id.bagus.kotaksegitiga.data.Akun
import id.bagus.kotaksegitiga.data.AnggotaApi
import id.bagus.kotaksegitiga.data.judulPercakapanGrup
import id.bagus.kotaksegitiga.data.ujiProtokolMuse
import id.bagus.kotaksegitiga.data.GRUP_UTAMA_ID
import id.bagus.kotaksegitiga.data.GRUP_UTAMA_NAMA
import id.bagus.kotaksegitiga.data.JenisPesan
import id.bagus.kotaksegitiga.data.KartuSkill
import id.bagus.kotaksegitiga.data.KeadaanGrup
import id.bagus.kotaksegitiga.data.PesanChat
import id.bagus.kotaksegitiga.data.Polling
import id.bagus.kotaksegitiga.data.StatusStok
import id.bagus.kotaksegitiga.data.StokKonten
import id.bagus.kotaksegitiga.data.anggotaDisebut
import id.bagus.kotaksegitiga.data.kirimKeAnggotaApi
import id.bagus.kotaksegitiga.data.kunciApiAnggota
import id.bagus.kotaksegitiga.data.muatKeadaanGrup
import id.bagus.kotaksegitiga.data.simpanKeadaanGrup
import id.bagus.kotaksegitiga.data.simpanKunciApiAnggota
import id.bagus.kotaksegitiga.ui.komponen.KepalaLayar
import id.bagus.kotaksegitiga.ui.tema.Spasi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Tab Grup v0.5.0 — pembeda kita, semua nyata dan tersimpan lokal:
// chat grup anggota API (streaming, mention), polling, kartu skill,
// stok konten. Akun Muse WebView tidak bisa ikut otomatis: jujur di UI.

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayarGrup(
    daftarAkun: List<Akun> = emptyList(),
    onUbahAkun: (Akun) -> Unit = {}
) {
    val context = LocalContext.current
    var keadaan by remember { mutableStateOf(muatKeadaanGrup(context)) }
    var ruangTerbuka by remember { mutableStateOf(false) }

    fun ubah(baru: KeadaanGrup) {
        keadaan = baru
        simpanKeadaanGrup(context, baru)
    }

    if (ruangTerbuka) {
        RuangGrupNyata(
            daftarAkun = daftarAkun,
            keadaan = keadaan,
            onUbah = { ubah(it) },
            onKembali = { ruangTerbuka = false }
        )
        return
    }

    var tampilTambahAnggota by remember { mutableStateOf(false) }
    var anggotaDiedit by remember { mutableStateOf<AnggotaApi?>(null) }
    var judulStokBaru by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = Spasi.tepiLayar),
        verticalArrangement = Arrangement.spacedBy(Spasi.grup)
    ) {
        item { Spacer(Modifier.height(Spasi.grupKecil)) }
        item {
            KepalaLayar(
                "Grup",
                "Chat grup anggota API, polling, dan kartu skill yang bisa " +
                    "dipasang semua anggota"
            )
        }
        item {
            Surface(
                modifier = Modifier.fillMaxWidth().clickable { ruangTerbuka = true },
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                )
            ) {
                Column(Modifier.padding(Spasi.dalamKartu)) {
                    Text(GRUP_UTAMA_NAMA, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (keadaan.anggota.isEmpty())
                            "Belum ada anggota API. Tambah anggota di bawah, " +
                                "lalu masuk ruang grup."
                        else
                            "Anggota API: " +
                                keadaan.anggota.joinToString(", ") { it.nama },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    keadaan.pesan.lastOrNull()?.let { terakhir ->
                        Spacer(Modifier.height(Spasi.grupKecil))
                        Text(
                            "${terakhir.pengirim}: ${terakhir.isi.take(80)}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Spacer(Modifier.height(Spasi.grup))
                    Button(
                        onClick = { ruangTerbuka = true },
                        modifier = Modifier.heightIn(min = Spasi.sentuhMin)
                    ) { Text("Masuk ruang grup") }
                }
            }
        }
        item {
            Text(
                "Akun Muse bisa ikut grup lewat protokol langsung seperti " +
                    "SUMO, dinyalakan sadar per akun di bawah. Pesan grup " +
                    "hanya tampil di ruang grup aplikasi ini; di sisi Muse " +
                    "dipakai satu percakapan khusus berjudul " +
                    "'${judulPercakapanGrup()}' per akun, disembunyikan dari " +
                    "daftar chat browser akun di aplikasi ini. Jujur: di " +
                    "muse.ai resmi percakapan khusus grup itu tetap ada " +
                    "di akun tersebut karena server Muse menyimpannya.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item {
            Text("Akun Muse anggota grup", style = MaterialTheme.typography.titleMedium)
        }
        item {
            Text(
                "⚠ Jalur tidak resmi meniru klien web Muse (cara SUMO): " +
                    "ada risiko pembatasan akun. Jangan pakai akun utamamu. " +
                    "Mati secara bawaan; nyalakan hanya akun tambahan yang " +
                    "sudah login di browser profilnya.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }
        if (daftarAkun.isEmpty()) {
            item {
                Text(
                    "Belum ada akun Muse. Tambah akun di tab Akun dan login dulu.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        items(daftarAkun, key = { "muse-" + it.id }) { akun ->
            var hasilUji by remember { mutableStateOf<String?>(null) }
            val scopeUji = rememberCoroutineScope()
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                )
            ) {
                Column(Modifier.padding(Spasi.dalamKartu)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(akun.nama, style = MaterialTheme.typography.titleMedium)
                            Text(
                                if (akun.ikutGrup)
                                    "Ikut grup lewat protokol langsung. " +
                                        "Percakapan khusus: ${judulPercakapanGrup()}"
                                else "Tidak ikut grup (bawaan mati).",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = akun.ikutGrup,
                            onCheckedChange = { nyala ->
                                onUbahAkun(akun.copy(ikutGrup = nyala))
                            }
                        )
                    }
                    if (akun.ikutGrup) {
                        Spacer(Modifier.height(Spasi.grupKecil))
                        OutlinedButton(
                            onClick = {
                                hasilUji = "Menguji protokol akun ${akun.nama}…"
                                scopeUji.launch {
                                    hasilUji = withContext(Dispatchers.IO) {
                                        ujiProtokolMuse(context, akun)
                                    }
                                }
                            },
                            modifier = Modifier.heightIn(min = Spasi.sentuhMin)
                        ) { Text("Uji protokol akun ini") }
                        hasilUji?.let {
                            Spacer(Modifier.height(Spasi.grupKecil))
                            Text(it, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Anggota API",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { tampilTambahAnggota = true },
                    modifier = Modifier.heightIn(min = Spasi.sentuhMin)
                ) { Text("Tambah anggota") }
            }
        }
        if (keadaan.anggota.isEmpty()) {
            item {
                Text(
                    "Contoh: DeepSeek — endpoint https://api.deepseek.com/v1, " +
                        "model deepseek-chat, isi kunci API dari akun DeepSeek-mu. " +
                        "Kunci tersimpan terenkripsi di HP ini.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        items(keadaan.anggota, key = { it.id }) { anggota ->
            Surface(
                modifier = Modifier.fillMaxWidth()
                    .clickable { anggotaDiedit = anggota },
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                )
            ) {
                Column(Modifier.padding(Spasi.dalamKartu)) {
                    Text(anggota.nama, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${anggota.model}  •  ${anggota.endpoint}\n" +
                            if (kunciApiAnggota(context, anggota.id).isBlank())
                                "Kunci API belum diisi — ketuk untuk mengisi."
                            else "Kunci API terisi (terenkripsi). Ketuk untuk mengubah.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        item { Spacer(Modifier.height(Spasi.grupKecil)) }
        item {
            Text("Stok konten", style = MaterialTheme.typography.titleMedium)
        }
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spasi.grupKecil)
            ) {
                OutlinedTextField(
                    value = judulStokBaru,
                    onValueChange = { judulStokBaru = it },
                    label = { Text("Judul konten baru") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                Button(
                    onClick = {
                        if (judulStokBaru.isNotBlank()) {
                            ubah(keadaan.copy(
                                stok = keadaan.stok + StokKonten(
                                    "st${System.currentTimeMillis()}",
                                    judulStokBaru.trim()
                                )
                            ))
                            judulStokBaru = ""
                        }
                    },
                    modifier = Modifier.heightIn(min = Spasi.sentuhMin)
                ) { Text("Tambah") }
            }
        }
        if (keadaan.stok.isEmpty()) {
            item {
                Text(
                    "Stok kosong. Tambah judul, lalu ketuk statusnya untuk " +
                        "memindah Stok → Terjadwal → Tayang.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        items(keadaan.stok, key = { it.id }) { stok ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                )
            ) {
                Row(
                    Modifier.padding(Spasi.dalamKartu),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        stok.judul, Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    FilterChip(
                        selected = stok.status != StatusStok.STOK,
                        onClick = {
                            val berikut = when (stok.status) {
                                StatusStok.STOK -> StatusStok.TERJADWAL
                                StatusStok.TERJADWAL -> StatusStok.TAYANG
                                StatusStok.TAYANG -> StatusStok.STOK
                            }
                            ubah(keadaan.copy(stok = keadaan.stok.map {
                                if (it.id == stok.id) it.copy(status = berikut) else it
                            }))
                        },
                        label = { Text(stok.status.label) },
                        modifier = Modifier.heightIn(min = Spasi.sentuhMin)
                    )
                    TextButton(onClick = {
                        ubah(keadaan.copy(
                            stok = keadaan.stok.filter { it.id != stok.id }
                        ))
                    }) { Text("Hapus") }
                }
            }
        }
        item { Spacer(Modifier.height(Spasi.bagian)) }
    }

    if (tampilTambahAnggota) {
        DialogAnggotaApi(
            awal = null,
            onTutup = { tampilTambahAnggota = false },
            onSimpan = { nama, endpoint, model, kunci ->
                val id = "api${System.currentTimeMillis()}"
                if (kunci.isNotBlank()) simpanKunciApiAnggota(context, id, kunci)
                ubah(keadaan.copy(
                    anggota = keadaan.anggota + AnggotaApi(id, nama, endpoint, model)
                ))
                tampilTambahAnggota = false
            }
        )
    }
    anggotaDiedit?.let { anggota ->
        DialogAnggotaApi(
            awal = anggota,
            onTutup = { anggotaDiedit = null },
            onSimpan = { nama, endpoint, model, kunci ->
                if (kunci.isNotBlank()) {
                    simpanKunciApiAnggota(context, anggota.id, kunci)
                }
                ubah(keadaan.copy(anggota = keadaan.anggota.map {
                    if (it.id == anggota.id)
                        it.copy(nama = nama, endpoint = endpoint, model = model)
                    else it
                }))
                anggotaDiedit = null
            },
            onHapus = {
                simpanKunciApiAnggota(context, anggota.id, "")
                ubah(keadaan.copy(
                    anggota = keadaan.anggota.filter { it.id != anggota.id }
                ))
                anggotaDiedit = null
            }
        )
    }
}

@Composable
private fun DialogAnggotaApi(
    awal: AnggotaApi?,
    onTutup: () -> Unit,
    onSimpan: (String, String, String, String) -> Unit,
    onHapus: (() -> Unit)? = null
) {
    var nama by remember { mutableStateOf(awal?.nama ?: "") }
    var endpoint by remember { mutableStateOf(awal?.endpoint ?: "") }
    var model by remember { mutableStateOf(awal?.model ?: "") }
    var kunci by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onTutup,
        title = { Text(if (awal == null) "Tambah anggota API" else "Anggota API") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Spasi.grupKecil)) {
                OutlinedButton(
                    onClick = {
                        if (nama.isBlank()) nama = "DeepSeek"
                        endpoint = "https://api.deepseek.com/v1"
                        model = "deepseek-chat"
                    },
                    modifier = Modifier.heightIn(min = Spasi.sentuhMin)
                ) { Text("Isi contoh DeepSeek") }
                OutlinedTextField(
                    nama, { nama = it }, label = { Text("Nama anggota") },
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    endpoint, { endpoint = it },
                    label = { Text("Endpoint (https://…)") },
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    model, { model = it }, label = { Text("Model") },
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    kunci, { kunci = it },
                    label = {
                        Text(
                            if (awal == null) "Kunci API"
                            else "Kunci API baru (kosong = tetap)"
                        )
                    },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                    visualTransformation = PasswordVisualTransformation()
                )
                Text(
                    "Kunci API tersimpan terenkripsi Keystore di HP ini, " +
                        "tidak dikirim ke mana pun selain endpoint di atas.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (nama.isNotBlank() && endpoint.isNotBlank()) {
                        onSimpan(nama.trim(), endpoint.trim(), model.trim(), kunci.trim())
                    }
                }
            ) { Text("Simpan") }
        },
        dismissButton = {
            Row {
                if (onHapus != null) {
                    TextButton(onClick = onHapus) {
                        Text("Hapus", color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onTutup) { Text("Batal") }
            }
        }
    )
}

// ---------------- Ruang grup nyata ----------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RuangGrupNyata(
    daftarAkun: List<Akun>,
    keadaan: KeadaanGrup,
    onUbah: (KeadaanGrup) -> Unit,
    onKembali: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var draf by remember { mutableStateOf("") }
    var tampilPolling by remember { mutableStateOf(false) }
    var tampilSkill by remember { mutableStateOf(false) }
    var skillDilihat by remember { mutableStateOf<KartuSkill?>(null) }
    val mengalir = remember { mutableStateMapOf<String, String>() }
    val keadaanTerkini = remember { mutableStateOf(keadaan) }
    keadaanTerkini.value = keadaan

    fun ubah(baru: KeadaanGrup) {
        keadaanTerkini.value = baru
        onUbah(baru)
    }

    BackHandler { onKembali() }
    val pesanGrup = keadaan.pesan.filter { it.grupId == GRUP_UTAMA_ID }
    val keadaanDaftar = rememberLazyListState()
    LaunchedEffect(pesanGrup.size) {
        if (pesanGrup.isNotEmpty()) {
            keadaanDaftar.animateScrollToItem(pesanGrup.size - 1)
        }
    }

    fun konteksSkill(anggota: AnggotaApi): String {
        val terpasang = keadaanTerkini.value.skill
            .filter { anggota.id in it.terpasangDi }
        val dasar = "Kamu ${anggota.nama}, anggota grup kantor Bagus di " +
            "aplikasi Kotak Segitiga. Jawab dalam Bahasa Indonesia, " +
            "singkat dan jelas, sebagai dirimu sendiri."
        if (terpasang.isEmpty()) return dasar
        return dasar + "\n\nSkill terpasang untukmu:\n" +
            terpasang.joinToString("\n\n") { "## ${it.nama}\n${it.isi.take(6000)}" }
    }

    fun riwayatUntuk(anggota: AnggotaApi): List<Pair<String, String>> =
        keadaanTerkini.value.pesan
            .filter { it.grupId == GRUP_UTAMA_ID && it.jenis == JenisPesan.TEKS }
            .takeLast(20)
            .map { p ->
                when {
                    p.dariSaya -> "user" to "Bagus: ${p.isi}"
                    p.pengirim == anggota.nama -> "assistant" to p.isi
                    else -> "user" to "${p.pengirim}: ${p.isi}"
                }
            }

    fun kirim() {
        val teks = draf.trim()
        if (teks.isBlank()) return
        draf = ""
        val sekarang = System.currentTimeMillis()
        var k = keadaanTerkini.value.copy(
            pesan = keadaanTerkini.value.pesan + PesanChat(
                id = "p$sekarang", grupId = GRUP_UTAMA_ID, pengirim = "Bagus",
                isi = teks, waktu = sekarang, dariSaya = true
            )
        )
        val disebut = anggotaDisebut(teks, k.anggota)
        val akunGrup = daftarAkun.filter { it.ikutGrup }
        val akunDisebut = akunGrup.filter { akun ->
            teks.contains("@${akun.nama}", ignoreCase = true) ||
                teks.contains(
                    "@${akun.nama.replace(" ", "")}", ignoreCase = true
                )
        }
        val adaMention = disebut.isNotEmpty() || akunDisebut.isNotEmpty()
        val target = if (adaMention) disebut else k.anggota
        val targetAkun = if (adaMention) akunDisebut else akunGrup
        if (target.isEmpty() && targetAkun.isEmpty()) {
            k = k.copy(pesan = k.pesan + PesanChat(
                id = "p${sekarang + 1}", grupId = GRUP_UTAMA_ID,
                pengirim = "Sistem",
                isi = "Belum ada anggota yang bisa menjawab. Tambah " +
                    "anggota API di tab Grup, atau nyalakan Ikut grup " +
                    "pada akun Muse tambahan (protokol langsung).",
                waktu = sekarang + 1, jenis = JenisPesan.SISTEM
            ))
            ubah(k)
            return
        }
        // Penanda jawaban per anggota, diisi mengalir.
        val penanda = target.mapIndexed { i, anggota ->
            PesanChat(
                id = "p${sekarang + 10 + i}", grupId = GRUP_UTAMA_ID,
                pengirim = anggota.nama, isi = "Menulis…",
                waktu = sekarang + 10 + i
            )
        } + targetAkun.mapIndexed { i, akun ->
            PesanChat(
                id = "p${sekarang + 100 + i}", grupId = GRUP_UTAMA_ID,
                pengirim = akun.nama, isi = "Menulis…",
                waktu = sekarang + 100 + i
            )
        }
        k = k.copy(pesan = k.pesan + penanda)
        ubah(k)
        target.forEachIndexed { i, anggota ->
            val idPenanda = penanda[i].id
            scope.launch {
                val hasil = withContext(Dispatchers.IO) {
                    kirimKeAnggotaApi(
                        context, anggota, konteksSkill(anggota),
                        riwayatUntuk(anggota), teks
                    ) { sebagian -> mengalir[idPenanda] = sebagian }
                }
                val isiAkhir = hasil.fold(
                    onSuccess = { it },
                    onFailure = { e -> "⚠ ${e.message ?: "Gagal menjawab."}" }
                )
                mengalir.remove(idPenanda)
                val kini = keadaanTerkini.value
                ubah(kini.copy(pesan = kini.pesan.map { p ->
                    if (p.id == idPenanda) p.copy(isi = isiAkhir) else p
                }))
            }
        }
        targetAkun.forEachIndexed { i, akun ->
            val idPenanda = "p${sekarang + 100 + i}"
            scope.launch {
                val laporan = withContext(Dispatchers.IO) {
                    ujiProtokolMuse(context, akun)
                }
                val isiAkhir = "⚠ Pesan grup belum terkirim ke akun ini. " +
                    "Fondasi protokol langsung teruji sebagai berikut:\n" +
                    laporan + "\nIsi pesan akan dikirim ke percakapan " +
                    "khusus '${judulPercakapanGrup()}' begitu tahap Noise " +
                    "selesai dipindah; pesan grup tidak masuk chat pribadi " +
                    "akun mana pun di aplikasi ini."
                val kini = keadaanTerkini.value
                ubah(kini.copy(pesan = kini.pesan.map { p ->
                    if (p.id == idPenanda) p.copy(isi = isiAkhir) else p
                }))
            }
        }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = Spasi.tepiLayar)) {
        Spacer(Modifier.height(Spasi.grupKecil))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onKembali, modifier = Modifier.size(44.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
            }
            Column(Modifier.weight(1f)) {
                Text(GRUP_UTAMA_NAMA, style = MaterialTheme.typography.titleMedium)
                Text(
                    run {
                        val nama = keadaan.anggota.map { "@${it.nama}" } +
                            daftarAkun.filter { it.ikutGrup }
                                .map { "@${it.nama} (Muse)" }
                        if (nama.isEmpty()) "Belum ada anggota grup"
                        else "Anggota: " + nama.joinToString(", ")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(Spasi.grupKecil))
        LazyColumn(
            state = keadaanDaftar,
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(Spasi.grup)
        ) {
            if (pesanGrup.isEmpty()) {
                item {
                    Text(
                        "Ruang grup kosong. Tulis pesan di bawah: tanpa mention " +
                            "semua anggota API menjawab bersamaan, dengan " +
                            "@Nama hanya anggota itu yang menjawab.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            items(pesanGrup, key = { it.id }) { pesan ->
                when (pesan.jenis) {
                    JenisPesan.POLLING -> {
                        val polling = keadaan.polling.firstOrNull { it.id == pesan.refId }
                        if (polling != null) {
                            KartuPolling(
                                polling = polling,
                                onPilihBagus = { indeks ->
                                    val kini = keadaanTerkini.value
                                    ubah(kini.copy(polling = kini.polling.map { p ->
                                        if (p.id == polling.id)
                                            p.copy(suara = p.suara + ("Bagus" to indeks))
                                        else p
                                    }))
                                },
                                onMintaSuaraAnggota = {
                                    mintaSuaraPolling(
                                        context, scope, keadaanTerkini, polling,
                                        konteksSkill = { konteksSkill(it) }
                                    ) { baru -> ubah(baru) }
                                }
                            )
                        }
                    }
                    JenisPesan.SKILL -> {
                        val skill = keadaan.skill.firstOrNull { it.id == pesan.refId }
                        if (skill != null) {
                            KartuSkillGrup(
                                skill = skill,
                                anggota = keadaan.anggota,
                                onPasang = { anggota ->
                                    val kini = keadaanTerkini.value
                                    ubah(kini.copy(skill = kini.skill.map { s ->
                                        if (s.id == skill.id) s.copy(
                                            terpasangDi = s.terpasangDi + anggota.id
                                        ) else s
                                    }))
                                },
                                onLihat = { skillDilihat = skill }
                            )
                        }
                    }
                    else -> GelembungPesan(
                        pengirim = pesan.pengirim,
                        isi = mengalir[pesan.id] ?: pesan.isi,
                        dariSaya = pesan.dariSaya
                    )
                }
            }
            item { Spacer(Modifier.height(Spasi.grupKecil)) }
        }
        if (keadaan.anggota.isNotEmpty()) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spasi.grupKecil),
                modifier = Modifier.fillMaxWidth()
            ) {
                keadaan.anggota.take(4).forEach { anggota ->
                    FilterChip(
                        selected = draf.contains("@${anggota.nama}", ignoreCase = true),
                        onClick = {
                            if (!draf.contains("@${anggota.nama}", ignoreCase = true)) {
                                draf = "@${anggota.nama} $draf"
                            }
                        },
                        label = { Text("@${anggota.nama}") },
                        modifier = Modifier.heightIn(min = Spasi.sentuhMin)
                    )
                }
            }
            Spacer(Modifier.height(Spasi.grupKecil))
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spasi.grupKecil),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = { tampilPolling = true },
                modifier = Modifier.heightIn(min = Spasi.sentuhMin)
            ) { Text("Polling") }
            OutlinedButton(
                onClick = { tampilSkill = true },
                modifier = Modifier.heightIn(min = Spasi.sentuhMin)
            ) { Text("Skill") }
            OutlinedTextField(
                value = draf,
                onValueChange = { draf = it },
                label = { Text("Tulis pesan ke grup") },
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = { kirim() },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Kirim")
            }
        }
        Spacer(Modifier.height(Spasi.grup))
    }

    if (tampilPolling) {
        DialogPolling(
            onTutup = { tampilPolling = false },
            onBuat = { pertanyaan, pilihan ->
                val sekarang = System.currentTimeMillis()
                val polling = Polling(
                    id = "pol$sekarang", grupId = GRUP_UTAMA_ID,
                    pertanyaan = pertanyaan, pilihan = pilihan
                )
                val kini = keadaanTerkini.value
                ubah(kini.copy(
                    polling = kini.polling + polling,
                    pesan = kini.pesan + PesanChat(
                        id = "p$sekarang", grupId = GRUP_UTAMA_ID,
                        pengirim = "Bagus", isi = "Polling: $pertanyaan",
                        waktu = sekarang, dariSaya = true,
                        jenis = JenisPesan.POLLING, refId = polling.id
                    )
                ))
                tampilPolling = false
            }
        )
    }
    if (tampilSkill) {
        DialogSkill(
            onTutup = { tampilSkill = false },
            onKirim = { nama, isi ->
                val sekarang = System.currentTimeMillis()
                val skill = KartuSkill(
                    id = "sk$sekarang", grupId = GRUP_UTAMA_ID,
                    nama = nama, isi = isi
                )
                val kini = keadaanTerkini.value
                ubah(kini.copy(
                    skill = kini.skill + skill,
                    pesan = kini.pesan + PesanChat(
                        id = "p$sekarang", grupId = GRUP_UTAMA_ID,
                        pengirim = "Bagus", isi = "Kartu skill: $nama",
                        waktu = sekarang, dariSaya = true,
                        jenis = JenisPesan.SKILL, refId = skill.id
                    )
                ))
                tampilSkill = false
            }
        )
    }
    skillDilihat?.let { skill ->
        AlertDialog(
            onDismissRequest = { skillDilihat = null },
            title = { Text(skill.nama) },
            text = {
                LazyColumn(Modifier.heightIn(max = 420.dp)) {
                    item { Text(skill.isi, style = MaterialTheme.typography.bodyMedium) }
                }
            },
            confirmButton = {
                TextButton(onClick = { skillDilihat = null }) { Text("Tutup") }
            }
        )
    }
}

private fun mintaSuaraPolling(
    context: android.content.Context,
    scope: kotlinx.coroutines.CoroutineScope,
    keadaanTerkini: androidx.compose.runtime.MutableState<KeadaanGrup>,
    polling: Polling,
    konteksSkill: (AnggotaApi) -> String,
    onUbah: (KeadaanGrup) -> Unit
) {
    val anggota = keadaanTerkini.value.anggota
    val daftarPilihan = polling.pilihan
        .mapIndexed { i, p -> "${i + 1}. $p" }.joinToString("\n")
    anggota.forEach { a ->
        scope.launch {
            val hasil = withContext(Dispatchers.IO) {
                kirimKeAnggotaApi(
                    context, a, konteksSkill(a), emptyList(),
                    "Polling grup: ${polling.pertanyaan}\nPilihan:\n$daftarPilihan\n" +
                        "Jawab hanya dengan nomor pilihanmu, satu angka saja."
                ) {}
            }
            val nomor = hasil.getOrNull()
                ?.firstOrNull { it.isDigit() }?.digitToIntOrNull()
            if (nomor != null && nomor in 1..polling.pilihan.size) {
                val kini = keadaanTerkini.value
                onUbah(kini.copy(polling = kini.polling.map { p ->
                    if (p.id == polling.id)
                        p.copy(suara = p.suara + (a.nama to (nomor - 1)))
                    else p
                }))
            }
        }
    }
}

@Composable
private fun GelembungPesan(pengirim: String, isi: String, dariSaya: Boolean) {
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = if (dariSaya) Alignment.End else Alignment.Start
    ) {
        Text(
            pengirim,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(2.dp))
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (dariSaya) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceVariant
        ) {
            Text(
                isi, style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(
                    horizontal = Spasi.dalamKartu, vertical = 10.dp
                )
            )
        }
    }
}

@Composable
private fun KartuPolling(
    polling: Polling,
    onPilihBagus: (Int) -> Unit,
    onMintaSuaraAnggota: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(Modifier.padding(Spasi.dalamKartu)) {
            Text(
                "Polling", style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(4.dp))
            Text(polling.pertanyaan, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(Spasi.grupKecil))
            polling.pilihan.forEachIndexed { indeks, pilihan ->
                val pemilih = polling.suara.filterValues { it == indeks }.keys
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spasi.grupKecil)
                ) {
                    OutlinedButton(
                        onClick = { onPilihBagus(indeks) },
                        modifier = Modifier.weight(1f).heightIn(min = Spasi.sentuhMin)
                    ) {
                        Text(
                            "$pilihan — ${polling.jumlah(indeks)} suara " +
                                "(${polling.persen(indeks)}%)"
                        )
                    }
                }
                if (pemilih.isNotEmpty()) {
                    Text(
                        pemilih.joinToString(", "),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(4.dp))
            }
            Text(
                "Ketuk pilihan untuk suara Bagus. Total ${polling.suara.size} suara, " +
                    "tersimpan lokal.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(Spasi.grupKecil))
            Button(
                onClick = onMintaSuaraAnggota,
                modifier = Modifier.heightIn(min = Spasi.sentuhMin)
            ) { Text("Minta suara anggota API") }
        }
    }
}

@Composable
private fun KartuSkillGrup(
    skill: KartuSkill,
    anggota: List<AnggotaApi>,
    onPasang: (AnggotaApi) -> Unit,
    onLihat: () -> Unit
) {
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
            Text(skill.nama, style = MaterialTheme.typography.titleMedium)
            Text(
                skill.isi.take(160) + if (skill.isi.length > 160) "…" else "",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(Spasi.grupKecil))
            if (anggota.isEmpty()) {
                Text(
                    "Belum ada anggota API. Tambah anggota dulu di tab Grup " +
                        "supaya skill bisa dipasang.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            anggota.forEach { a ->
                val terpasang = a.id in skill.terpasangDi
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spasi.grupKecil)
                ) {
                    Text(
                        "${a.nama}: " +
                            if (terpasang) "terpasang" else "belum terpasang",
                        Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(
                        onClick = { onPasang(a) },
                        enabled = !terpasang,
                        modifier = Modifier.heightIn(min = Spasi.sentuhMin)
                    ) { Text(if (terpasang) "Sudah terpasang" else "Pasang") }
                }
                Spacer(Modifier.height(4.dp))
            }
            Text(
                "Skill terpasang ikut konteks anggota itu pada setiap jawaban.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(Spasi.grupKecil))
            OutlinedButton(
                onClick = onLihat,
                modifier = Modifier.heightIn(min = Spasi.sentuhMin)
            ) { Text("Lihat isi") }
        }
    }
}

@Composable
private fun DialogPolling(
    onTutup: () -> Unit,
    onBuat: (String, List<String>) -> Unit
) {
    var pertanyaan by remember { mutableStateOf("") }
    var pilihanTeks by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onTutup,
        title = { Text("Buat polling") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Spasi.grupKecil)) {
                OutlinedTextField(
                    pertanyaan, { pertanyaan = it },
                    label = { Text("Pertanyaan") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    pilihanTeks, { pilihanTeks = it },
                    label = { Text("Pilihan, satu per baris") },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 110.dp)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val pilihan = pilihanTeks.lines().map { it.trim() }
                    .filter { it.isNotBlank() }
                if (pertanyaan.isNotBlank() && pilihan.size >= 2) {
                    onBuat(pertanyaan.trim(), pilihan)
                }
            }) { Text("Kirim polling") }
        },
        dismissButton = {
            TextButton(onClick = onTutup) { Text("Batal") }
        }
    )
}

@Composable
private fun DialogSkill(
    onTutup: () -> Unit,
    onKirim: (String, String) -> Unit
) {
    val context = LocalContext.current
    var nama by remember { mutableStateOf("") }
    var isi by remember { mutableStateOf("") }
    val peluncurBerkas = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()
                    ?.use { it.readText() }
            }.getOrNull()?.let { teks ->
                isi = teks.take(20000)
                if (nama.isBlank()) {
                    nama = uri.lastPathSegment
                        ?.substringAfterLast('/')?.removeSuffix(".md")
                        ?: "skill"
                }
            }
        }
    }
    AlertDialog(
        onDismissRequest = onTutup,
        title = { Text("Kirim kartu skill") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Spasi.grupKecil)) {
                OutlinedButton(
                    onClick = {
                        peluncurBerkas.launch(
                            arrayOf("text/markdown", "text/plain", "*/*")
                        )
                    },
                    modifier = Modifier.heightIn(min = Spasi.sentuhMin)
                ) { Text("Pilih berkas .md dari penyimpanan") }
                OutlinedTextField(
                    nama, { nama = it }, label = { Text("Nama skill") },
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    isi, { isi = it }, label = { Text("Isi skill") },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 140.dp)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (nama.isNotBlank() && isi.isNotBlank()) {
                    onKirim(nama.trim(), isi.trim())
                }
            }) { Text("Kirim ke grup") }
        },
        dismissButton = {
            TextButton(onClick = onTutup) { Text("Batal") }
        }
    )
}
