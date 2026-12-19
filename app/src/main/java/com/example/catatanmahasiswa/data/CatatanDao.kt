package com.example.catatanmahasiswa.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) untuk Tabel 2: catatan
 */
@Dao
interface CatatanDao {
    @Transaction
    @Query("SELECT * FROM catatan ORDER BY dibuat_pada DESC")
    fun amatiSemuaDenganMatkul(): Flow<List<CatatanDenganMatkul>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun sisipkan(catatan: Catatan): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun sisipkanSemua(list: List<Catatan>)

    @Update
    suspend fun perbarui(catatan: Catatan)

    @Delete
    suspend fun hapus(catatan: Catatan)

    @Query("DELETE FROM catatan WHERE id = :id")
    suspend fun hapusById(id: Long)

    @Query("DELETE FROM catatan WHERE id NOT IN (:ids)")
    suspend fun hapusKecuali(ids: List<Long>)

    @Query("DELETE FROM catatan")
    suspend fun hapusSemua()
}
