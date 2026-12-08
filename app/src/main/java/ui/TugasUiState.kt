package com.example.daftartugaskuliah.ui

import com.example.daftartugaskuliah.data.Tugas

data class TugasUiState(
    val daftarTugas: List<Tugas> = emptyList(),
    val jumlahBelumSelesai: Int = 0,
    val namaMahasiswaTersimpan: String = "",
    val filterBelumSelesai: Boolean = false,
    val inputNamaMahasiswa: String = "",
    val inputNamaTugas: String = "",
    val inputMataKuliah: String = "",
    val tugasDiedit: Tugas? = null,
    val pesanError: String? = null
)

sealed interface TugasEvent {
    data class UbahInputNamaMahasiswa(val teks: String) : TugasEvent
    data object SimpanNamaMahasiswa : TugasEvent
    data class ToggleFilter(val aktif: Boolean) : TugasEvent
    data class UbahInputNamaTugas(val teks: String) : TugasEvent
    data class UbahInputMataKuliah(val teks: String) : TugasEvent
    data object SimpanTugas : TugasEvent
    data class MulaiEdit(val tugas: Tugas) : TugasEvent
    data object BatalEdit : TugasEvent
    data class ToggleSelesai(val tugas: Tugas) : TugasEvent
    data class HapusTugas(val id: Long) : TugasEvent
}