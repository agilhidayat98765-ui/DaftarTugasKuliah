package com.example.daftartugaskuliah.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.daftartugaskuliah.data.PengaturanDataStore
import com.example.daftartugaskuliah.data.TugasDatabase
import com.example.daftartugaskuliah.data.TugasRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TugasViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TugasRepository

    private val _uiState = MutableStateFlow(TugasUiState())
    val uiState: StateFlow<TugasUiState> = _uiState.asStateFlow()

    init {
        val db = TugasDatabase.getInstance(application)
        val dataStore = PengaturanDataStore(application)
        repository = TugasRepository(db.tugasDao(), dataStore)

        viewModelScope.launch {
            combine(
                repository.daftarTugas,
                repository.jumlahBelumSelesai,
                repository.namaMahasiswa,
                repository.filterBelumSelesai
            ) { daftar, jumlahBelum, nama, filter ->
                DataGabungan(daftar, jumlahBelum, nama, filter)
            }.collect { data ->
                _uiState.update { stateLama ->
                    stateLama.copy(
                        daftarTugas = data.daftar,
                        jumlahBelumSelesai = data.jumlahBelum,
                        namaMahasiswaTersimpan = data.nama,
                        filterBelumSelesai = data.filter,
                        inputNamaMahasiswa = stateLama.inputNamaMahasiswa.ifEmpty { data.nama }
                    )
                }
            }
        }
    }

    fun onEvent(event: TugasEvent) {
        when (event) {
            is TugasEvent.UbahInputNamaMahasiswa -> {
                _uiState.update { it.copy(inputNamaMahasiswa = event.teks) }
            }
            TugasEvent.SimpanNamaMahasiswa -> {
                viewModelScope.launch {
                    repository.simpanNama(_uiState.value.inputNamaMahasiswa)
                }
            }
            is TugasEvent.ToggleFilter -> {
                viewModelScope.launch {
                    repository.ubahFilter(event.aktif)
                }
            }
            is TugasEvent.UbahInputNamaTugas -> {
                _uiState.update { it.copy(inputNamaTugas = event.teks, pesanError = null) }
            }
            is TugasEvent.UbahInputMataKuliah -> {
                _uiState.update { it.copy(inputMataKuliah = event.teks, pesanError = null) }
            }
            TugasEvent.SimpanTugas -> {
                val state = _uiState.value
                if (state.inputNamaTugas.isBlank() || state.inputMataKuliah.isBlank()) {
                    _uiState.update { it.copy(pesanError = "Nama tugas dan mata kuliah wajib diisi") }
                    return
                }
                viewModelScope.launch {
                    val sedangEdit = state.tugasDiedit
                    if (sedangEdit == null) {
                        repository.tambah(state.inputNamaTugas, state.inputMataKuliah)
                    } else {
                        repository.ubah(
                            sedangEdit.copy(
                                nama = state.inputNamaTugas.trim(),
                                mataKuliah = state.inputMataKuliah.trim()
                            )
                        )
                    }
                    _uiState.update {
                        it.copy(
                            inputNamaTugas = "",
                            inputMataKuliah = "",
                            tugasDiedit = null,
                            pesanError = null
                        )
                    }
                }
            }
            is TugasEvent.MulaiEdit -> {
                _uiState.update {
                    it.copy(
                        tugasDiedit = event.tugas,
                        inputNamaTugas = event.tugas.nama,
                        inputMataKuliah = event.tugas.mataKuliah,
                        pesanError = null
                    )
                }
            }
            TugasEvent.BatalEdit -> {
                _uiState.update {
                    it.copy(
                        tugasDiedit = null,
                        inputNamaTugas = "",
                        inputMataKuliah = "",
                        pesanError = null
                    )
                }
            }
            is TugasEvent.ToggleSelesai -> {
                viewModelScope.launch {
                    repository.ubahStatusSelesai(event.tugas)
                }
            }
            is TugasEvent.HapusTugas -> {
                viewModelScope.launch {
                    repository.hapus(event.id)
                }
            }
        }
    }

    private data class DataGabungan(
        val daftar: List<com.example.daftartugaskuliah.data.Tugas>,
        val jumlahBelum: Int,
        val nama: String,
        val filter: Boolean
    )
}