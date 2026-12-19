package com.example.catatanmahasiswa.network

import com.example.catatanmahasiswa.BuildConfig
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Singleton Retrofit Client terkonfigurasi Interceptor & Auth untuk PostgREST Supabase.
 */
object RetrofitClient {
    private val authInterceptor = Interceptor { chain ->
        val originalRequest = chain.request()
        val apiKey = BuildConfig.SUPABASE_API_KEY.trim().removeSurrounding("\"")

        val builder = originalRequest.newBuilder()
            .header("apikey", apiKey)
            .header("Accept", "application/json")

        // Kirim Authorization: Bearer <apiKey> HANYA jika key diawali eyJ (JWT legacy key/service key)
        // JANGAN kirim Authorization: Bearer untuk key format baru sb_publishable_... (dapat memicu HTTP 401)
        if (apiKey.startsWith("eyJ")) {
            builder.header("Authorization", "Bearer $apiKey")
        }

        chain.proceed(builder.build())
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    val apiService: CatatanApiService by lazy {
        val baseUrl = BuildConfig.SUPABASE_BASE_URL.trim().removeSurrounding("\"")
            .let { if (it.endsWith("/")) it else "$it/" }

        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CatatanApiService::class.java)
    }
}
