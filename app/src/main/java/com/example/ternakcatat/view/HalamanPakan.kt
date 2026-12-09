package com.example.ternakcatat.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakcatat.R
import com.example.ternakcatat.backend.TanggalUtil
import com.example.ternakcatat.backend.Pakan
import com.example.ternakcatat.viewmodel.PakanUiState
import com.example.ternakcatat.viewmodel.PakanViewModel
import com.example.ternakcatat.viewmodel.HitungLaporan
import com.example.ternakcatat.viewmodel.PenyediaViewModel

@Composable
fun HalamanPakan(
    viewModel: PakanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.pakanUiState.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var pakanToDelete by remember { mutableStateOf<Pakan?>(null) }
    var pakanToEdit by remember { mutableStateOf<Pakan?>(null) }

    val lightBg = Color(0xFFF4F6F9)
    val midnightNavy = Color(0xFF0C1E30)
    val tealAccent = Color(0xFF00BFA5)
    val cardBg = Color(0xFFFFFFFF)
    val borderCol = Color(0xFFE2E8F0)
    val textDark = Color(0xFF0F172A)
    val textGray = Color(0xFF64748B)


    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showDialog = true },
                containerColor = tealAccent,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Pakan")
            }
        },
        containerColor = lightBg
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Brand Samakan
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                            painter = painterResource(id = R.drawable.logo_ternakcatat),
                            contentDescription = "Logo TernakCatat",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "TernakCatat",
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = textDark
                    )
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, tealAccent)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(tealAccent)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Online",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = tealAccent
                        )
                    }
                }
            }

            Column {
                Text(
                    text = "Manajemen Pakan",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = textDark
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Kelola stok pakan konsentrat & hijauan ternak (Ketuk kartu untuk ubah atau hapus)",
                    fontSize = 13.sp,
                    color = textGray
                )
            }

            when (uiState) {
                is PakanUiState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                is PakanUiState.Success -> {
                    val list = (uiState as PakanUiState.Success).listPakan
                    if (list.isEmpty()) {
                        Text("Belum ada data pakan. Klik (+) untuk menambah.", color = textGray)
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(list) { pakan ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { pakanToEdit = pakan },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = cardBg),
                                    border = BorderStroke(1.dp, borderCol)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(42.dp)
                                                    .clip(CircleShape)
                                                    .background(midnightNavy),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    Icons.Default.Restaurant,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(pakan.namaPakan, fontWeight = FontWeight.Bold, color = textDark, fontSize = 15.sp)
                                                Text("${pakan.jenisPakan} • Rp ${pakan.hargaPerKg.toInt()}/kg", color = textGray, fontSize = 12.sp)
                                            }
                                        }

                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("${pakan.stokKg} Kg", fontWeight = FontWeight.Bold, color = tealAccent, fontSize = 15.sp)
                                            Text(TanggalUtil.tampil(pakan.tanggal), color = textGray, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        DialogTambahPakan(
            onDismiss = { showDialog = false },
            onSave = { pakan ->
                viewModel.tambahPakan(pakan)
                showDialog = false
            }
        )
    }

    pakanToEdit?.let { dipilih ->
        DialogTambahPakan(
            awal = dipilih,
            onDismiss = { pakanToEdit = null },
            onSave = { hasil ->
                viewModel.ubahPakan(hasil)
                pakanToEdit = null
            },
            onHapus = {
                pakanToEdit = null
                pakanToDelete = dipilih
            }
        )
    }

    if (pakanToDelete != null) {
        AlertDialog(
            onDismissRequest = { pakanToDelete = null },
            title = { Text("Hapus Pakan") },
            text = { Text("Apakah Anda yakin ingin menghapus '${pakanToDelete?.namaPakan}' dari data pakan?") },
            confirmButton = {
                Button(
                    onClick = {
                        pakanToDelete?.let { viewModel.hapusPakan(it.id) }
                        pakanToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF5350))
                ) { Text("Hapus", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { pakanToDelete = null }) { Text("Batal") }
            }
        )
    }
}

@Composable
fun DialogTambahPakan(
    onDismiss: () -> Unit,
    onSave: (Pakan) -> Unit,
    awal: Pakan? = null,
    onHapus: (() -> Unit)? = null
) {
    // awal == null -> mode tambah; awal != null -> mode edit (form terisi data lama)
    var nama by remember(awal) { mutableStateOf(awal?.namaPakan ?: "") }
    var jenis by remember(awal) { mutableStateOf(awal?.jenisPakan ?: "Konsentrat") }
    var stok by remember(awal) { mutableStateOf(awal?.stokKg?.let { HitungLaporan.formatJumlah(it) } ?: "") }
    var harga by remember(awal) { mutableStateOf(awal?.hargaPerKg?.let { HitungLaporan.formatJumlah(it) } ?: "") }
    var tanggal by remember(awal) { mutableStateOf(awal?.tanggal ?: TanggalUtil.hariIni()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (awal == null) "Tambah Pakan Baru" else "Ubah Data Pakan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = nama, onValueChange = { nama = it }, label = { Text("Nama Pakan") })
                OutlinedTextField(value = jenis, onValueChange = { jenis = it }, label = { Text("Jenis (Konsentrat / Hijauan)") })
                OutlinedTextField(value = stok, onValueChange = { stok = it }, label = { Text("Stok (Kg)") })
                OutlinedTextField(value = harga, onValueChange = { harga = it }, label = { Text("Harga per Kg (Rp)") })
                OutlinedTextField(
                    value = tanggal,
                    onValueChange = { tanggal = it },
                    label = { Text("Tanggal (yyyy-MM-dd)") },
                    isError = !TanggalUtil.isValid(tanggal),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    // Simpan hanya jika angka valid (sebelumnya teks salah tersimpan sebagai 0)
                    if (nama.isNotBlank() && stok.toDoubleOrNull() != null && harga.toDoubleOrNull() != null && TanggalUtil.isValid(tanggal)) {
                        onSave(
                            Pakan(
                                id = awal?.id ?: 0,
                                namaPakan = nama,
                                jenisPakan = jenis,
                                stokKg = stok.toDoubleOrNull() ?: 0.0,
                                hargaPerKg = harga.toDoubleOrNull() ?: 0.0,
                                tanggal = tanggal.trim()
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00BFA5))
            ) { Text("Simpan", color = Color.White) }
        },
        dismissButton = {
            Row {
                if (onHapus != null) {
                    TextButton(onClick = onHapus) { Text("Hapus", color = Color(0xFFEF5350)) }
                }
                TextButton(onClick = onDismiss) { Text("Batal") }
            }
        }
    )
}
