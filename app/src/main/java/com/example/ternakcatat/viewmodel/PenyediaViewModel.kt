package com.example.ternakcatat.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternakcatat.AplikasiTernak

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            HomeViewModel(aplikasiTernak().container.repositoriTernak)
        }
        initializer {
            PakanViewModel(aplikasiTernak().container.repositoriTernak)
        }
        initializer {
            ProduksiViewModel(aplikasiTernak().container.repositoriTernak)
        }
        initializer {
            PenjualanViewModel(aplikasiTernak().container.repositoriTernak)
        }
        initializer {
            LaporanViewModel(aplikasiTernak().container.repositoriTernak)
        }
        initializer {
            EntryViewModel(aplikasiTernak().container.repositoriTernak)
        }
        initializer {
            DetailViewModel(
                createSavedStateHandle(),
                aplikasiTernak().container.repositoriTernak
            )
        }
        initializer {
            EditViewModel(
                createSavedStateHandle(),
                aplikasiTernak().container.repositoriTernak
            )
        }
    }
}

fun CreationExtras.aplikasiTernak(): AplikasiTernak =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiTernak)
