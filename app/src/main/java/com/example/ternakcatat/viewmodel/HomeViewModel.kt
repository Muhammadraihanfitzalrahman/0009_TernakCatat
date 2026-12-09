package com.example.ternakcatat.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakcatat.backend.RepositoriTernak
import com.example.ternakcatat.backend.TanggalUtil
import com.example.ternakcatat.backend.Ternak
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/** Total penjualan pada satu hari, untuk grafik 7 hari terakhir. */
data class PenjualanHarian(
    val tanggal: String,     // yyyy-MM-dd
    val labelHari: String,   // Sen, Sel, ...
    val total: Double
)

data class HomeFinancialSummary(
    val listTernak: List<Ternak> = emptyList(),
    /** Total penjualan bulan berjalan. */
    val totalPenjualan: Double = 0.0,
    /** Total pembelian pakan bulan berjalan (stok dibeli x harga per kg). */
    val totalBiayaPakan: Double = 0.0,
    /** Penjualan bulan ini dikurangi pembelian pakan bulan ini. */
    val labaKasar: Double = 0.0,
    /** 7 hari terakhir, urut dari yang paling lama sampai hari ini. */
    val penjualanHarian: List<PenjualanHarian> = emptyList(),
    val namaBulan: String = ""
)

sealed interface HomeUiState {
    data class Success(val summary: HomeFinancialSummary) : HomeUiState
    object Loading : HomeUiState
}

class HomeViewModel(private val repositoriTernak: RepositoriTernak) : ViewModel() {

    val homeUiState: StateFlow<HomeUiState> = combine(
        repositoriTernak.getAllTernakStream(),
        repositoriTernak.getAllPakanStream(),
        repositoriTernak.getAllProduksiStream(),
        repositoriTernak.getAllPenjualanStream()
    ) { ternakList, pakanList, _, jualList ->
        val totalPenjualan = jualList
            .filter { TanggalUtil.isBulanIni(it.tanggal) }
            .sumOf { it.totalHarga }
        val totalBiayaPakan = pakanList
            .filter { TanggalUtil.isBulanIni(it.tanggal) }
            .sumOf { it.stokKg * it.hargaPerKg }

        // Kelompokkan penjualan per tanggal, lalu ambil 7 hari terakhir (hari tanpa transaksi = 0)
        val penjualanPerTanggal = jualList
            .groupBy { it.tanggal.trim() }
            .mapValues { (_, list) -> list.sumOf { it.totalHarga } }
        val penjualanHarian = (6 downTo 0).map { n ->
            val tgl = TanggalUtil.hariLalu(n)
            PenjualanHarian(
                tanggal = tgl,
                labelHari = TanggalUtil.namaHariSingkat(tgl),
                total = penjualanPerTanggal[tgl] ?: 0.0
            )
        }

        HomeUiState.Success(
            HomeFinancialSummary(
                listTernak = ternakList,
                totalPenjualan = totalPenjualan,
                totalBiayaPakan = totalBiayaPakan,
                labaKasar = totalPenjualan - totalBiayaPakan,
                penjualanHarian = penjualanHarian,
                namaBulan = TanggalUtil.namaBulanIni()
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState.Loading
    )

    fun hapusSemuaData() {
        viewModelScope.launch {
            repositoriTernak.deleteAllData()
        }
    }
}
