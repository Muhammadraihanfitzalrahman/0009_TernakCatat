package com.example.ternakcatat.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakcatat.view.route.DestinasiDetailTernak
import com.example.ternakcatat.viewmodel.DetailTernak
import com.example.ternakcatat.viewmodel.DetailViewModel
import com.example.ternakcatat.viewmodel.ItemDetailUiState
import com.example.ternakcatat.viewmodel.PenyediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanDetailTernak(
    navigateToEditItem: (Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    var deleteConfirmationRequired by remember { mutableStateOf(false) }

    val lightBg = Color(0xFFF4F6F9)
    val textDark = Color(0xFF0F172A)
    val tealAccent = Color(0xFF00BFA5)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(DestinasiDetailTernak.titleRes, fontWeight = FontWeight.Bold, color = textDark) },
                navigationIcon = {
                    IconButton(onClick = navigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = textDark)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    val detail = (uiState as? ItemDetailUiState.Success)?.detailTernak
                    if (detail != null) {
                        navigateToEditItem(detail.id)
                    }
                },
                containerColor = tealAccent,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Edit, contentDescription = "Edit Ternak")
            }
        },
        containerColor = lightBg
    ) { innerPadding ->
        Column(
            modifier = modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            when (uiState) {
                is ItemDetailUiState.Loading -> CircularProgressIndicator(color = tealAccent)
                is ItemDetailUiState.Success -> {
                    val ternak = (uiState as ItemDetailUiState.Success).detailTernak
                    ItemDetailBody(
                        detailTernak = ternak,
                        onDelete = { deleteConfirmationRequired = true }
                    )
                }
            }
        }

        if (deleteConfirmationRequired) {
            DeleteConfirmationDialog(
                onDeleteConfirm = {
                    deleteConfirmationRequired = false
                    viewModel.deleteItem {
                        navigateBack()
                    }
                },
                onDeleteCancel = { deleteConfirmationRequired = false }
            )
        }
    }
}

@Composable
fun ItemDetailBody(
    detailTernak: DetailTernak,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardBg = Color(0xFFFFFFFF)
    val borderCol = Color(0xFFE2E8F0)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            border = BorderStroke(1.dp, borderCol)
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ComponentDetailRow(label = "Kode Ternak", value = detailTernak.kode)
                HorizontalDivider(color = borderCol)
                ComponentDetailRow(label = "Jenis", value = detailTernak.jenis)
                HorizontalDivider(color = borderCol)
                ComponentDetailRow(label = "Umur", value = "${detailTernak.umurBulan} Bulan")
                HorizontalDivider(color = borderCol)
                ComponentDetailRow(label = "Berat", value = "${detailTernak.beratKg} Kg")
                HorizontalDivider(color = borderCol)
                ComponentDetailRow(label = "Status Kesehatan", value = detailTernak.statusKesehatan)
            }
        }

    OutlinedButton(
            onClick = onDelete,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF5350)),
            border = BorderStroke(1.dp, Color(0xFFEF5350))
        ) {
            Text("Hapus Data Ternak", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ComponentDetailRow(label: String, value: String) {
    val textBlack = Color(0xFF000000)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontWeight = FontWeight.SemiBold, color = textBlack, fontSize = 14.sp)
        Text(text = value, fontWeight = FontWeight.ExtraBold, color = textBlack, fontSize = 14.sp)
    }
}

@Composable
fun DeleteConfirmationDialog(
    onDeleteConfirm: () -> Unit,
    onDeleteCancel: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { },
        title = { Text("Hapus Ternak") },
        text = { Text("Apakah Anda yakin ingin menghapus data ternak ini secara permanen?") },
        dismissButton = {
            TextButton(onClick = onDeleteCancel) { Text("Batal") }
        },
        confirmButton = {
            Button(
                onClick = onDeleteConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF5350))
            ) { Text("Hapus", color = Color.White) }
        }
    )
}
