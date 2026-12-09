package com.example.ternakcatat.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakcatat.backend.Pakan
import com.example.ternakcatat.backend.RepositoriTernak
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface PakanUiState {
    data class Success(val listPakan: List<Pakan>) : PakanUiState
    object Loading : PakanUiState
}

class PakanViewModel(private val repositoriTernak: RepositoriTernak) : ViewModel() {

    val pakanUiState: StateFlow<PakanUiState> = repositoriTernak.getAllPakanStream()
        .map { PakanUiState.Success(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = PakanUiState.Loading
        )

    fun tambahPakan(pakan: Pakan) {
        viewModelScope.launch {
            repositoriTernak.insertPakan(pakan)
        }
    }

    fun ubahPakan(pakan: Pakan) {
        viewModelScope.launch {
            repositoriTernak.updatePakan(pakan)
        }
    }

    fun hapusPakan(id: Int) {
        viewModelScope.launch {
            try {
                repositoriTernak.deletePakanById(id)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
