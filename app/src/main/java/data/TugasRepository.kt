package com.example.daftartugaskuliah.data

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest

class TugasRepository(
    private val dao: TugasDao,
    private val pengaturan: PengaturanDataStore
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    val daftarTugas: Flow<List<Tugas>> = pengaturan.filterBelumSelesai.flatMapLatest { hanyaBelumSelesai ->
        if (hanyaBelumSelesai) {
            dao.amatiBelumSelesai()
        } else {
            dao.amatiSemua()
        }
    }

    val jumlahBelumSelesai: Flow<Int> = dao.hitungBelumSelesai()
    val namaMahasiswa: Flow<String> = pengaturan.namaMahasiswa
    val filterBelumSelesai: Flow<Boolean> = pengaturan.filterBelumSelesai

    suspend fun tambah(nama: String, mataKuliah: String) {
        dao.sisipkan(Tugas(nama = nama.trim(), mataKuliah = mataKuliah.trim()))
    }

    suspend fun ubah(tugas: Tugas) {
        dao.perbarui(tugas)
    }

    suspend fun ubahStatusSelesai(tugas: Tugas) {
        dao.perbarui(tugas.copy(selesai = !tugas.selesai))
    }

    suspend fun hapus(id: Long) {
        dao.hapusById(id)
    }

    suspend fun simpanNama(nama: String) {
        pengaturan.simpanNama(nama)
    }

    suspend fun ubahFilter(aktif: Boolean) {
        pengaturan.ubahFilter(aktif)
    }
}