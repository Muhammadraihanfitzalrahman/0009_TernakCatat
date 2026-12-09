package com.example.ternakcatat.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakcatat.backend.Penjualan
import com.example.ternakcatat.backend.RepositoriTernak
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface PenjualanUiState {
    data class Success(val listPenjualan: List<Penjualan>) : PenjualanUiState
    object Loading : PenjualanUiState
}

class PenjualanViewModel(private val repositoriTernak: RepositoriTernak) : ViewModel() {

    val penjualanUiState: StateFlow<PenjualanUiState> = repositoriTernak.getAllPenjualanStream()
        .map { PenjualanUiState.Success(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = PenjualanUiState.Loading
        )

    fun tambahPenjualan(penjualan: Penjualan) {
        viewModelScope.launch {
            repositoriTernak.insertPenjualan(penjualan)
        }
    }

    fun ubahPenjualan(penjualan: Penjualan) {
        viewModelScope.launch {
            repositoriTernak.updatePenjualan(penjualan)
        }
    }

    fun hapusPenjualan(id: Int) {
        viewModelScope.launch {
            try {
                repositoriTernak.deletePenjualanById(id)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
