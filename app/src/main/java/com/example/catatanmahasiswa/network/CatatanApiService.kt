package com.example.catatanmahasiswa.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * Interface Retrofit Service untuk endpoint PostgREST Supabase RESTful API.
 */
interface CatatanApiService {
    // Endpoints Mata Kuliah
    @GET("mata_kuliah?select=*&order=id.asc")
    suspend fun getMataKuliah(): Response<List<MataKuliahDto>>

    @Headers("Prefer: return=representation")
    @POST("mata_kuliah")
    suspend fun tambahMataKuliah(
        @Body request: MataKuliahRequest
    ): Response<List<MataKuliahDto>>

    @Headers("Prefer: return=representation")
    @PATCH("mata_kuliah")
    suspend fun updateMataKuliah(
        @Query("id") idFilter: String,
        @Body request: MataKuliahRequest
    ): Response<List<MataKuliahDto>>

    @DELETE("mata_kuliah")
    suspend fun deleteMataKuliah(
        @Query("id") idFilter: String
    ): Response<Unit>

    // Endpoints Catatan
    @GET("catatan?select=*&order=dibuat_pada.desc")
    suspend fun getCatatan(): Response<List<CatatanDto>>

    @Headers("Prefer: return=representation")
    @POST("catatan")
    suspend fun tambahCatatan(
        @Body request: CatatanRequest
    ): Response<List<CatatanDto>>

    @Headers("Prefer: return=representation")
    @PATCH("catatan")
    suspend fun updateCatatan(
        @Query("id") idFilter: String,
        @Body request: CatatanRequest
    ): Response<List<CatatanDto>>

    @DELETE("catatan")
    suspend fun deleteCatatan(
        @Query("id") idFilter: String
    ): Response<Unit>
}
