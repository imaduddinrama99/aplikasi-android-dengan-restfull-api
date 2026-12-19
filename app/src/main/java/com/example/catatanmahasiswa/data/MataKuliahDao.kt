package com.example.catatanmahasiswa.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) untuk Tabel 1: mata_kuliah
 */
@Dao
interface MataKuliahDao {
    @Query("SELECT * FROM mata_kuliah ORDER BY nama_matkul ASC")
    fun amatiSemua(): Flow<List<MataKuliah>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun sisipkan(mataKuliah: MataKuliah): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun sisipkanSemua(list: List<MataKuliah>)

    @Update
    suspend fun perbarui(mataKuliah: MataKuliah)

    @Delete
    suspend fun hapus(mataKuliah: MataKuliah)

    @Query("DELETE FROM mata_kuliah WHERE id = :id")
    suspend fun hapusById(id: Long)

    @Query("DELETE FROM mata_kuliah WHERE id NOT IN (:ids)")
    suspend fun hapusKecuali(ids: List<Long>)

    @Query("DELETE FROM mata_kuliah")
    suspend fun hapusSemua()
}
