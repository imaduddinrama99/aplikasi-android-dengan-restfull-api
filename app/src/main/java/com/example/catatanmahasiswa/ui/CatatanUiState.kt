package com.example.catatanmahasiswa.ui

import com.example.catatanmahasiswa.data.CatatanDenganMatkul
import com.example.catatanmahasiswa.data.MataKuliah

/**
 * State UI untuk 2 Tabel Room Database (MataKuliah & Catatan) dan DataStore.
 */
data class CatatanUiState(
    val tabAktif: Int = 0, // 0 = Catatan, 1 = Mata Kuliah, 2 = Pengaturan
    val daftarCatatan: List<CatatanDenganMatkul> = emptyList(),
    val daftarMataKuliah: List<MataKuliah> = emptyList(),

    // Input Form Catatan (Tabel 2)
    val matkulIdInput: Long = 0L,
    val judulCatatanInput: String = "",
    val isiCatatanInput: String = "",
    val catatanDiedit: CatatanDenganMatkul? = null,

    // Input Form Mata Kuliah (Tabel 1)
    val namaMatkulInput: String = "",
    val dosenInput: String = "",
    val ruanganInput: String = "",
    val hariJamInput: String = "",

    // Input DataStore
    val namaMahasiswaInput: String = "",
    val namaMahasiswaTersimpan: String = "",
    val tampilkanIsi: Boolean = true,

    val sedangMemuat: Boolean = true,
    val pesan: String? = null
) {
    val sedangMengeditCatatan: Boolean get() = catatanDiedit != null
}
