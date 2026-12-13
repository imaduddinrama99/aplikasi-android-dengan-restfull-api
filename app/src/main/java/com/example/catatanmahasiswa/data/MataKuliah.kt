package com.example.catatanmahasiswa.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity Room Tabel 1: mata_kuliah
 * Menyimpan data mata kuliah (nama matkul, nama dosen, ruangan, hari/jam).
 */
@Entity(tableName = "mata_kuliah")
data class MataKuliah(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "nama_matkul")
    val namaMatkul: String,
    @ColumnInfo(name = "nama_dosen")
    val namaDosen: String = "",
    val ruangan: String = "",
    @ColumnInfo(name = "hari_jam")
    val hariJam: String = ""
)
