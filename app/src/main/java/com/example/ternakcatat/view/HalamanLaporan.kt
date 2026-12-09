package com.example.ternakcatat.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakcatat.viewmodel.BulanUtil
import com.example.ternakcatat.viewmodel.HitungLaporan
import com.example.ternakcatat.viewmodel.LaporanKeuangan
import com.example.ternakcatat.viewmodel.LaporanUiState
import com.example.ternakcatat.viewmodel.LaporanViewModel
import com.example.ternakcatat.viewmodel.PenyediaViewModel
import com.example.ternakcatat.viewmodel.RincianLaporan
import kotlin.math.abs

private val lightBg = Color(0xFFF4F6F9)
private val midnightNavy = Color(0xFF0C1E30)
private val innerCardNavy = Color(0xFF142C44)
private val tealAccent = Color(0xFF00BFA5)
private val merah = Color(0xFFEF5350)
private val borderCol = Color(0xFFE2E8F0)
private val textDark = Color(0xFF0F172A)
private val textGray = Color(0xFF64748B)
private val textMutedBanner = Color(0xFF94A3B8)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanLaporan(
    navigateBack: () -> Unit,
    viewModel: LaporanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.laporanUiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Laporan Keuangan", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = navigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = lightBg)
            )
        },
        containerColor = lightBg
    ) { padding ->
        when (val state = uiState) {
            is LaporanUiState.Loading -> Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            is LaporanUiState.Success -> IsiLaporan(
                laporan = state.laporan,
                onBulanSebelumnya = viewModel::bulanSebelumnya,
                onBulanBerikutnya = viewModel::bulanBerikutnya,
                onPilihBulan = viewModel::pilihBulan,
                modifier = Modifier.padding(padding)
            )
        }
    }
}

@Composable
private fun IsiLaporan(
    laporan: LaporanKeuangan,
    onBulanSebelumnya: () -> Unit,
    onBulanBerikutnya: () -> Unit,
    onPilihBulan: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Pilih bulan
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBulanSebelumnya) {
                Icon(Icons.Default.ChevronLeft, contentDescription = "Bulan sebelumnya", tint = textDark)
            }
            Text(
                text = BulanUtil.tampil(laporan.bulan),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = textDark
            )
            IconButton(onClick = onBulanBerikutnya) {
                Icon(Icons.Default.ChevronRight, contentDescription = "Bulan berikutnya", tint = textDark)
            }
        }

        KartuLabaRugi(laporan)

        KartuTren(laporan, onPilihBulan)

        KartuRincian(
            judul = "Rincian Pemasukan (Penjualan)",
            kosong = "Tidak ada penjualan di bulan ini.",
            rincian = laporan.rincianPenjualan,
            warnaNilai = tealAccent,
            teksNilai = { "Rp ${it.nilai.toRupiah()}" },
            teksSub = { "${it.jumlahCatatan} transaksi" }
        )

        KartuRincian(
            judul = "Rincian Pengeluaran (Pembelian Pakan)",
            kosong = "Tidak ada pembelian pakan di bulan ini.",
            rincian = laporan.rincianPakan,
            warnaNilai = merah,
            teksNilai = { "Rp ${it.nilai.toRupiah()}" },
            teksSub = { "${it.keterangan} • ${it.jumlahCatatan} pembelian" }
        )

        KartuRincian(
            judul = "Hasil Produksi",
            kosong = "Tidak ada catatan produksi di bulan ini.",
            rincian = laporan.rincianProduksi,
            warnaNilai = midnightNavy,
            teksNilai = { "${HitungLaporan.formatJumlah(it.nilai)} ${it.keterangan}" },
            teksSub = { "${it.jumlahCatatan} catatan" }
        )

        Text(
            text = "Laba/rugi = total penjualan dikurangi total pembelian pakan pada bulan yang dipilih.",
            fontSize = 11.sp,
            color = textGray
        )
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun KartuLabaRugi(laporan: LaporanKeuangan) {
    val untung = laporan.labaRugi >= 0
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = midnightNavy)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column {
                Text(
                    text = if (untung) "Laba bulan ini" else "Rugi bulan ini",
                    fontSize = 13.sp,
                    color = textMutedBanner
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${if (untung) "" else "- "}Rp ${abs(laporan.labaRugi).toRupiah()}",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (untung) Color.White else merah
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                KotakAngka(
                    nilai = "Rp ${laporan.totalPemasukan.toRupiah()}",
                    label = "Pemasukan • ${laporan.jumlahTransaksi} transaksi",
                    warna = tealAccent,
                    modifier = Modifier.weight(1f)
                )
                KotakAngka(
                    nilai = "Rp ${laporan.totalPengeluaranPakan.toRupiah()}",
                    label = "Pakan • ${laporan.jumlahPembelianPakan} pembelian",
                    warna = merah,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun KotakAngka(nilai: String, label: String, warna: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = innerCardNavy)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(nilai, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = warna, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(modifier = Modifier.height(3.dp))
            Text(label, fontSize = 11.sp, color = textMutedBanner)
        }
    }
}

/** Grafik batang 6 bulan: hijau = pemasukan, merah = pengeluaran pakan. Ketuk batang untuk pindah bulan. */
@Composable
private fun KartuTren(laporan: LaporanKeuangan, onPilihBulan: (String) -> Unit) {
    val maks = laporan.tren.maxOfOrNull { maxOf(it.pemasukan, it.pengeluaran) } ?: 0.0
    val tinggiMaks = 90

    fun tinggi(nilai: Double): Int =
        if (maks > 0) (4 + (tinggiMaks - 4) * (nilai / maks)).toInt() else 4

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, borderCol)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Tren 6 Bulan Terakhir", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = textDark)
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Legenda(tealAccent, "Pemasukan")
                Legenda(merah, "Pengeluaran pakan")
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                laporan.tren.forEach { rekap ->
                    val dipilih = rekap.bulan == laporan.bulan
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (dipilih) Color(0xFFE6FAF7) else Color.Transparent)
                            .clickable { onPilihBulan(rekap.bulan) }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            Box(
                                modifier = Modifier
                                    .width(12.dp)
                                    .height(tinggi(rekap.pemasukan).dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(tealAccent)
                            )
                            Box(
                                modifier = Modifier
                                    .width(12.dp)
                                    .height(tinggi(rekap.pengeluaran).dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(merah)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = BulanUtil.tampilSingkat(rekap.bulan),
                            fontSize = 11.sp,
                            color = if (dipilih) textDark else textGray,
                            fontWeight = if (dipilih) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Legenda(warna: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(3.dp)).background(warna))
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, fontSize = 11.sp, color = textGray)
    }
}

@Composable
private fun KartuRincian(
    judul: String,
    kosong: String,
    rincian: List<RincianLaporan>,
    warnaNilai: Color,
    teksNilai: (RincianLaporan) -> String,
    teksSub: (RincianLaporan) -> String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, borderCol)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(judul, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = textDark)
            if (rincian.isEmpty()) {
                Text(kosong, fontSize = 13.sp, color = textGray)
            } else {
                rincian.forEachIndexed { index, baris ->
                    if (index > 0) HorizontalDivider(color = borderCol)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(baris.nama, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = textDark)
                            Text(teksSub(baris), fontSize = 12.sp, color = textGray)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(teksNilai(baris), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = warnaNilai)
                    }
                }
            }
        }
    }
}
