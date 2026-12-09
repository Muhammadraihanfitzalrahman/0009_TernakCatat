package com.example.ternakcatat.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakcatat.backend.RepositoriTernak
import com.example.ternakcatat.view.route.DestinasiEditTernak
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoriTernak: RepositoriTernak
) : ViewModel() {

    var ternakUiState by mutableStateOf(UIStateTernak())
        private set

    private val ternakId: Int = checkNotNull(savedStateHandle[DestinasiEditTernak.ternakIdArg])

    init {
        viewModelScope.launch {
            ternakUiState = repositoriTernak.getTernakStream(ternakId)
                .filterNotNull()
                .first()
                .toUIStateTernak(true)
        }
    }

    suspend fun updateTernak() {
        if (validateInput(ternakUiState.detailTernak)) {
            repositoriTernak.updateTernak(ternakUiState.detailTernak.toTernak())
        }
    }

    fun updateUiState(detailTernak: DetailTernak) {
        ternakUiState = UIStateTernak(
            detailTernak = detailTernak,
            isEntryValid = validateInput(detailTernak)
        )
    }

    private fun validateInput(uiState: DetailTernak = ternakUiState.detailTernak): Boolean =
        uiState.isValid()
}

fun com.example.ternakcatat.backend.Ternak.toUIStateTernak(isEntryValid: Boolean = false): UIStateTernak = UIStateTernak(
    detailTernak = this.toDetailTernak(),
    isEntryValid = isEntryValid
)
