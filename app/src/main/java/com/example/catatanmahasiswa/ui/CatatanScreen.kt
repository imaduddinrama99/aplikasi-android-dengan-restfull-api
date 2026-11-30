package com.example.catatanmahasiswa.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.catatanmahasiswa.data.Catatan
import com.example.catatanmahasiswa.data.Prioritas
import com.example.catatanmahasiswa.ui.theme.CatatanMahasiswaTheme
import com.example.catatanmahasiswa.ui.theme.IndigoPrimary
import com.example.catatanmahasiswa.ui.theme.PriorityHighColor
import com.example.catatanmahasiswa.ui.theme.PriorityLowColor
import com.example.catatanmahasiswa.ui.theme.PriorityMediumColor

/**
 * Screen utama Catatan & Tugas Kuliah Mahasiswa.
 */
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
    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onEvent(CatatanEvent.ToggleDialogInput) },
                icon = { Icon(Icons.Default.Add, contentDescription = "Tambah Catatan") },
                text = { Text("Catatan Baru", fontWeight = FontWeight.Bold) },
                containerColor = IndigoPrimary,
                contentColor = Color.White
            )
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                // Header Dashboard Mahasiswa
                HeaderMahasiswa(
                    jumlahAktif = state.jumlahAktif,
                    jumlahSelesai = state.jumlahSelesai
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Search Bar
                PencarianBar(
                    query = state.searchQuery,
                    onQueryChange = { onEvent(CatatanEvent.PencarianBerubah(it)) }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Filter Kategori/Mata Kuliah Chips
                FilterKategoriChips(
                    daftarKategori = state.daftarMataKuliah,
                    kategoriDipilih = state.kategoriDipilih,
                    onKategoriSelect = { onEvent(CatatanEvent.KategoriPilihan(it)) }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Pesan Notifikasi Sukses/Error
                AnimatedVisibility(visible = state.pesan != null) {
                    state.pesan?.let { msg ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(IndigoPrimary.copy(alpha = 0.15f))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = msg,
                                color = IndigoPrimary,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // Konten Utama (Indikator Memuat / Kosong / Daftar Catatan)
                when {
                    state.sedangMemuat -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = IndigoPrimary)
                        }
                    }

                    state.daftarTersaring.isEmpty() -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("🎓", fontSize = 48.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (state.searchQuery.isNotBlank()) "Tidak ada catatan yang sesuai pencarian" else "Belum ada catatan kuliah.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }

                    else -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(
                                items = state.daftarTersaring,
                                key = { it.id }
                            ) { catatan ->
                                CatatanItemCard(
                                    catatan = catatan,
                                    onToggleSelesai = { onEvent(CatatanEvent.ToggleSelesai(catatan.id)) },
                                    onHapus = { onEvent(CatatanEvent.Hapus(catatan.id)) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Dialog Tambah Catatan Baru
        if (state.showDialogInput) {
            DialogTambahCatatan(
                state = state,
                onEvent = onEvent
            )
        }
    }
}

/**
 * Header Dashboard dengan statistik singkat tugas aktif & selesai.
 */
@Composable
private fun HeaderMahasiswa(jumlahAktif: Int, jumlahSelesai: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Catatan & Tugas Mahasiswa 🎓",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Kelola jadwal kuliah, tugas, dan catatan dengan mudah.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatChip(label = "$jumlahAktif Tugas Aktif", color = PriorityHighColor)
                StatChip(label = "$jumlahSelesai Selesai", color = PriorityLowColor)
            }
        }
    }
}

@Composable
private fun StatChip(label: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.2f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            color = color,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/**
 * Search Bar Komposable.
 */
@Composable
private fun PencarianBar(
    query: String,
    onQueryChange: (String) -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text("Cari tugas, matkul, atau catatan...") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari") },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Default.Clear, contentDescription = "Hapus teks")
                }
            }
        },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedBorderColor = IndigoPrimary
        )
    )
}

/**
 * Horizontal Scrollable Filter Chips untuk Kategori / Mata Kuliah.
 */
@Composable
private fun FilterKategoriChips(
    daftarKategori: List<String>,
    kategoriDipilih: String,
    onKategoriSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        daftarKategori.forEach { kat ->
            val isSelected = kat == kategoriDipilih
            FilterChip(
                selected = isSelected,
                onClick = { onKategoriSelect(kat) },
                label = { Text(kat) },
                shape = RoundedCornerShape(50),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = IndigoPrimary,
                    selectedLabelColor = Color.White
                )
            )
        }
    }
}

/**
 * Card Item Catatan / Tugas Kuliah Mahasiswa.
 */
@Composable
private fun CatatanItemCard(
    catatan: Catatan,
    onToggleSelesai: () -> Unit,
    onHapus: () -> Unit
) {
    val priorityColor = when (catatan.prioritas) {
        Prioritas.TINGGI -> PriorityHighColor
        Prioritas.SEDANG -> PriorityMediumColor
        Prioritas.RENDAH -> PriorityLowColor
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (catatan.isSelesai) {
                MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Checkbox(
                checked = catatan.isSelesai,
                onCheckedChange = { onToggleSelesai() },
                colors = CheckboxDefaults.colors(checkedColor = IndigoPrimary)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                // Header Chip: Mata Kuliah & Prioritas
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Badge Mata Kuliah
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(IndigoPrimary.copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "📚 ${catatan.mataKuliah}",
                            color = IndigoPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Badge Prioritas
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(priorityColor.copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = catatan.prioritas.label,
                            color = priorityColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Judul Catatan
                Text(
                    text = catatan.judul,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = if (catatan.isSelesai) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    color = if (catatan.isSelesai) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                // Deskripsi Catatan
                if (catatan.isi.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = catatan.isi,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Tenggat Waktu (Deadline)
                if (catatan.tenggatWaktu.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "🕒 Deadline: ${catatan.tenggatWaktu}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (catatan.prioritas == Prioritas.TINGGI && !catatan.isSelesai) PriorityHighColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            IconButton(onClick = onHapus) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Hapus",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
        }
    }
}

/**
 * Dialog Input untuk menambah catatan baru.
 */
@Composable
private fun DialogTambahCatatan(
    state: CatatanUiState,
    onEvent: (CatatanEvent) -> Unit
) {
    AlertDialog(
        onDismissRequest = { onEvent(CatatanEvent.ToggleDialogInput) },
        title = {
            Text(
                text = "Tambah Catatan / Tugas",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Input Judul
                OutlinedTextField(
                    value = state.judulInput,
                    onValueChange = { onEvent(CatatanEvent.JudulBerubah(it)) },
                    label = { Text("Nama Tugas / Judul *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Input Mata Kuliah
                OutlinedTextField(
                    value = state.mataKuliahInput,
                    onValueChange = { onEvent(CatatanEvent.MataKuliahBerubah(it)) },
                    label = { Text("Mata Kuliah (misal: Pemrograman Mobile)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Input Deskripsi
                OutlinedTextField(
                    value = state.isiInput,
                    onValueChange = { onEvent(CatatanEvent.IsiBerubah(it)) },
                    label = { Text("Deskripsi / Catatan Tambahan") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )

                // Input Tenggat Waktu
                OutlinedTextField(
                    value = state.tenggatInput,
                    onValueChange = { onEvent(CatatanEvent.TenggatBerubah(it)) },
                    label = { Text("Tenggat Waktu (misal: Besok 23:59)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Selector Prioritas
                Text(
                    text = "Prioritas Tugas:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Prioritas.entries.forEach { prio ->
                        val isSelected = state.prioritasInput == prio
                        val color = when (prio) {
                            Prioritas.TINGGI -> PriorityHighColor
                            Prioritas.SEDANG -> PriorityMediumColor
                            Prioritas.RENDAH -> PriorityLowColor
                        }

                        Button(
                            onClick = { onEvent(CatatanEvent.PrioritasBerubah(prio)) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) color else color.copy(alpha = 0.15f),
                                contentColor = if (isSelected) Color.White else color
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(prio.label, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onEvent(CatatanEvent.Simpan) },
                colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary)
            ) {
                Text("Simpan Catatan", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = { onEvent(CatatanEvent.ToggleDialogInput) }) {
                Text("Batal")
            }
        }
    )
}

/**
 * Preview UI Catatan Mahasiswa Modern.
 */
@Preview(showBackground = true, backgroundColor = 0xFF0B0F19, name = "Catatan Mahasiswa Preview")
@Composable
private fun CatatanMahasiswaPreview() {
    CatatanMahasiswaTheme {
        CatatanContent(
            state = CatatanUiState(
                sedangMemuat = false,
                daftar = listOf(
                    Catatan(
                        id = 1,
                        judul = "Tugas Project Jetpack Compose",
                        mataKuliah = "Pemrograman Mobile",
                        isi = "Membuat aplikasi Catatan Mahasiswa modern menggunakan MVI & Material 3.",
                        tenggatWaktu = "Besok, 23:59 WIB",
                        prioritas = Prioritas.TINGGI,
                        isSelesai = false
                    ),
                    Catatan(
                        id = 2,
                        judul = "Ringkasan Normalisasi Basis Data",
                        mataKuliah = "Basis Data",
                        isi = "Pelajari konsep 1NF, 2NF, 3NF, dan BCNF.",
                        tenggatWaktu = "Jumat, 14:00 WIB",
                        prioritas = Prioritas.SEDANG,
                        isSelesai = false
                    )
                )
            ),
            onEvent = {}
        )
    }
}
