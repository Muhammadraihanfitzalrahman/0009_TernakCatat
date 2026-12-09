package com.example.ternakcatat.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakcatat.backend.RepositoriTernak
import com.example.ternakcatat.view.route.DestinasiDetailTernak
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface ItemDetailUiState {
    data class Success(val detailTernak: DetailTernak) : ItemDetailUiState
    object Loading : ItemDetailUiState
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoriTernak: RepositoriTernak
) : ViewModel() {

    private val ternakId: Int = checkNotNull(savedStateHandle[DestinasiDetailTernak.ternakIdArg])

    val uiState: StateFlow<ItemDetailUiState> = repositoriTernak.getTernakStream(ternakId)
        .map {
            if (it != null) {
                ItemDetailUiState.Success(detailTernak = it.toDetailTernak())
            } else {
                ItemDetailUiState.Loading
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ItemDetailUiState.Loading
        )

    fun deleteItem(onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                repositoriTernak.deleteTernakById(ternakId)
                onSuccess()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
