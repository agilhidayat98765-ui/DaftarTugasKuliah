package com.example.daftartugaskuliah.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TugasDao {
    @Query("SELECT * FROM tugas ORDER BY waktu_dibuat DESC")
    fun amatiSemua(): Flow<List<Tugas>>

    @Query("SELECT * FROM tugas WHERE selesai = 0 ORDER BY waktu_dibuat DESC")
    fun amatiBelumSelesai(): Flow<List<Tugas>>

    @Query("SELECT COUNT(*) FROM tugas WHERE selesai = 0")
    fun hitungBelumSelesai(): Flow<Int>

    @Insert
    suspend fun sisipkan(tugas: Tugas): Long

    @Update
    suspend fun perbarui(tugas: Tugas)

    @Query("DELETE FROM tugas WHERE id = :id")
    suspend fun hapusById(id: Long)
}