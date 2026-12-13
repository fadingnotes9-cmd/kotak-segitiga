package id.bagus.kotaksegitiga.ui.layar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.bagus.kotaksegitiga.data.DataContoh
import id.bagus.kotaksegitiga.ui.komponen.CatatanContoh
import id.bagus.kotaksegitiga.ui.komponen.JudulBagian
import id.bagus.kotaksegitiga.ui.komponen.KartuAkun
import id.bagus.kotaksegitiga.ui.tema.Spasi

@Composable
fun LayarAkun() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Spasi.tepiLayar),
        verticalArrangement = Arrangement.spacedBy(Spasi.grup)
    ) {
        item { Spacer(Modifier.height(Spasi.grupKecil)) }
        item { JudulBagian("Akun") }
        items(DataContoh.akun) { akun -> KartuAkun(akun) }
        item { CatatanContoh() }
        item { Spacer(Modifier.height(Spasi.bagian)) }
    }
}

@Composable
fun LayarGrup() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Spasi.tepiLayar),
        verticalArrangement = Arrangement.spacedBy(Spasi.grup)
    ) {
        item { Spacer(Modifier.height(Spasi.grupKecil)) }
        item { JudulBagian("Ruang Grup") }
        items(DataContoh.grup) { grup ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(modifier = Modifier.padding(Spasi.dalamKartu)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            grup.nama,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )
                        if (grup.belumDibaca > 0) {
                            Badge { Text("${grup.belumDibaca}") }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Mandor: ${grup.mandor}  •  ${grup.anggota.joinToString(", ")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(Spasi.grupKecil))
                    Text(grup.pesanTerakhir, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
        item {
            // Contoh kartu skill di grup (tahap 4: pasang nyata + pemindaian)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(Spasi.dalamKartu)) {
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
                        Button(onClick = {}) { Text("Pasang") }
                        OutlinedButton(onClick = {}) { Text("Lihat isi") }
                    }
                }
            }
        }
        item { CatatanContoh() }
        item { Spacer(Modifier.height(Spasi.bagian)) }
    }
}

@Composable
fun LayarProyek() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Spasi.tepiLayar),
        verticalArrangement = Arrangement.spacedBy(Spasi.grup)
    ) {
        item { Spacer(Modifier.height(Spasi.grupKecil)) }
        item { JudulBagian("Ruang Proyek") }
        items(DataContoh.proyek) { proyek ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(modifier = Modifier.padding(Spasi.dalamKartu)) {
                    Text(proyek.nama, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(proyek.status, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        "${proyek.stok}  •  ${proyek.jadwalBerikutnya}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        item { JudulBagian("Papan Slot") }
        items(DataContoh.slot) { slot ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(slot.jam, style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(end = Spasi.grup))
                Column(modifier = Modifier.weight(1f)) {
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
fun LayarVonis() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Spasi.tepiLayar),
        verticalArrangement = Arrangement.spacedBy(Spasi.grup)
    ) {
        item { Spacer(Modifier.height(Spasi.grupKecil)) }
        item { JudulBagian("Menunggu Keputusan Bagus") }
        items(DataContoh.antrean) { item ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(modifier = Modifier.padding(Spasi.dalamKartu)) {
                    Text(item.jenis.label, style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(4.dp))
                    Text(item.judul, style = MaterialTheme.typography.titleMedium)
                    Text(
                        item.keterangan,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(Spasi.grup))
                    Row(horizontalArrangement = Arrangement.spacedBy(Spasi.grupKecil)) {
                        Button(onClick = {}) { Text("Cocok") }
                        OutlinedButton(onClick = {}) { Text("Ulangi") }
                    }
                }
            }
        }
        item { CatatanContoh() }
        item { Spacer(Modifier.height(Spasi.bagian)) }
    }
}
