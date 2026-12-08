package com.example.daftartugaskuliah.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.pengaturanDataStore by preferencesDataStore(name = "pengaturan_tugas")

private object KunciPengaturan {
    val NAMA_MAHASISWA = stringPreferencesKey("nama_mahasiswa")
    val FILTER_BELUM_SELESAI = booleanPreferencesKey("filter_belum_selesai")
}

class PengaturanDataStore(private val context: Context) {

    val namaMahasiswa: Flow<String> = context.pengaturanDataStore.data.map { preferensi ->
        preferensi[KunciPengaturan.NAMA_MAHASISWA] ?: ""
    }

    val filterBelumSelesai: Flow<Boolean> = context.pengaturanDataStore.data.map { preferensi ->
        preferensi[KunciPengaturan.FILTER_BELUM_SELESAI] ?: false
    }

    suspend fun simpanNama(nama: String) {
        context.pengaturanDataStore.edit { preferensi ->
            preferensi[KunciPengaturan.NAMA_MAHASISWA] = nama.trim()
        }
    }

    suspend fun ubahFilter(aktif: Boolean) {
        context.pengaturanDataStore.edit { preferensi ->
            preferensi[KunciPengaturan.FILTER_BELUM_SELESAI] = aktif
        }
    }
}