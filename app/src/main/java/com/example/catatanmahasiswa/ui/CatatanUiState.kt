package com.example.catatanmahasiswa.ui

import com.example.catatanmahasiswa.data.Catatan
import com.example.catatanmahasiswa.data.Prioritas

/**
 * State UI lengkap untuk layar Catatan & Tugas Mahasiswa.
 */
data class CatatanUiState(
    val daftar: List<Catatan> = emptyList(),
    val searchQuery: String = "",
    val kategoriDipilih: String = "Semua",
    val judulInput: String = "",
    val mataKuliahInput: String = "",
    val isiInput: String = "",
    val tenggatInput: String = "",
    val prioritasInput: Prioritas = Prioritas.SEDANG,
    val showDialogInput: Boolean = false,
    val sedangMemuat: Boolean = true,
    val pesan: String? = null
) {
    /**
     * Mengembalikan daftar catatan yang disaring berdasarkan query pencarian dan kategori/matkul.
     */
    val daftarTersaring: List<Catatan>
        get() = daftar.filter { item ->
            val matchQuery = item.judul.contains(searchQuery, ignoreCase = true) ||
                    item.mataKuliah.contains(searchQuery, ignoreCase = true) ||
                    item.isi.contains(searchQuery, ignoreCase = true)

            val matchKategori = when (kategoriDipilih) {
                "Semua" -> true
                "Selesai" -> item.isSelesai
                "Belum Selesai" -> !item.isSelesai
                else -> item.mataKuliah.equals(kategoriDipilih, ignoreCase = true)
            }

            matchQuery && matchKategori
        }

    val jumlahAktif: Int get() = daftar.count { !it.isSelesai }
    val jumlahSelesai: Int get() = daftar.count { it.isSelesai }
    val daftarMataKuliah: List<String>
        get() = listOf("Semua", "Belum Selesai", "Selesai") +
                daftar.map { it.mataKuliah }.distinct().filter { it.isNotBlank() }
}
