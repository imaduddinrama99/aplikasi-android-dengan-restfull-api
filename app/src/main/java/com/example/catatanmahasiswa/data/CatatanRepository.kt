package com.example.catatanmahasiswa.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Repository pengelola data catatan & tugas kuliah mahasiswa (Single Source of Truth).
 */
class CatatanRepository {
    // Data awal berupa contoh catatan & tugas kuliah mahasiswa
    private val data = mutableListOf(
        Catatan(
            id = 1,
            judul = "Tugas Project Jetpack Compose",
            mataKuliah = "Pemrograman Mobile",
            isi = "Membuat aplikasi Catatan Mahasiswa modern menggunakan MVI, StateFlow, dan Material 3.",
            tenggatWaktu = "Besok, 23:59 WIB",
            prioritas = Prioritas.TINGGI,
            isSelesai = false
        ),
        Catatan(
            id = 2,
            judul = "Ringkasan Normalisasi Basis Data",
            mataKuliah = "Basis Data",
            isi = "Pelajari konsep 1NF, 2NF, 3NF, dan BCNF untuk persiapan Kuis Minggu Depan.",
            tenggatWaktu = "Jumat, 14:00 WIB",
            prioritas = Prioritas.SEDANG,
            isSelesai = false
        ),
        Catatan(
            id = 3,
            judul = "Laporan Praktikum Neural Network",
            mataKuliah = "Kecerdasan Buatan",
            isi = "Analisis akurasi model Backpropagation dengan dataset MNIST.",
            tenggatWaktu = "Senin Depan, 08:00 WIB",
            prioritas = Prioritas.RENDAH,
            isSelesai = true
        )
    )

    private var idBerikutnya = 4
    private val _catatan = MutableStateFlow<List<Catatan>>(emptyList())
    val catatan: StateFlow<List<Catatan>> = _catatan.asStateFlow()

    /**
     * Memuat data awal catatan secara asinkron.
     */
    suspend fun muatAwal() {
        delay(400)
        _catatan.value = data.toList()
    }

    /**
     * Menambahkan catatan atau tugas baru.
     */
    suspend fun tambah(
        judul: String,
        mataKuliah: String,
        isi: String,
        tenggatWaktu: String,
        prioritas: Prioritas
    ) {
        delay(200)
        data.add(
            0,
            Catatan(
                id = idBerikutnya++,
                judul = judul,
                mataKuliah = mataKuliah,
                isi = isi,
                tenggatWaktu = tenggatWaktu,
                prioritas = prioritas,
                isSelesai = false
            )
        )
        _catatan.value = data.toList()
    }

    /**
     * Mengubah status penyelesaian catatan.
     */
    fun toggleSelesai(id: Int) {
        val index = data.indexOfFirst { it.id == id }
        if (index != -1) {
            val item = data[index]
            data[index] = item.copy(isSelesai = !item.isSelesai)
            _catatan.value = data.toList()
        }
    }

    /**
     * Menghapus catatan berdasarkan ID.
     */
    suspend fun hapus(id: Int) {
        delay(150)
        data.removeAll { it.id == id }
        _catatan.value = data.toList()
    }
}
