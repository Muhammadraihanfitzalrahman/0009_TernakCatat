package com.example.ternakcatat.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakcatat.backend.RepositoriTernak
import com.example.ternakcatat.backend.TanggalUtil
import kotlinx.coroutines.flow.*

sealed interface LaporanUiState {
    data class Success(val laporan: LaporanKeuangan) : LaporanUiState
    object Loading : LaporanUiState
}

class LaporanViewModel(repositoriTernak: RepositoriTernak) : ViewModel() {

    /** Bulan yang sedang dilihat ("yyyy-MM"); awalnya bulan berjalan. */
    private val bulanDipilih = MutableStateFlow(TanggalUtil.hariIni().take(7))

    val laporanUiState: StateFlow<LaporanUiState> = combine(
        bulanDipilih,
        repositoriTernak.getAllPakanStream(),
        repositoriTernak.getAllProduksiStream(),
        repositoriTernak.getAllPenjualanStream()
    ) { bulan, pakan, produksi, penjualan ->
        LaporanUiState.Success(HitungLaporan.hitung(bulan, pakan, produksi, penjualan))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LaporanUiState.Loading
    )

    fun bulanSebelumnya() = bulanDipilih.update { BulanUtil.geser(it, -1) }

    fun bulanBerikutnya() = bulanDipilih.update { BulanUtil.geser(it, 1) }

    fun pilihBulan(bulan: String) {
        bulanDipilih.value = bulan
    }
}
