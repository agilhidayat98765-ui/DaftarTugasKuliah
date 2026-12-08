package com.example.daftartugaskuliah.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.daftartugaskuliah.data.Tugas
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TugasScreen(viewModel: TugasViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header Sapaan Mahasiswa (DataStore)
            val sapaan = uiState.namaMahasiswaTersimpan.ifBlank { "Mahasiswa" }
            Text(
                text = "Daftar Tugas Kuliah — Halo, $sapaan",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            // Input & Simpan Nama Mahasiswa (DataStore)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = uiState.inputNamaMahasiswa,
                    onValueChange = { viewModel.onEvent(TugasEvent.UbahInputNamaMahasiswa(it)) },
                    label = { Text("Nama Mahasiswa") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = { viewModel.onEvent(TugasEvent.SimpanNamaMahasiswa) }) {
                    Text("Simpan Nama")
                }
            }

            // Form Tambah / Ubah Tugas (Room CRUD)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (uiState.tugasDiedit == null) "Tambah Tugas Baru" else "Edit Tugas",
                        fontWeight = FontWeight.SemiBold
                    )
                    OutlinedTextField(
                        value = uiState.inputNamaTugas,
                        onValueChange = { viewModel.onEvent(TugasEvent.UbahInputNamaTugas(it)) },
                        label = { Text("Nama Tugas") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = uiState.inputMataKuliah,
                        onValueChange = { viewModel.onEvent(TugasEvent.UbahInputMataKuliah(it)) },
                        label = { Text("Mata Kuliah") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    uiState.pesanError?.let { error ->
                        Text(text = error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { viewModel.onEvent(TugasEvent.SimpanTugas) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (uiState.tugasDiedit == null) "Tambah Tugas" else "Perbarui")
                        }
                        if (uiState.tugasDiedit != null) {
                            OutlinedButton(onClick = { viewModel.onEvent(TugasEvent.BatalEdit) }) {
                                Text("Batal")
                            }
                        }
                    }
                }
            }

            // Baris Jumlah Belum Selesai (SQL COUNT) & Saklar Filter (DataStore + flatMapLatest)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Belum selesai: ${uiState.jumlahBelumSelesai}",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Belum selesai saja", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.width(8.dp))
                    Switch(
                        checked = uiState.filterBelumSelesai,
                        onCheckedChange = { viewModel.onEvent(TugasEvent.ToggleFilter(it)) }
                    )
                }
            }

            // Daftar Tugas (LazyColumn)
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.daftarTugas, key = { it.id }) { tugas ->
                    KartuTugas(
                        tugas = tugas,
                        onToggleSelesai = { viewModel.onEvent(TugasEvent.ToggleSelesai(tugas)) },
                        onEdit = { viewModel.onEvent(TugasEvent.MulaiEdit(tugas)) },
                        onHapus = { viewModel.onEvent(TugasEvent.HapusTugas(tugas.id)) }
                    )
                }
            }
        }
    }
}

@Composable
private fun KartuTugas(
    tugas: Tugas,
    onToggleSelesai: () -> Unit,
    onEdit: () -> Unit,
    onHapus: () -> Unit
) {
    val formatTanggal = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")) }
    val teksWaktu = remember(tugas.waktuDibuat) { formatTanggal.format(Date(tugas.waktuDibuat)) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = tugas.selesai,
                onCheckedChange = { onToggleSelesai() }
            )
            Column(modifier = Modifier.weight(1f).padding(horizontal = 8.dp)) {
                Text(
                    text = tugas.nama,
                    fontWeight = FontWeight.Bold,
                    textDecoration = if (tugas.selesai) TextDecoration.LineThrough else TextDecoration.None
                )
                Text(
                    text = tugas.mataKuliah,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Dibuat: $teksWaktu",
                    style = MaterialTheme.typography.labelSmall
                )
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Edit Tugas")
            }
            IconButton(onClick = onHapus) {
                Icon(Icons.Default.Delete, contentDescription = "Hapus Tugas")
            }
        }
    }
}