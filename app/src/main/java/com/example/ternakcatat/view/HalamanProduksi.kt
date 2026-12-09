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
import androidx.compose.material.icons.filled.Category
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
import com.example.ternakcatat.backend.Produksi
import com.example.ternakcatat.viewmodel.HitungLaporan
import com.example.ternakcatat.viewmodel.PenyediaViewModel
import com.example.ternakcatat.viewmodel.ProduksiUiState
import com.example.ternakcatat.viewmodel.ProduksiViewModel

@Composable
fun HalamanProduksi(
    viewModel: ProduksiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.produksiUiState.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var produksiToDelete by remember { mutableStateOf<Produksi?>(null) }
    var produksiToEdit by remember { mutableStateOf<Produksi?>(null) }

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
                Icon(Icons.Default.Add, contentDescription = "Tambah Produksi")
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
                    text = "Catatan Hasil Produksi",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = textDark
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Rekapitulasi susu murni, telur, atau daging (Ketuk kartu untuk ubah atau hapus)",
                    fontSize = 13.sp,
                    color = textGray
                )
            }

            when (uiState) {
                is ProduksiUiState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                is ProduksiUiState.Success -> {
                    val list = (uiState as ProduksiUiState.Success).listProduksi
                    if (list.isEmpty()) {
                        Text("Belum ada data produksi. Klik (+) untuk menambah.", color = textGray)
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(list) { prod ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { produksiToEdit = prod },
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
                                                    Icons.Default.Category,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(prod.jenisProduk, fontWeight = FontWeight.Bold, color = textDark, fontSize = 15.sp)
                                                Text(prod.keterangan, color = textGray, fontSize = 12.sp)
                                            }
                                        }

                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("${prod.jumlah} ${prod.satuan}", fontWeight = FontWeight.Bold, color = tealAccent, fontSize = 15.sp)
                                            Text(TanggalUtil.tampil(prod.tanggal), color = textGray, fontSize = 11.sp)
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
        DialogTambahProduksi(
            onDismiss = { showDialog = false },
            onSave = { prod ->
                viewModel.tambahProduksi(prod)
                showDialog = false
            }
        )
    }

    produksiToEdit?.let { dipilih ->
        DialogTambahProduksi(
            awal = dipilih,
            onDismiss = { produksiToEdit = null },
            onSave = { hasil ->
                viewModel.ubahProduksi(hasil)
                produksiToEdit = null
            },
            onHapus = {
                produksiToEdit = null
                produksiToDelete = dipilih
            }
        )
    }

    if (produksiToDelete != null) {
        AlertDialog(
            onDismissRequest = { produksiToDelete = null },
            title = { Text("Hapus Produksi") },
            text = { Text("Apakah Anda yakin ingin menghapus data produksi '${produksiToDelete?.jenisProduk}' ini?") },
            confirmButton = {
                Button(
                    onClick = {
                        produksiToDelete?.let { viewModel.hapusProduksi(it.id) }
                        produksiToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF5350))
                ) { Text("Hapus", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { produksiToDelete = null }) { Text("Batal") }
            }
        )
    }
}

@Composable
fun DialogTambahProduksi(
    onDismiss: () -> Unit,
    onSave: (Produksi) -> Unit,
    awal: Produksi? = null,
    onHapus: (() -> Unit)? = null
) {
    // awal == null -> mode tambah; awal != null -> mode edit (form terisi data lama)
    var jenis by remember(awal) { mutableStateOf(awal?.jenisProduk ?: "Susu Murni") }
    var jumlah by remember(awal) { mutableStateOf(awal?.jumlah?.let { HitungLaporan.formatJumlah(it) } ?: "") }
    var satuan by remember(awal) { mutableStateOf(awal?.satuan ?: "Liter") }
    var ket by remember(awal) { mutableStateOf(awal?.keterangan ?: "Kandang Utama") }
    var tanggal by remember(awal) { mutableStateOf(awal?.tanggal ?: TanggalUtil.hariIni()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (awal == null) "Tambah Hasil Produksi" else "Ubah Hasil Produksi") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = jenis, onValueChange = { jenis = it }, label = { Text("Jenis Produk (Susu / Telur / Daging)") })
                OutlinedTextField(value = jumlah, onValueChange = { jumlah = it }, label = { Text("Jumlah") })
                OutlinedTextField(value = satuan, onValueChange = { satuan = it }, label = { Text("Satuan (Liter / Butir / Kg)") })
                OutlinedTextField(value = ket, onValueChange = { ket = it }, label = { Text("Keterangan / Kandang") })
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
                    if (jenis.isNotBlank() && jumlah.toDoubleOrNull() != null && TanggalUtil.isValid(tanggal)) {
                        onSave(
                            Produksi(
                                id = awal?.id ?: 0,
                                jenisProduk = jenis,
                                jumlah = jumlah.toDoubleOrNull() ?: 0.0,
                                satuan = satuan,
                                tanggal = tanggal.trim(),
                                keterangan = ket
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
