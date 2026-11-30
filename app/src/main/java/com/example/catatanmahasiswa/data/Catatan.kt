package com.example.catatanmahasiswa.data

/**
 * Enum yang merepresentasikan tingkat prioritas catatan/tugas kuliah.
 */
enum class Prioritas(val label: String) {
    TINGGI("Tinggi"),
    SEDANG("Sedang"),
    RENDAH("Rendah")
}

/**
 * Data class yang merepresentasikan entitas Catatan atau Tugas Kuliah Mahasiswa.
 *
 * @property id ID unik catatan.
 * @property judul Judul atau nama tugas.
 * @property mataKuliah Nama mata kuliah.
 * @property isi Catatan ringkas atau instruksi tugas.
 * @property tenggatWaktu Waktu pengumpulan atau batas deadline.
 * @property prioritas Tingkat kepentingan tugas (Tinggi, Sedang, Rendah).
 * @property isSelesai Status penyelesaian tugas.
 */
data class Catatan(
    val id: Int,
    val judul: String,
    val mataKuliah: String,
    val isi: String,
    val tenggatWaktu: String = "",
    val prioritas: Prioritas = Prioritas.SEDANG,
    val isSelesai: Boolean = false
)
