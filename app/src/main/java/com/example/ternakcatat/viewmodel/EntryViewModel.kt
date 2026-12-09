package com.example.ternakcatat.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.ternakcatat.backend.RepositoriTernak
import com.example.ternakcatat.backend.Ternak

class EntryViewModel(private val repositoriTernak: RepositoriTernak) : ViewModel() {

    var uiStateTernak by mutableStateOf(UIStateTernak())
        private set

    fun updateUiState(detailTernak: DetailTernak) {
        uiStateTernak = UIStateTernak(
            detailTernak = detailTernak,
            isEntryValid = validateInput(detailTernak)
        )
    }

    suspend fun saveTernak() {
        if (validateInput()) {
            repositoriTernak.insertTernak(uiStateTernak.detailTernak.toTernak())
        }
    }

    private fun validateInput(uiState: DetailTernak = uiStateTernak.detailTernak): Boolean =
        uiState.isValid()
}

/**
 * Umur & berat harus berupa angka yang valid (bukan sekadar tidak kosong),
 * supaya input seperti "abc" tidak diam-diam tersimpan sebagai 0.
 */
fun DetailTernak.isValid(): Boolean {
    val umur = umurBulan.trim().toIntOrNull()
    val berat = beratKg.trim().replace(',', '.').toDoubleOrNull()
    return kode.isNotBlank() && jenis.isNotBlank() && statusKesehatan.isNotBlank() &&
        umur != null && umur >= 0 &&
        berat != null && berat > 0
}

data class UIStateTernak(
    val detailTernak: DetailTernak = DetailTernak(),
    val isEntryValid: Boolean = false
)

data class DetailTernak(
    val id: Int = 0,
    val kode: String = "",
    val jenis: String = "",
    val umurBulan: String = "",
    val beratKg: String = "",
    val statusKesehatan: String = "Sehat"
)

fun DetailTernak.toTernak(): Ternak = Ternak(
    id = id,
    kode = kode.trim(),
    jenis = jenis.trim(),
    umurBulan = umurBulan.trim().toIntOrNull() ?: 0,
    beratKg = beratKg.trim().replace(',', '.').toDoubleOrNull() ?: 0.0,
    statusKesehatan = statusKesehatan.trim()
)

fun Ternak.toDetailTernak(): DetailTernak = DetailTernak(
    id = id,
    kode = kode,
    jenis = jenis,
    umurBulan = umurBulan.toString(),
    beratKg = beratKg.toString(),
    statusKesehatan = statusKesehatan
)
