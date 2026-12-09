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
import androidx.compose.material.icons.filled.Payments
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
import com.example.ternakcatat.backend.Penjualan
import com.example.ternakcatat.viewmodel.PenjualanUiState
import com.example.ternakcatat.viewmodel.PenjualanViewModel
import com.example.ternakcatat.viewmodel.HitungLaporan
import com.example.ternakcatat.viewmodel.PenyediaViewModel

@Composable
fun HalamanPenjualan(
    viewModel: PenjualanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.penjualanUiState.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var penjualanToDelete by remember { mutableStateOf<Penjualan?>(null) }
    var penjualanToEdit by remember { mutableStateOf<Penjualan?>(null) }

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
                Icon(Icons.Default.Add, contentDescription = "Tambah Penjualan")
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
                    text = "Catatan Penjualan & Omset",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = textDark
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Transaksi penjualan ternak & produk (Ketuk kartu untuk ubah atau hapus)",
                    fontSize = 13.sp,
                    color = textGray
                )
            }

            when (uiState) {
                is PenjualanUiState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                is PenjualanUiState.Success -> {
                    val list = (uiState as PenjualanUiState.Success).listPenjualan
                    if (list.isEmpty()) {
                        Text("Belum ada transaksi penjualan. Klik (+) untuk menambah.", color = textGray)
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(list) { jual ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { penjualanToEdit = jual },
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
                                                    Icons.Default.Payments,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(jual.itemDijual, fontWeight = FontWeight.Bold, color = textDark, fontSize = 15.sp)
                                                Text("Pembeli: ${jual.pembeli}", color = textGray, fontSize = 12.sp)
                                            }
                                        }

                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("Rp ${jual.totalHarga.toInt()}", fontWeight = FontWeight.Bold, color = tealAccent, fontSize = 15.sp)
                                            Text(TanggalUtil.tampil(jual.tanggal), color = textGray, fontSize = 11.sp)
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
        DialogTambahPenjualan(
            onDismiss = { showDialog = false },
            onSave = { jual ->
                viewModel.tambahPenjualan(jual)
                showDialog = false
            }
        )
    }

    penjualanToEdit?.let { dipilih ->
        DialogTambahPenjualan(
            awal = dipilih,
            onDismiss = { penjualanToEdit = null },
            onSave = { hasil ->
                viewModel.ubahPenjualan(hasil)
                penjualanToEdit = null
            },
            onHapus = {
                penjualanToEdit = null
                penjualanToDelete = dipilih
            }
        )
    }

    if (penjualanToDelete != null) {
        AlertDialog(
            onDismissRequest = { penjualanToDelete = null },
            title = { Text("Hapus Penjualan") },
            text = { Text("Apakah Anda yakin ingin menghapus transaksi '${penjualanToDelete?.itemDijual}' ini?") },
            confirmButton = {
                Button(
                    onClick = {
                        penjualanToDelete?.let { viewModel.hapusPenjualan(it.id) }
                        penjualanToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF5350))
                ) { Text("Hapus", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { penjualanToDelete = null }) { Text("Batal") }
            }
        )
    }
}

@Composable
fun DialogTambahPenjualan(
    onDismiss: () -> Unit,
    onSave: (Penjualan) -> Unit,
    awal: Penjualan? = null,
    onHapus: (() -> Unit)? = null
) {
    // awal == null -> mode tambah; awal != null -> mode edit (form terisi data lama)
    var item by remember(awal) { mutableStateOf(awal?.itemDijual ?: "Susu Murni 50 Liter") }
    var jumlah by remember(awal) { mutableStateOf(awal?.jumlahItem?.let { HitungLaporan.formatJumlah(it) } ?: "1") }
    var harga by remember(awal) { mutableStateOf(awal?.totalHarga?.let { HitungLaporan.formatJumlah(it) } ?: "") }
    var pembeli by remember(awal) { mutableStateOf(awal?.pembeli ?: "") }
    var tanggal by remember(awal) { mutableStateOf(awal?.tanggal ?: TanggalUtil.hariIni()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (awal == null) "Tambah Transaksi Penjualan" else "Ubah Transaksi Penjualan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = item, onValueChange = { item = it }, label = { Text("Item Dijual") })
                OutlinedTextField(value = jumlah, onValueChange = { jumlah = it }, label = { Text("Jumlah Item") })
                OutlinedTextField(value = harga, onValueChange = { harga = it }, label = { Text("Total Harga (Rp)") })
                OutlinedTextField(value = pembeli, onValueChange = { pembeli = it }, label = { Text("Nama Pembeli / Koperasi") })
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
                    if (item.isNotBlank() && jumlah.toDoubleOrNull() != null && harga.toDoubleOrNull() != null && TanggalUtil.isValid(tanggal)) {
                        onSave(
                            Penjualan(
                                id = awal?.id ?: 0,
                                itemDijual = item,
                                jumlahItem = jumlah.toDoubleOrNull() ?: 1.0,
                                totalHarga = harga.toDoubleOrNull() ?: 0.0,
                                pembeli = pembeli.ifBlank { "Umum" },
                                tanggal = tanggal.trim()
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00BFA5))
            ) { Text("Simpan Transaksi", color = Color.White) }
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
