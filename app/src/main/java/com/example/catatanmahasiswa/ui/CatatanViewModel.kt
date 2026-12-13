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
 * ViewModel untuk mengelola logika bisnis 2 Tabel Room Database dan DataStore.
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
    }

    fun onEvent(event: CatatanEvent) {
        when (event) {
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

        viewModelScope.launch {
            if (editItem == null) {
                repository.tambahCatatan(
                    mataKuliahId = st.matkulIdInput,
                    judul = st.judulCatatanInput.trim(),
                    isi = st.isiCatatanInput.trim()
                )
                _uiState.update {
                    it.copy(judulCatatanInput = "", isiCatatanInput = "", pesan = "Catatan tersimpan ke Room (Tabel 2)")
                }
            } else {
                repository.ubahCatatan(
                    editItem.catatan.copy(
                        mataKuliahId = st.matkulIdInput,
                        judul = st.judulCatatanInput.trim(),
                        isi = st.isiCatatanInput.trim()
                    )
                )
                _uiState.update {
                    it.copy(judulCatatanInput = "", isiCatatanInput = "", catatanDiedit = null, pesan = "Catatan diperbarui!")
                }
            }
        }
    }

    private fun hapusCatatan(id: Long) {
        viewModelScope.launch {
            repository.hapusCatatan(id)
            _uiState.update { it.copy(pesan = "Catatan dihapus dari Room") }
        }
    }

    private fun simpanMataKuliah() {
        val st = _uiState.value
        if (st.namaMatkulInput.isBlank()) {
            _uiState.update { it.copy(pesan = "Nama mata kuliah tidak boleh kosong!") }
            return
        }
        viewModelScope.launch {
            repository.tambahMataKuliah(
                nama = st.namaMatkulInput.trim(),
                dosen = st.dosenInput.trim(),
                ruangan = st.ruanganInput.trim(),
                hariJam = st.hariJamInput.trim()
            )
            _uiState.update {
                it.copy(
                    namaMatkulInput = "",
                    dosenInput = "",
                    ruanganInput = "",
                    hariJamInput = "",
                    pesan = "Mata kuliah tersimpan ke Room (Tabel 1)"
                )
            }
        }
    }

    private fun hapusMataKuliah(id: Long) {
        viewModelScope.launch {
            repository.hapusMataKuliah(id)
            _uiState.update { it.copy(pesan = "Mata kuliah dihapus") }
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
