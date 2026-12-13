package com.example.catatanmahasiswa.data

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

/**
 * Entity Room Tabel 2: catatan
 * Terhubung dengan tabel mata_kuliah via Foreign Key mata_kuliah_id.
 */
@Entity(
    tableName = "catatan",
    foreignKeys = [
        ForeignKey(
            entity = MataKuliah::class,
            parentColumns = ["id"],
            childColumns = ["mata_kuliah_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["mata_kuliah_id"])]
)
data class Catatan(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "mata_kuliah_id")
    val mataKuliahId: Long = 0,
    val judul: String,
    val isi: String,
    @ColumnInfo(name = "dibuat_pada")
    val dibuatPada: Long = System.currentTimeMillis()
)

/**
 * Helper class Relasi Room (1 MataKuliah -> N Catatan).
 */
data class CatatanDenganMatkul(
    @Embedded val catatan: Catatan,
    @Relation(
        parentColumn = "mata_kuliah_id",
        entityColumn = "id"
    )
    val mataKuliah: MataKuliah?
)
