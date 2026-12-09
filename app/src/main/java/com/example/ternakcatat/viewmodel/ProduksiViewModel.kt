package com.example.ternakcatat.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakcatat.backend.Produksi
import com.example.ternakcatat.backend.RepositoriTernak
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface ProduksiUiState {
    data class Success(val listProduksi: List<Produksi>) : ProduksiUiState
    object Loading : ProduksiUiState
}

class ProduksiViewModel(private val repositoriTernak: RepositoriTernak) : ViewModel() {

    val produksiUiState: StateFlow<ProduksiUiState> = repositoriTernak.getAllProduksiStream()
        .map { ProduksiUiState.Success(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ProduksiUiState.Loading
        )

    fun tambahProduksi(produksi: Produksi) {
        viewModelScope.launch {
            repositoriTernak.insertProduksi(produksi)
        }
    }

    fun ubahProduksi(produksi: Produksi) {
        viewModelScope.launch {
            repositoriTernak.updateProduksi(produksi)
        }
    }

    fun hapusProduksi(id: Int) {
        viewModelScope.launch {
            try {
                repositoriTernak.deleteProduksiById(id)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
