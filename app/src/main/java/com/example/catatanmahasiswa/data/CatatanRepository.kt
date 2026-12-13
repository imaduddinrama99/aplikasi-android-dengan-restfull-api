package com.example.catatanmahasiswa.data

import kotlinx.coroutines.flow.Flow

/**
 * CatatanRepository bertindak sebagai sumber data tunggal (Single Source of Truth).
 * Mengelola data Room (Tabel 1: MataKuliah & Tabel 2: Catatan) dan DataStore (Preferensi).
 */
class CatatanRepository(
    private val mataKuliahDao: MataKuliahDao,
    private val catatanDao: CatatanDao,
    private val pengaturan: PengaturanDataStore
) {
    val semuaMataKuliah: Flow<List<MataKuliah>> = mataKuliahDao.amatiSemua()
    val semuaCatatanDenganMatkul: Flow<List<CatatanDenganMatkul>> = catatanDao.amatiSemuaDenganMatkul()
    val namaPengguna: Flow<String> = pengaturan.namaPengguna
    val tampilkanIsi: Flow<Boolean> = pengaturan.tampilkanIsi

    // Ops Mata Kuliah (Tabel 1)
    suspend fun tambahMataKuliah(nama: String, dosen: String, ruangan: String, hariJam: String) {
        mataKuliahDao.sisipkan(
            MataKuliah(
                namaMatkul = nama,
                namaDosen = dosen,
                ruangan = ruangan,
                hariJam = hariJam
            )
        )
    }

    suspend fun hapusMataKuliah(id: Long) {
        mataKuliahDao.hapusById(id)
    }

    // Ops Catatan (Tabel 2)
    suspend fun tambahCatatan(mataKuliahId: Long, judul: String, isi: String) {
        catatanDao.sisipkan(
            Catatan(
                mataKuliahId = mataKuliahId,
                judul = judul,
                isi = isi
            )
        )
    }

    suspend fun ubahCatatan(catatan: Catatan) {
        catatanDao.perbarui(catatan)
    }

    suspend fun hapusCatatan(id: Long) {
        catatanDao.hapusById(id)
    }

    // Ops DataStore
    suspend fun simpanNama(nama: String) {
        pengaturan.simpanNama(nama)
    }

    suspend fun simpanTampilkanIsi(tampilkan: Boolean) {
        pengaturan.simpanTampilkanIsi(tampilkan)
    }
}
