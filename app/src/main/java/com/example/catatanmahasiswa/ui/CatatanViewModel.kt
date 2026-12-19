package com.example.catatanmahasiswa.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.catatanmahasiswa.data.CatatanDatabase
import com.example.catatanmahasiswa.data.CatatanRepository
import com.example.catatanmahasiswa.data.PengaturanDataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel untuk mengelola logika bisnis 2 Tabel Room Database, DataStore, dan RESTful API Supabase.
 */
class CatatanViewModel(application: Application) : AndroidViewModel(application) {
    private val db = CatatanDatabase.getInstance(application)
    private val repository = CatatanRepository(
        mataKuliahDao = db.mataKuliahDao(),
        catatanDao = db.catatanDao(),
        pengaturan = PengaturanDataStore(application)
    )

    private val _uiState = MutableStateFlow(CatatanUiState())
    val uiState: StateFlow<CatatanUiState> = _uiState.asStateFlow()

    private var namaInputDisiapkan = false

    init {
        // Observasi database & datastore lokal
        viewModelScope.launch {
            combine(
                repository.semuaCatatanDenganMatkul,
                repository.semuaMataKuliah,
                repository.namaPengguna,
                repository.tampilkanIsi
            ) { catatanList, matkulList, nama, tampilkan ->
                Quadruple(catatanList, matkulList, nama, tampilkan)
            }.collect { (catatanList, matkulList, nama, tampilkan) ->
                _uiState.update { state ->
                    val namaInput = if (namaInputDisiapkan) state.namaMahasiswaInput else nama
                    namaInputDisiapkan = true

                    val selectedMatkulId = if (state.matkulIdInput == 0L && matkulList.isNotEmpty()) {
                        matkulList.first().id
                    } else state.matkulIdInput

                    state.copy(
                        daftarCatatan = catatanList,
                        daftarMataKuliah = matkulList,
                        matkulIdInput = selectedMatkulId,
                        namaMahasiswaTersimpan = nama,
                        namaMahasiswaInput = namaInput,
                        tampilkanIsi = tampilkan,
                        sedangMemuat = false
                    )
                }
            }
        }

        // Sinkronisasi otomatis saat ViewModel diinisialisasi
        sinkronApi()
    }

    fun onEvent(event: CatatanEvent) {
        when (event) {
            CatatanEvent.SinkronApi -> sinkronApi()
            is CatatanEvent.GantiTab -> _uiState.update { it.copy(tabAktif = event.index, pesan = null) }

            // Events Catatan
            is CatatanEvent.JudulCatatanBerubah -> _uiState.update { it.copy(judulCatatanInput = event.nilai, pesan = null) }
            is CatatanEvent.IsiCatatanBerubah -> _uiState.update { it.copy(isiCatatanInput = event.nilai, pesan = null) }
            is CatatanEvent.MataKuliahDipilih -> _uiState.update { it.copy(matkulIdInput = event.id) }
            CatatanEvent.SimpanCatatan -> simpanCatatan()
            is CatatanEvent.MulaiUbahCatatan -> _uiState.update {
                it.copy(
                    catatanDiedit = event.item,
                    judulCatatanInput = event.item.catatan.judul,
                    isiCatatanInput = event.item.catatan.isi,
                    matkulIdInput = event.item.catatan.mataKuliahId,
                    pesan = null
                )
            }
            CatatanEvent.BatalUbahCatatan -> _uiState.update {
                it.copy(judulCatatanInput = "", isiCatatanInput = "", catatanDiedit = null)
            }
            is CatatanEvent.HapusCatatan -> hapusCatatan(event.id)

            // Events Mata Kuliah
            is CatatanEvent.NamaMatkulBerubah -> _uiState.update { it.copy(namaMatkulInput = event.nilai, pesan = null) }
            is CatatanEvent.DosenBerubah -> _uiState.update { it.copy(dosenInput = event.nilai, pesan = null) }
            is CatatanEvent.RuanganBerubah -> _uiState.update { it.copy(ruanganInput = event.nilai, pesan = null) }
            is CatatanEvent.HariJamBerubah -> _uiState.update { it.copy(hariJamInput = event.nilai, pesan = null) }
            CatatanEvent.SimpanMataKuliah -> simpanMataKuliah()
            is CatatanEvent.HapusMataKuliah -> hapusMataKuliah(event.id)

            // Events DataStore
            is CatatanEvent.NamaMahasiswaBerubah -> _uiState.update { it.copy(namaMahasiswaInput = event.nilai) }
            CatatanEvent.SimpanNamaMahasiswa -> simpanNamaMahasiswa()
            is CatatanEvent.TampilkanIsiBerubah -> ubahTampilkanIsi(event.nilai)
        }
    }

    fun sinkronApi() {
        _uiState.update { it.copy(sedangMemuat = true, pesan = null) }
        viewModelScope.launch {
            val result = repository.sinkronisasiPenuh()
            _uiState.update { state ->
                state.copy(
                    sedangMemuat = false,
                    pesan = result.fold(
                        onSuccess = { "Sinkronisasi Supabase API berhasil" },
                        onFailure = { it.message ?: "Gagal terhubung ke API" }
                    )
                )
            }
        }
    }

    private fun simpanCatatan() {
        val st = _uiState.value
        if (st.judulCatatanInput.isBlank()) {
            _uiState.update { it.copy(pesan = "Judul catatan tidak boleh kosong!") }
            return
        }
        if (st.matkulIdInput == 0L) {
            _uiState.update { it.copy(pesan = "Pilih mata kuliah terlebih dahulu!") }
            return
        }
        val editItem = st.catatanDiedit
        _uiState.update { it.copy(sedangMemuat = true, pesan = null) }

        viewModelScope.launch {
            val result = if (editItem == null) {
                repository.tambahCatatan(
                    mataKuliahId = st.matkulIdInput,
                    judul = st.judulCatatanInput.trim(),
                    isi = st.isiCatatanInput.trim()
                )
            } else {
                repository.ubahCatatan(
                    editItem.catatan.copy(
                        mataKuliahId = st.matkulIdInput,
                        judul = st.judulCatatanInput.trim(),
                        isi = st.isiCatatanInput.trim()
                    )
                )
            }

            _uiState.update { state ->
                state.copy(
                    sedangMemuat = false,
                    judulCatatanInput = if (result.isSuccess) "" else state.judulCatatanInput,
                    isiCatatanInput = if (result.isSuccess) "" else state.isiCatatanInput,
                    catatanDiedit = if (result.isSuccess) null else state.catatanDiedit,
                    pesan = result.fold(
                        onSuccess = { if (editItem == null) "Catatan berhasil disimpan ke Supabase" else "Catatan berhasil diperbarui di Supabase" },
                        onFailure = { it.message ?: "Gagal menyimpan catatan" }
                    )
                )
            }
        }
    }

    private fun hapusCatatan(id: Long) {
        _uiState.update { it.copy(sedangMemuat = true, pesan = null) }
        viewModelScope.launch {
            val result = repository.hapusCatatan(id)
            _uiState.update { state ->
                state.copy(
                    sedangMemuat = false,
                    pesan = result.fold(
                        onSuccess = { "Catatan berhasil dihapus dari Supabase" },
                        onFailure = { it.message ?: "Gagal menghapus catatan" }
                    )
                )
            }
        }
    }

    private fun simpanMataKuliah() {
        val st = _uiState.value
        if (st.namaMatkulInput.isBlank()) {
            _uiState.update { it.copy(pesan = "Nama mata kuliah tidak boleh kosong!") }
            return
        }
        _uiState.update { it.copy(sedangMemuat = true, pesan = null) }

        viewModelScope.launch {
            val result = repository.tambahMataKuliah(
                nama = st.namaMatkulInput.trim(),
                dosen = st.dosenInput.trim(),
                ruangan = st.ruanganInput.trim(),
                hariJam = st.hariJamInput.trim()
            )

            _uiState.update { state ->
                state.copy(
                    sedangMemuat = false,
                    namaMatkulInput = if (result.isSuccess) "" else state.namaMatkulInput,
                    dosenInput = if (result.isSuccess) "" else state.dosenInput,
                    ruanganInput = if (result.isSuccess) "" else state.ruanganInput,
                    hariJamInput = if (result.isSuccess) "" else state.hariJamInput,
                    pesan = result.fold(
                        onSuccess = { "Mata kuliah berhasil disimpan ke Supabase" },
                        onFailure = { it.message ?: "Gagal menyimpan mata kuliah" }
                    )
                )
            }
        }
    }

    private fun hapusMataKuliah(id: Long) {
        _uiState.update { it.copy(sedangMemuat = true, pesan = null) }
        viewModelScope.launch {
            val result = repository.hapusMataKuliah(id)
            _uiState.update { state ->
                state.copy(
                    sedangMemuat = false,
                    pesan = result.fold(
                        onSuccess = { "Mata kuliah berhasil dihapus dari Supabase" },
                        onFailure = { it.message ?: "Gagal menghapus mata kuliah" }
                    )
                )
            }
        }
    }

    private fun simpanNamaMahasiswa() {
        viewModelScope.launch {
            repository.simpanNama(_uiState.value.namaMahasiswaInput)
            _uiState.update { it.copy(pesan = "Nama mahasiswa disimpan di DataStore") }
        }
    }

    private fun ubahTampilkanIsi(tampilkan: Boolean) {
        viewModelScope.launch {
            repository.simpanTampilkanIsi(tampilkan)
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
