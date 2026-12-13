package com.example.catatanmahasiswa.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Room Database dengan 2 Tabel:
 * 1. mata_kuliah (MataKuliah::class)
 * 2. catatan (Catatan::class)
 */
@Database(
    entities = [MataKuliah::class, Catatan::class],
    version = 2,
    exportSchema = false
)
abstract class CatatanDatabase : RoomDatabase() {
    abstract fun mataKuliahDao(): MataKuliahDao
    abstract fun catatanDao(): CatatanDao

    companion object {
        @Volatile
        private var INSTANCE: CatatanDatabase? = null

        fun getInstance(context: Context): CatatanDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CatatanDatabase::class.java,
                    "catatan_kuliah_v2.db"
                )
                    .fallbackToDestructiveMigration()
                    .build().also { INSTANCE = it }
            }
        }
    }
}
