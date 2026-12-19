package com.example.catatanmahasiswa.data

import com.example.catatanmahasiswa.network.CatatanApiService
import com.example.catatanmahasiswa.network.RetrofitClient
import com.example.catatanmahasiswa.network.toEntity
import com.example.catatanmahasiswa.network.toRequest
import com.google.gson.JsonParser
import kotlinx.coroutines.flow.Flow
import java.io.IOException

/**
 * CatatanRepository bertindak sebagai sumber data tunggal (Single Source of Truth).
 * Mengelola integrasi data antara RESTful API Supabase (Retrofit), Room Database, dan DataStore.
 */
class CatatanRepository(
    private val mataKuliahDao: MataKuliahDao,
    private val catatanDao: CatatanDao,
    private val pengaturan: PengaturanDataStore,
    private val apiService: CatatanApiService = RetrofitClient.apiService
) {
    val semuaMataKuliah: Flow<List<MataKuliah>> = mataKuliahDao.amatiSemua()
    val semuaCatatanDenganMatkul: Flow<List<CatatanDenganMatkul>> = catatanDao.amatiSemuaDenganMatkul()
    val namaPengguna: Flow<String> = pengaturan.namaPengguna
    val tampilkanIsi: Flow<Boolean> = pengaturan.tampilkanIsi

    /**
     * Melakukan sinkronisasi penuh data dari Supabase API ke Room Database.
     * Urutan: Mata Kuliah terlebih dahulu, kemudian Catatan agar Foreign Key valid.
     */
    suspend fun sinkronisasiPenuh(): Result<Unit> {
        return try {
            // 1. Ambil & simpan Mata Kuliah dari API
            val resMatkul = apiService.getMataKuliah()
            if (!resMatkul.isSuccessful) {
                return Result.failure(Exception(parseErrorMessage(resMatkul.code(), resMatkul.errorBody()?.string())))
            }
            val matkulDtos = resMatkul.body() ?: emptyList()
            val matkulEntities = matkulDtos.map { it.toEntity() }

            if (matkulEntities.isEmpty()) {
                mataKuliahDao.hapusSemua()
            } else {
                mataKuliahDao.sisipkanSemua(matkulEntities)
                mataKuliahDao.hapusKecuali(matkulEntities.map { it.id })
            }

            // 2. Ambil & simpan Catatan dari API
            val resCatatan = apiService.getCatatan()
            if (!resCatatan.isSuccessful) {
                return Result.failure(Exception(parseErrorMessage(resCatatan.code(), resCatatan.errorBody()?.string())))
            }
            val catatanDtos = resCatatan.body() ?: emptyList()
            val catatanEntities = catatanDtos.map { it.toEntity() }

            if (catatanEntities.isEmpty()) {
                catatanDao.hapusSemua()
            } else {
                catatanDao.sisipkanSemua(catatanEntities)
                catatanDao.hapusKecuali(catatanEntities.map { it.id })
            }

            Result.success(Unit)
        } catch (e: IOException) {
            Result.failure(Exception("Gagal terhubung ke server. Periksa koneksi internet."))
        } catch (e: Exception) {
            Result.failure(Exception("Error sinkronisasi: ${e.localizedMessage ?: "Terjadi kesalahan"}"))
        }
    }

    // Ops Mata Kuliah (Tabel 1)
    suspend fun tambahMataKuliah(
        nama: String,
        dosen: String,
        ruangan: String,
        hariJam: String
    ): Result<Unit> {
        return try {
            val req = MataKuliah(namaMatkul = nama, namaDosen = dosen, ruangan = ruangan, hariJam = hariJam).toRequest()
            val response = apiService.tambahMataKuliah(req)
            if (response.isSuccessful) {
                val createdEntity = response.body()?.firstOrNull()?.toEntity()
                if (createdEntity != null) {
                    mataKuliahDao.sisipkan(createdEntity)
                }
                Result.success(Unit)
            } else {
                Result.failure(Exception(parseErrorMessage(response.code(), response.errorBody()?.string())))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Gagal terhubung ke server. Periksa koneksi internet."))
        } catch (e: Exception) {
            Result.failure(Exception("Error: ${e.localizedMessage}"))
        }
    }

    suspend fun hapusMataKuliah(id: Long): Result<Unit> {
        return try {
            val response = apiService.deleteMataKuliah("eq.$id")
            if (response.isSuccessful) {
                mataKuliahDao.hapusById(id)
                Result.success(Unit)
            } else {
                Result.failure(Exception(parseErrorMessage(response.code(), response.errorBody()?.string())))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Gagal terhubung ke server. Periksa koneksi internet."))
        } catch (e: Exception) {
            Result.failure(Exception("Error: ${e.localizedMessage}"))
        }
    }

    // Ops Catatan (Tabel 2)
    suspend fun tambahCatatan(mataKuliahId: Long, judul: String, isi: String): Result<Unit> {
        return try {
            val req = Catatan(mataKuliahId = mataKuliahId, judul = judul, isi = isi).toRequest()
            val response = apiService.tambahCatatan(req)
            if (response.isSuccessful) {
                val createdEntity = response.body()?.firstOrNull()?.toEntity()
                if (createdEntity != null) {
                    catatanDao.sisipkan(createdEntity)
                }
                Result.success(Unit)
            } else {
                Result.failure(Exception(parseErrorMessage(response.code(), response.errorBody()?.string())))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Gagal terhubung ke server. Periksa koneksi internet."))
        } catch (e: Exception) {
            Result.failure(Exception("Error: ${e.localizedMessage}"))
        }
    }

    suspend fun ubahCatatan(catatan: Catatan): Result<Unit> {
        return try {
            val req = catatan.toRequest()
            val response = apiService.updateCatatan("eq.${catatan.id}", req)
            if (response.isSuccessful) {
                val updatedEntity = response.body()?.firstOrNull()?.toEntity() ?: catatan
                catatanDao.perbarui(updatedEntity)
                Result.success(Unit)
            } else {
                Result.failure(Exception(parseErrorMessage(response.code(), response.errorBody()?.string())))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Gagal terhubung ke server. Periksa koneksi internet."))
        } catch (e: Exception) {
            Result.failure(Exception("Error: ${e.localizedMessage}"))
        }
    }

    suspend fun hapusCatatan(id: Long): Result<Unit> {
        return try {
            val response = apiService.deleteCatatan("eq.$id")
            if (response.isSuccessful) {
                catatanDao.hapusById(id)
                Result.success(Unit)
            } else {
                Result.failure(Exception(parseErrorMessage(response.code(), response.errorBody()?.string())))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Gagal terhubung ke server. Periksa koneksi internet."))
        } catch (e: Exception) {
            Result.failure(Exception("Error: ${e.localizedMessage}"))
        }
    }

    // Ops DataStore (Lokal - JANGAN dikirim ke API)
    suspend fun simpanNama(nama: String) {
        pengaturan.simpanNama(nama)
    }

    suspend fun simpanTampilkanIsi(tampilkan: Boolean) {
        pengaturan.simpanTampilkanIsi(tampilkan)
    }

    private fun parseErrorMessage(code: Int, errorBodyString: String? = null): String {
        val serverDetail = if (!errorBodyString.isNullOrBlank()) {
            try {
                val json = JsonParser.parseString(errorBodyString).asJsonObject
                val msg = json.get("message")?.asString ?: json.get("msg")?.asString
                val hint = json.get("hint")?.asString
                listOfNotNull(msg, hint?.let { "Hint: $it" }).joinToString(" - ")
            } catch (_: Exception) {
                errorBodyString.take(100)
            }
        } else null

        val baseMsg = when (code) {
            400 -> "Gagal: Permintaan tidak valid (400)"
            401, 403 -> "Gagal: Akses ditolak / API Key tidak valid ($code)"
            404 -> "Gagal: Data tidak ditemukan (404)"
            500 -> "Gagal: Kesalahan server Supabase (500)"
            else -> "Gagal terhubung ke server ($code)"
        }

        return if (!serverDetail.isNullOrBlank()) {
            "$baseMsg: $serverDetail"
        } else {
            baseMsg
        }
    }
}
