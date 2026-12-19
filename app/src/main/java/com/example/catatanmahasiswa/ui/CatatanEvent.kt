package com.example.catatanmahasiswa.ui

import com.example.catatanmahasiswa.data.CatatanDenganMatkul

/**
 * Event MVI untuk antarmuka Catatan Mahasiswa 2 Tabel + DataStore + Rest API Supabase.
 */
sealed interface CatatanEvent {
    // Sync API Event
    data object SinkronApi : CatatanEvent

    // Tab Navigation
    data class GantiTab(val index: Int) : CatatanEvent

    // Form Catatan (Tabel 2)
    data class JudulCatatanBerubah(val nilai: String) : CatatanEvent
    data class IsiCatatanBerubah(val nilai: String) : CatatanEvent
    data class MataKuliahDipilih(val id: Long) : CatatanEvent
    data object SimpanCatatan : CatatanEvent
    data class MulaiUbahCatatan(val item: CatatanDenganMatkul) : CatatanEvent
    data object BatalUbahCatatan : CatatanEvent
    data class HapusCatatan(val id: Long) : CatatanEvent

    // Form Mata Kuliah (Tabel 1)
    data class NamaMatkulBerubah(val nilai: String) : CatatanEvent
    data class DosenBerubah(val nilai: String) : CatatanEvent
    data class RuanganBerubah(val nilai: String) : CatatanEvent
    data class HariJamBerubah(val nilai: String) : CatatanEvent
    data object SimpanMataKuliah : CatatanEvent
    data class HapusMataKuliah(val id: Long) : CatatanEvent

    // DataStore
    data class NamaMahasiswaBerubah(val nilai: String) : CatatanEvent
    data object SimpanNamaMahasiswa : CatatanEvent
    data class TampilkanIsiBerubah(val nilai: Boolean) : CatatanEvent
}
