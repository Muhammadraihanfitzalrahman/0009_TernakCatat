package com.example.ternakcatat.view

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakcatat.view.route.DestinasiEditTernak
import com.example.ternakcatat.viewmodel.EditViewModel
import com.example.ternakcatat.viewmodel.PenyediaViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanEditTernak(
    navigateBack: () -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    var isSaving by remember { mutableStateOf(false) }

    val lightBg = Color(0xFFF4F6F9)
    val textDark = Color(0xFF0F172A)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(DestinasiEditTernak.titleRes, fontWeight = FontWeight.Bold, color = textDark) },
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = textDark)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = lightBg
    ) { innerPadding ->
        EntryBody(
            uiStateTernak = viewModel.ternakUiState,
            onTernakValueChange = viewModel::updateUiState,
            onSaveClick = {
                // Cegah klik ganda: tanpa ini navigateBack() bisa terpanggil dua kali
                // sehingga halaman Home ikut ter-pop dan layar menjadi kosong.
                if (!isSaving) {
                    isSaving = true
                    coroutineScope.launch {
                        viewModel.updateTernak()
                        navigateBack()
                    }
                }
            },
            modifier = modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
        )
    }
}
