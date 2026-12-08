package com.example.daftartugaskuliah.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tugas")
data class Tugas(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nama: String,
    @ColumnInfo(name = "mata_kuliah")
    val mataKuliah: String,
    val selesai: Boolean = false,
    @ColumnInfo(name = "waktu_dibuat")
    val waktuDibuat: Long = System.currentTimeMillis()
)