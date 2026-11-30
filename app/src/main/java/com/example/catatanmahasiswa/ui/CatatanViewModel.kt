package com.example.catatanmahasiswa.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.catatanmahasiswa.data.CatatanRepository
import com.example.catatanmahasiswa.data.Prioritas
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel untuk mengelola state dan logika bisnis Catatan Mahasiswa.
 */
class CatatanViewModel : ViewModel() {
    private val repository = CatatanRepository()
    private val _uiState = MutableStateFlow(CatatanUiState())
    val uiState: StateFlow<CatatanUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.muatAwal()
            repository.catatan.collect { daftar ->
                _uiState.update {
                    it.copy(daftar = daftar, sedangMemuat = false)
                }
            }
        }
    }

    /**
     * Menangani event pengguna dari UI.
     */
    fun onEvent(event: CatatanEvent) {
        when (event) {
            is CatatanEvent.JudulBerubah -> _uiState.update { it.copy(judulInput = event.nilai, pesan = null) }
            is CatatanEvent.MataKuliahBerubah -> _uiState.update { it.copy(mataKuliahInput = event.nilai, pesan = null) }
            is CatatanEvent.IsiBerubah -> _uiState.update { it.copy(isiInput = event.nilai, pesan = null) }
            is CatatanEvent.TenggatBerubah -> _uiState.update { it.copy(tenggatInput = event.nilai, pesan = null) }
            is CatatanEvent.PrioritasBerubah -> _uiState.update { it.copy(prioritasInput = event.nilai) }
            is CatatanEvent.PencarianBerubah -> _uiState.update { it.copy(searchQuery = event.query) }
            is CatatanEvent.KategoriPilihan -> _uiState.update { it.copy(kategoriDipilih = event.kategori) }
            CatatanEvent.ToggleDialogInput -> _uiState.update { it.copy(showDialogInput = !it.showDialogInput, pesan = null) }
            CatatanEvent.Simpan -> simpan()
            is CatatanEvent.ToggleSelesai -> toggleSelesai(event.id)
            is CatatanEvent.Hapus -> hapus(event.id)
        }
    }

    private fun simpan() {
        val st = _uiState.value
        if (st.judulInput.isBlank()) {
            _uiState.update { it.copy(pesan = "Judul tugas tidak boleh kosong") }
            return
        }
        val matkul = if (st.mataKuliahInput.isBlank()) "Umum" else st.mataKuliahInput.trim()

        viewModelScope.launch {
            repository.tambah(
                judul = st.judulInput.trim(),
                mataKuliah = matkul,
                isi = st.isiInput.trim(),
                tenggatWaktu = st.tenggatInput.trim(),
                prioritas = st.prioritasInput
            )
            _uiState.update {
                it.copy(
                    judulInput = "",
                    mataKuliahInput = "",
                    isiInput = "",
                    tenggatInput = "",
                    prioritasInput = Prioritas.SEDANG,
                    showDialogInput = false,
                    pesan = "Catatan berhasil ditambahkan"
                )
            }
        }
    }

    private fun toggleSelesai(id: Int) {
        viewModelScope.launch {
            repository.toggleSelesai(id)
        }
    }

    private fun hapus(id: Int) {
        viewModelScope.launch {
            repository.hapus(id)
        }
    }
}
