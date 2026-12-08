# Daftar Tugas Kuliah — Local Persistence (Room & DataStore)

Aplikasi Android berbasis Jetpack Compose untuk mengelola daftar tugas kuliah dengan penyimpanan lokal permanen menggunakan **Room Database** dan **Preferences DataStore**.

## Identitas Mahasiswa
* **Nama:** Agil Athallah Hidayat
* **NIM:** 241080200019
* **Kelas:** 5B1
* **Program Studi:** Informatika — Universitas Muhammadiyah Sidoarjo
* **Mata Kuliah:** Pemrograman Mobile (Pertemuan 10)

## Arsitektur & Fitur Utama
* **Room Entity (`Tugas.kt`):** Memetakan data tugas (`id`, `nama`, `mata_kuliah`, `selesai`, `waktu_dibuat`) ke tabel SQLite `tugas` dengan *primary key* otomatis.
* **Room DAO (`TugasDao.kt`):** Menyediakan operasi CRUD lengkap (`@Insert`, `@Update`, `@Query` hapus) serta penyaringan dan perhitungan langsung di level SQL (`WHERE selesai = 0` dan `COUNT(*)`).
* **Room Database (`TugasDatabase.kt`):** Menggunakan pola *Singleton* dengan `applicationContext` untuk mengelola file database `daftar_tugas.db`.
* **Preferences DataStore (`PengaturanDataStore.kt`):** Menyimpan preferensi `nama_mahasiswa` dan status saklar `filter_belum_selesai` secara asinkron menggunakan *delegate* di tingkat file.
* **Repository (`TugasRepository.kt`):** Menjadi satu-satunya akses data bagi ViewModel dan menggunakan operator `flatMapLatest` untuk mengalihkan aliran `Flow` secara otomatis saat saklar filter diubah.
* **ViewModel & Compose UI (`TugasViewModel.kt`, `TugasScreen.kt`):** Menerapkan *Unidirectional Data Flow* (*event* naik, *state* turun) sehingga lapisan UI tidak mengenal query SQL maupun detail penyimpanan data.

## Ringkasan Konsep Local Persistence
1. **Peran ViewModel vs Local Persistence:** `ViewModel` menjaga data di memori (RAM) saat terjadi rotasi layar, tetapi data akan hilang ketika proses aplikasi ditutup dari *Recent Apps*. Room dan DataStore menulis data ke penyimpanan perangkat agar tetap bertahan setelah aplikasi ditutup.
2. **Pemilihan Room dan DataStore:** Room digunakan untuk data terstruktur berbentuk tabel dengan banyak baris dan kebutuhan query CRUD, sedangkan DataStore digunakan untuk data pengaturan berskala kecil berbentuk pasangan kunci-nilai (*key-value*).
3. **Aliran `Flow` vs Fungsi `suspend`:** Fungsi DAO yang mengembalikan `Flow` memancarkan pembaruan data secara reaktif setiap tabel berubah, sedangkan fungsi `suspend` menjalankan operasi tulis/hapus satu kali di *background thread* agar *Main Thread* tidak terhambat.
