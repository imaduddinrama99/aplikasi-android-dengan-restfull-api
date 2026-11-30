package com.example.catatanmahasiswa.ui

import com.example.catatanmahasiswa.data.Prioritas

/**
 * Sealed interface untuk seluruh event interaksi pengguna pada layar Catatan Mahasiswa.
 */
sealed interface CatatanEvent {
    data class JudulBerubah(val nilai: String) : CatatanEvent
    data class MataKuliahBerubah(val nilai: String) : CatatanEvent
    data class IsiBerubah(val nilai: String) : CatatanEvent
    data class TenggatBerubah(val nilai: String) : CatatanEvent
    data class PrioritasBerubah(val nilai: Prioritas) : CatatanEvent
    data class PencarianBerubah(val query: String) : CatatanEvent
    data class KategoriPilihan(val kategori: String) : CatatanEvent
    data object ToggleDialogInput : CatatanEvent
    data object Simpan : CatatanEvent
    data class ToggleSelesai(val id: Int) : CatatanEvent
    data class Hapus(val id: Int) : CatatanEvent
}
