package com.example.ternakcatat.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakcatat.view.route.DestinasiEntry
import com.example.ternakcatat.viewmodel.DetailTernak
import com.example.ternakcatat.viewmodel.EntryViewModel
import com.example.ternakcatat.viewmodel.PenyediaViewModel
import com.example.ternakcatat.viewmodel.UIStateTernak
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanEntry(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    var isSaving by remember { mutableStateOf(false) }

    val lightBg = Color(0xFFF4F6F9)
    val textDark = Color(0xFF0F172A)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(DestinasiEntry.titleRes, fontWeight = FontWeight.Bold, color = textDark) },
                navigationIcon = {
                    IconButton(onClick = navigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = textDark)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = lightBg
    ) { innerPadding ->
        EntryBody(
            uiStateTernak = viewModel.uiStateTernak,
            onTernakValueChange = viewModel::updateUiState,
            onSaveClick = {
                // Cegah klik ganda: tanpa ini navigateBack() bisa terpanggil dua kali
                // sehingga halaman Home ikut ter-pop dan layar menjadi kosong.
                if (!isSaving) {
                    isSaving = true
                    coroutineScope.launch {
                        viewModel.saveTernak()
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

@Composable
fun EntryBody(
    uiStateTernak: UIStateTernak,
    onTernakValueChange: (DetailTernak) -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tealAccent = Color(0xFF00BFA5)

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.padding(16.dp)
    ) {
        FormInput(
            detailTernak = uiStateTernak.detailTernak,
            onValueChange = onTernakValueChange,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = onSaveClick,
            enabled = uiStateTernak.isEntryValid,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = tealAccent,
                disabledContainerColor = Color(0xFFCBD5E1)
            )
        ) {
            Text("Simpan Ternak", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@Composable
fun FormInput(
    detailTernak: DetailTernak,
    modifier: Modifier = Modifier,
    onValueChange: (DetailTernak) -> Unit = {}
) {
    val tealAccent = Color(0xFF00BFA5)
    val textDark = Color(0xFF0F172A)
    val textGray = Color(0xFF64748B)

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = tealAccent,
        unfocusedBorderColor = Color(0xFFE2E8F0),
        focusedLabelColor = tealAccent,
        unfocusedLabelColor = textGray,
        focusedTextColor = textDark,
        unfocusedTextColor = textDark,
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White
    )

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = detailTernak.kode,
            onValueChange = { onValueChange(detailTernak.copy(kode = it)) },
            label = { Text("Kode / Tag Ternak (Cth: SAPI-001)") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = textFieldColors,
            singleLine = true
        )
        OutlinedTextField(
            value = detailTernak.jenis,
            onValueChange = { onValueChange(detailTernak.copy(jenis = it)) },
            label = { Text("Jenis Ternak (Sapi / Kambing / Domba)") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = textFieldColors,
            singleLine = true
        )
        OutlinedTextField(
            value = detailTernak.umurBulan,
            onValueChange = { onValueChange(detailTernak.copy(umurBulan = it)) },
            label = { Text("Umur (Bulan)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = textFieldColors,
            singleLine = true
        )
        OutlinedTextField(
            value = detailTernak.beratKg,
            onValueChange = { onValueChange(detailTernak.copy(beratKg = it)) },
            label = { Text("Berat (Kg)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = textFieldColors,
            singleLine = true
        )
        OutlinedTextField(
            value = detailTernak.statusKesehatan,
            onValueChange = { onValueChange(detailTernak.copy(statusKesehatan = it)) },
            label = { Text("Status Kesehatan (Sehat / Perlu Perhatian / Kritis)") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = textFieldColors,
            singleLine = true
        )
    }
}
