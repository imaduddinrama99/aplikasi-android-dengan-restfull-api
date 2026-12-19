package com.example.catatanmahasiswa.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.catatanmahasiswa.data.Catatan
import com.example.catatanmahasiswa.data.CatatanDenganMatkul
import com.example.catatanmahasiswa.data.MataKuliah
import com.example.catatanmahasiswa.ui.theme.CatatanMahasiswaTheme
import com.example.catatanmahasiswa.ui.theme.IndigoPrimary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CatatanScreen(viewModel: CatatanViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CatatanContent(state = state, onEvent = viewModel::onEvent)
}

@Composable
fun CatatanContent(
    state: CatatanUiState,
    onEvent: (CatatanEvent) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Utama + Tombol Sinkron
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val namaSapaan = if (state.namaMahasiswaTersimpan.isNotBlank()) state.namaMahasiswaTersimpan else "Mahasiswa"
                Text(
                    text = "Catatan Kuliah - $namaSapaan",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = { onEvent(CatatanEvent.SinkronApi) },
                    enabled = !state.sedangMemuat
                ) {
                    Text("Sinkron", fontWeight = FontWeight.Bold)
                }
            }

            // Tab Navigation (3 Tab)
            val tabs = listOf("Catatan", "Mata Kuliah", "Pengaturan")
            TabRow(selectedTabIndex = state.tabAktif) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = state.tabAktif == index,
                        onClick = { onEvent(CatatanEvent.GantiTab(index)) },
                        text = { Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp) }
                    )
                }
            }

            // Pesan Notifikasi / Feedback
            state.pesan?.let { msg ->
                val gagal = msg.contains("kosong", ignoreCase = true) ||
                        msg.contains("pilih", ignoreCase = true) ||
                        msg.contains("gagal", ignoreCase = true) ||
                        msg.contains("error", ignoreCase = true) ||
                        msg.contains("koneksi", ignoreCase = true) ||
                        msg.contains("timeout", ignoreCase = true)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (gagal) MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                            else IndigoPrimary.copy(alpha = 0.15f)
                        )
                        .padding(12.dp)
                ) {
                    Text(
                        text = msg,
                        color = if (gagal) MaterialTheme.colorScheme.error else IndigoPrimary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Konten Sesuai Tab Yang Dipilih
            when (state.tabAktif) {
                0 -> TabCatatan(state = state, onEvent = onEvent)
                1 -> TabMataKuliah(state = state, onEvent = onEvent)
                2 -> TabPengaturan(state = state, onEvent = onEvent)
            }
        }
    }
}

/**
 * Tab 0: Manajemen Catatan (Tabel 2 - catatan)
 */
@Composable
private fun TabCatatan(
    state: CatatanUiState,
    onEvent: (CatatanEvent) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = if (state.sedangMengeditCatatan) "Edit Catatan" else "+ Tambah Catatan Baru",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )

        if (state.daftarMataKuliah.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Belum Ada Mata Kuliah", fontWeight = FontWeight.Bold)
                    Text("Silakan tambahkan Mata Kuliah terlebih dahulu di Tab 'Mata Kuliah'.", fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(onClick = { onEvent(CatatanEvent.GantiTab(1)) }) {
                        Text("Buka Tab Mata Kuliah")
                    }
                }
            }
        } else {
            // Dropdown Selector Mata Kuliah
            var expanded by remember { mutableStateOf(false) }
            val matkulTerpilih = state.daftarMataKuliah.find { it.id == state.matkulIdInput }

            Box {
                OutlinedTextField(
                    value = matkulTerpilih?.namaMatkul ?: "Pilih Mata Kuliah...",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Mata Kuliah *") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = false,
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        disabledTextColor = MaterialTheme.colorScheme.onSurface,
                        disabledBorderColor = MaterialTheme.colorScheme.outline,
                        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { expanded = true }
                )
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    state.daftarMataKuliah.forEach { mk ->
                        DropdownMenuItem(
                            text = { Text("${mk.namaMatkul} (${mk.namaDosen})") },
                            onClick = {
                                onEvent(CatatanEvent.MataKuliahDipilih(mk.id))
                                expanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = state.judulCatatanInput,
                onValueChange = { onEvent(CatatanEvent.JudulCatatanBerubah(it)) },
                label = { Text("Judul Catatan *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = state.isiCatatanInput,
                onValueChange = { onEvent(CatatanEvent.IsiCatatanBerubah(it)) },
                label = { Text("Isi Catatan") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onEvent(CatatanEvent.SimpanCatatan) },
                    modifier = Modifier.weight(1f),
                    enabled = !state.sedangMemuat
                ) {
                    Text(if (state.sedangMengeditCatatan) "Perbarui Catatan" else "Simpan Catatan", fontWeight = FontWeight.Bold)
                }
                if (state.sedangMengeditCatatan) {
                    TextButton(
                        onClick = { onEvent(CatatanEvent.BatalUbahCatatan) },
                        enabled = !state.sedangMemuat
                    ) {
                        Text("Batal")
                    }
                }
            }
        }

        HorizontalDivider()

        Text(
            text = "Daftar Catatan (${state.daftarCatatan.size})",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )

        when {
            state.sedangMemuat -> CircularProgressIndicator()
            state.daftarCatatan.isEmpty() -> Text(
                text = "Belum ada catatan kuliah tersimpan.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            else -> state.daftarCatatan.forEach { item ->
                KartuCatatanItem(
                    item = item,
                    tampilkanIsi = state.tampilkanIsi,
                    onEvent = onEvent
                )
            }
        }
    }
}

/**
 * Tab 1: Manajemen Mata Kuliah (Tabel 1 - mata_kuliah)
 */
@Composable
private fun TabMataKuliah(
    state: CatatanUiState,
    onEvent: (CatatanEvent) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("+ Tambah Mata Kuliah Baru", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))

        OutlinedTextField(
            value = state.namaMatkulInput,
            onValueChange = { onEvent(CatatanEvent.NamaMatkulBerubah(it)) },
            label = { Text("Nama Mata Kuliah * (misal: Pemrograman Mobile)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = state.dosenInput,
            onValueChange = { onEvent(CatatanEvent.DosenBerubah(it)) },
            label = { Text("Nama Dosen Pengampu") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = state.ruanganInput,
                onValueChange = { onEvent(CatatanEvent.RuanganBerubah(it)) },
                label = { Text("Ruangan (misal: Lab 3)") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            OutlinedTextField(
                value = state.hariJamInput,
                onValueChange = { onEvent(CatatanEvent.HariJamBerubah(it)) },
                label = { Text("Jadwal (misal: Senin 08:00)") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }

        Button(
            onClick = { onEvent(CatatanEvent.SimpanMataKuliah) },
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.sedangMemuat
        ) {
            Text("Simpan Mata Kuliah (Tabel 1)", fontWeight = FontWeight.Bold)
        }

        HorizontalDivider()

        Text(
            text = "Daftar Mata Kuliah (${state.daftarMataKuliah.size})",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )

        when {
            state.sedangMemuat -> CircularProgressIndicator()
            state.daftarMataKuliah.isEmpty() -> Text("Belum ada mata kuliah tersimpan.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            else -> state.daftarMataKuliah.forEach { mk ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(mk.namaMatkul, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            if (mk.namaDosen.isNotBlank()) Text("Dosen: ${mk.namaDosen}", fontSize = 13.sp)
                            val infoLokasi = listOfNotNull(
                                mk.ruangan.ifBlank { null },
                                mk.hariJam.ifBlank { null }
                            ).joinToString("  •  ")
                            if (infoLokasi.isNotBlank()) {
                                Text(infoLokasi, fontSize = 12.sp, color = IndigoPrimary)
                            }
                        }
                        TextButton(
                            onClick = { onEvent(CatatanEvent.HapusMataKuliah(mk.id)) },
                            enabled = !state.sedangMemuat
                        ) {
                            Text("Hapus", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Tab 2: Pengaturan Preferensi DataStore
 */
@Composable
private fun TabPengaturan(
    state: CatatanUiState,
    onEvent: (CatatanEvent) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Pengaturan DataStore", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))

            val nama = state.namaMahasiswaTersimpan.ifBlank { "Belum diatur" }
            Text("Nama Mahasiswa Tersimpan: $nama", fontWeight = FontWeight.SemiBold)

            OutlinedTextField(
                value = state.namaMahasiswaInput,
                onValueChange = { onEvent(CatatanEvent.NamaMahasiswaBerubah(it)) },
                label = { Text("Nama Mahasiswa") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Button(
                onClick = { onEvent(CatatanEvent.SimpanNamaMahasiswa) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Simpan Nama di DataStore", fontWeight = FontWeight.Bold)
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Tampilkan isi catatan di daftar", modifier = Modifier.weight(1f))
                Switch(
                    checked = state.tampilkanIsi,
                    onCheckedChange = { onEvent(CatatanEvent.TampilkanIsiBerubah(it)) }
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "ℹ️ Catatan: Nama Mahasiswa dan saklar tampilan disimpan di DataStore, sedangkan Mata Kuliah & Catatan disimpan di Room Database dan disinkronkan ke Supabase RESTful API.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Kartu Item Catatan
 */
@Composable
private fun KartuCatatanItem(
    item: CatatanDenganMatkul,
    tampilkanIsi: Boolean,
    onEvent: (CatatanEvent) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Header Matkul Tag
            item.mataKuliah?.let { mk ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(IndigoPrimary.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = mk.namaMatkul + if (mk.namaDosen.isNotBlank()) " (${mk.namaDosen})" else "",
                        color = IndigoPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
            }

            Text(item.catatan.judul, fontWeight = FontWeight.Bold, fontSize = 16.sp)

            Text(
                formatWaktu(item.catatan.dibuatPada),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (tampilkanIsi && item.catatan.isi.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(item.catatan.isi, style = MaterialTheme.typography.bodyMedium)
            }

            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                TextButton(onClick = { onEvent(CatatanEvent.MulaiUbahCatatan(item)) }) {
                    Text("Ubah")
                }
                Spacer(modifier = Modifier.width(4.dp))
                TextButton(onClick = { onEvent(CatatanEvent.HapusCatatan(item.catatan.id)) }) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

private fun formatWaktu(epochMillis: Long): String {
    val pemformat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
    return pemformat.format(Date(epochMillis))
}

// =====================================================================
// PREVIEW
// =====================================================================

private val contohMatkul = listOf(
    MataKuliah(id = 1, namaMatkul = "Pemrograman Mobile", namaDosen = "Pak Fauzan", ruangan = "Lab 3", hariJam = "Senin 08:00"),
    MataKuliah(id = 2, namaMatkul = "Basis Data", namaDosen = "Bu Ika", ruangan = "R. 204", hariJam = "Selasa 10:00"),
    MataKuliah(id = 3, namaMatkul = "Kecerdasan Buatan", namaDosen = "Bu Ade", ruangan = "305", hariJam = "07:50")
)

private val contohCatatan = listOf(
    CatatanDenganMatkul(
        catatan = Catatan(
            id = 1,
            mataKuliahId = 1,
            judul = "Room dengan 2 tabel",
            isi = "Membuat entity mata_kuliah dan catatan, lalu DAO dan Database.",
            dibuatPada = 1_764_000_000_000
        ),
        mataKuliah = contohMatkul[0]
    ),
    CatatanDenganMatkul(
        catatan = Catatan(
            id = 2,
            mataKuliahId = 2,
            judul = "Normalisasi 1NF sampai BCNF",
            isi = "Persiapan kuis minggu depan.",
            dibuatPada = 1_764_100_000_000
        ),
        mataKuliah = contohMatkul[1]
    ),
    CatatanDenganMatkul(
        catatan = Catatan(
            id = 3,
            mataKuliahId = 3,
            judul = "Catatan tanpa isi",
            isi = "",
            dibuatPada = 1_764_200_000_000
        ),
        mataKuliah = contohMatkul[2]
    )
)

private fun stateContoh() = CatatanUiState(
    sedangMemuat = false,
    namaMahasiswaTersimpan = "Imaduddin",
    namaMahasiswaInput = "Imaduddin",
    daftarMataKuliah = contohMatkul,
    daftarCatatan = contohCatatan,
    matkulIdInput = 1L
)

@Composable
private fun Pratinjau(state: CatatanUiState) {
    CatatanMahasiswaTheme {
        CatatanContent(state = state, onEvent = {})
    }
}

@Preview(name = "1 Catatan", showBackground = true, widthDp = 360, heightDp = 780)
@Composable
fun PreviewCatatanAdaData() = Pratinjau(stateContoh())

@Preview(name = "2 Mata Kuliah", showBackground = true, widthDp = 360, heightDp = 780)
@Composable
fun PreviewMataKuliah() =
    Pratinjau(stateContoh().copy(tabAktif = 1))

@Preview(name = "3 Pengaturan", showBackground = true, widthDp = 360, heightDp = 780)
@Composable
fun PreviewPengaturan() =
    Pratinjau(stateContoh().copy(tabAktif = 2))
