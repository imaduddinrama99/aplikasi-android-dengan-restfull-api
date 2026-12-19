package com.example.catatanmahasiswa.network

import com.example.catatanmahasiswa.data.Catatan
import com.example.catatanmahasiswa.data.MataKuliah
import com.google.gson.annotations.SerializedName

/**
 * DTO dan Request Data Classes untuk integrasi RESTful API PostgREST Supabase.
 */
data class MataKuliahDto(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("nama_matkul") val namaMatkul: String,
    @SerializedName("nama_dosen") val namaDosen: String = "",
    @SerializedName("ruangan") val ruangan: String = "",
    @SerializedName("hari_jam") val hariJam: String = ""
)

data class MataKuliahRequest(
    @SerializedName("nama_matkul") val namaMatkul: String,
    @SerializedName("nama_dosen") val namaDosen: String = "",
    @SerializedName("ruangan") val ruangan: String = "",
    @SerializedName("hari_jam") val hariJam: String = ""
)

data class CatatanDto(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("mata_kuliah_id") val mataKuliahId: Long,
    @SerializedName("judul") val judul: String,
    @SerializedName("isi") val isi: String = "",
    @SerializedName("dibuat_pada") val dibuatPada: Long
)

data class CatatanRequest(
    @SerializedName("mata_kuliah_id") val mataKuliahId: Long,
    @SerializedName("judul") val judul: String,
    @SerializedName("isi") val isi: String = "",
    @SerializedName("dibuat_pada") val dibuatPada: Long
)

// Mapping Functions
fun MataKuliahDto.toEntity(): MataKuliah {
    return MataKuliah(
        id = id ?: 0L,
        namaMatkul = namaMatkul,
        namaDosen = namaDosen,
        ruangan = ruangan,
        hariJam = hariJam
    )
}

fun MataKuliah.toRequest(): MataKuliahRequest {
    return MataKuliahRequest(
        namaMatkul = namaMatkul,
        namaDosen = namaDosen,
        ruangan = ruangan,
        hariJam = hariJam
    )
}

fun CatatanDto.toEntity(): Catatan {
    return Catatan(
        id = id ?: 0L,
        mataKuliahId = mataKuliahId,
        judul = judul,
        isi = isi,
        dibuatPada = dibuatPada
    )
}

fun Catatan.toRequest(): CatatanRequest {
    return CatatanRequest(
        mataKuliahId = mataKuliahId,
        judul = judul,
        isi = isi,
        dibuatPada = dibuatPada
    )
}
