package com.example.ternakcatat.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakcatat.R
import com.example.ternakcatat.ui.screens.AccountScreen
import com.example.ternakcatat.viewmodel.HomeFinancialSummary
import com.example.ternakcatat.viewmodel.HomeUiState
import com.example.ternakcatat.viewmodel.HomeViewModel
import com.example.ternakcatat.viewmodel.PenyediaViewModel
import java.text.NumberFormat
import java.util.Locale


fun Number.toRupiah(): String {
    val formatter = NumberFormat.getNumberInstance(Locale.Builder().setLanguage("id").setRegion("ID").build())
    return formatter.format(this.toLong())
}

/**
 * Mengelompokkan status kesehatan menjadi "Sehat", "Perhatian", atau "Kritis".
 * Kata kunci kritis/perhatian dicek lebih dulu, karena misalnya "Tidak Sehat"
 * juga mengandung kata "sehat".
 */
fun kategoriStatus(status: String): String {
    val s = status.lowercase().trim()
    return when {
        s.contains("kritis") || s.contains("sakit") || s.contains("darurat") || s.contains("tidak sehat") -> "Kritis"
        s.contains("perhatian") || s.contains("sedang") || s.contains("perlu") -> "Perhatian"
        s.contains("sehat") -> "Sehat"
        else -> "Kritis"
    }
}

fun warnaStatus(status: String): Color = when (kategoriStatus(status)) {
    "Sehat" -> Color(0xFF00BFA5)
    "Perhatian" -> Color(0xFFF59E0B)
    else -> Color(0xFFEF5350)
}

@Composable
fun HalamanHome(
    initialIsAdmin: Boolean = true,
    onLogout: () -> Unit = {},
    navigateToItemEntry: () -> Unit,
    onDetailClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    navigateToLaporan: () -> Unit = {},
    viewModel: HomeViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val homeUiState by viewModel.homeUiState.collectAsState()
    // rememberSaveable agar tab tidak kembali ke Beranda setelah membuka Detail/Tambah lalu kembali
    var selectedBottomTab by rememberSaveable { mutableIntStateOf(0) }
    val currentIsAdmin = initialIsAdmin

    val lightBg = Color(0xFFF4F6F9)
    val darkNavy = Color(0xFF0C1E30)

    val summary = (homeUiState as? HomeUiState.Success)?.summary ?: HomeFinancialSummary()

    // Filter nav items based on Admin vs User (Pekerja)
    val navItems = if (currentIsAdmin) {
        listOf(
            Triple("Beranda", Icons.Default.Home, 0),
            Triple("Ternak", Icons.Default.Pets, 1),
            Triple("Pakan", Icons.Default.Restaurant, 2),
            Triple("Produksi", Icons.Default.Category, 3),
            Triple("Jual", Icons.Default.Payments, 4),
            Triple("Akun", Icons.Default.Person, 5)
        )
    } else {
        listOf(
            Triple("Beranda", Icons.Default.Home, 0),
            Triple("Ternak", Icons.Default.Pets, 1),
            Triple("Pakan", Icons.Default.Restaurant, 2),
            Triple("Akun", Icons.Default.Person, 3)
        )
    }

    // Reset selected tab if out of bounds for User role
    if (!currentIsAdmin && selectedBottomTab > 3) {
        selectedBottomTab = 0
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                contentColor = darkNavy,
                tonalElevation = 8.dp
            ) {
                navItems.forEach { (label, icon, index) ->
                    NavigationBarItem(
                        icon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                modifier = Modifier.size(22.dp)
                            )
                        },
                        label = {
                            Text(
                                text = label,
                                fontSize = 10.sp,
                                fontWeight = if (selectedBottomTab == index) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        selected = selectedBottomTab == index,
                        onClick = { selectedBottomTab = index },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = darkNavy,
                            selectedTextColor = darkNavy,
                            unselectedIconColor = Color(0xFF64748B),
                            unselectedTextColor = Color(0xFF64748B),
                            indicatorColor = Color(0xFFE2E8F0)
                        )
                    )
                }
            }
        },
        containerColor = lightBg
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            if (currentIsAdmin) {
                when (selectedBottomTab) {
                    0 -> BerandaContent(
                        summary = summary,
                        isAdmin = true,
                        onHapusSemuaData = { viewModel.hapusSemuaData() },
                        onDetailClick = onDetailClick,
                        onLaporanClick = navigateToLaporan,
                        modifier = modifier
                    )
                    1 -> TernakContent(
                        summary = summary,
                        navigateToItemEntry = navigateToItemEntry,
                        onDetailClick = onDetailClick
                    )
                    2 -> HalamanPakan()
                    3 -> HalamanProduksi()
                    4 -> HalamanPenjualan()
                    5 -> AccountScreen(
                        isAdmin = true,
                        onLogout = onLogout
                    )
                }
            } else {
                when (selectedBottomTab) {
                    0 -> BerandaContent(
                        summary = summary,
                        isAdmin = false,
                        onHapusSemuaData = { viewModel.hapusSemuaData() },
                        onDetailClick = onDetailClick,
                        modifier = modifier
                    )
                    1 -> TernakContent(
                        summary = summary,
                        navigateToItemEntry = navigateToItemEntry,
                        onDetailClick = onDetailClick
                    )
                    2 -> HalamanPakan()
                    3 -> AccountScreen(
                        isAdmin = false,
                        onLogout = onLogout
                    )
                }
            }
        }
    }
}

@Composable
fun BerandaContent(
    summary: HomeFinancialSummary,
    isAdmin: Boolean,
    onHapusSemuaData: () -> Unit,
    onDetailClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onLaporanClick: () -> Unit = {}
) {
    val scrollState = rememberScrollState()
    var showDeleteAllDialog by remember { mutableStateOf(false) }

    val lightBg = Color(0xFFF4F6F9)
    val midnightNavy = Color(0xFF0C1E30)
    val innerCardNavy = Color(0xFF142C44)
    val tealAccent = Color(0xFF00BFA5)
    val textLight = Color(0xFFFFFFFF)
    val textMutedBanner = Color(0xFF94A3B8)
    val textDark = Color(0xFF0F172A)
    val textGray = Color(0xFF64748B)

    val listTernak = summary.listTernak

    // Grafik 7 hari terakhir dari data penjualan asli di database.
    // Tinggi batang = penjualan hari itu dibanding hari dengan penjualan tertinggi.
    val penjualanHarian = summary.penjualanHarian
    val maxHarian = penjualanHarian.maxOfOrNull { it.total } ?: 0.0
    val daysData = penjualanHarian.map { hari ->
        val rasio = if (maxHarian > 0) (hari.total / maxHarian).toFloat() else 0f
        // minimal 0.08 supaya hari tanpa penjualan tetap terlihat sebagai batang tipis
        Triple(hari.labelHari, 0.08f + 0.92f * rasio, hari.total)
    }

    // Default memilih hari ini (batang paling kanan)
    var selectedDayIndex by rememberSaveable { mutableIntStateOf(6) }
    val selectedDay = daysData.getOrNull(selectedDayIndex) ?: daysData.lastOrNull()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(lightBg)
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Main Top Card Banner (Deep Midnight Navy)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(elevation = 6.dp, shape = RoundedCornerShape(24.dp), spotColor = midnightNavy),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = midnightNavy)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header Brand
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.logo_ternakcatat),
                            contentDescription = "Logo TernakCatat",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "TernakCatat",
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = textLight
                        )
                    }

                    // Role Badge & Online Chip
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFF16324D),
                        border = BorderStroke(1.dp, Color(0xFF2A5075))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isAdmin) "Admin" else "User",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = textLight
                            )
                        }
                    }
                }

                // Summary Subtitle & Main Stat
                Column {
                    Text(
                        text = if (isAdmin) "Selamat datang Admin (Pemilik)" else "Selamat datang User (Pekerja)",
                        fontSize = 13.sp,
                        color = textMutedBanner
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isAdmin) "Rp ${summary.labaKasar.toRupiah()}" else "Akses Petugas Kandang",
                        fontSize = if (isAdmin) 32.sp else 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = textLight
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isAdmin) "Laba kasar ${summary.namaBulan} (penjualan dikurangi pembelian pakan)" else "Fokus pencatatan ternak & pakan harian",
                        fontSize = 12.sp,
                        color = textMutedBanner
                    )
                }

                HorizontalDivider(color = Color(0xFF1E3954), thickness = 1.dp)

                // 7 Days Sales Trend
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Penjualan 7 hari terakhir",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = textLight
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.Pets,
                                contentDescription = null,
                                tint = textLight,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        if (selectedDay != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = tealAccent
                            ) {
                                Text(
                                    text = "${selectedDay.first}: Rp ${selectedDay.third.toRupiah()}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = midnightNavy,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        daysData.forEachIndexed { idx, (day, heightRatio, _) ->
                            val isSelected = idx == selectedDayIndex
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { selectedDayIndex = idx }
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(32.dp)
                                        .height((32 * heightRatio).dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isSelected) tealAccent else Color(0xFF1B3854))
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = day,
                                    fontSize = 11.sp,
                                    color = if (isSelected) tealAccent else textMutedBanner,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                // Metric Boxes Row (Hanya jika Admin)
                if (isAdmin) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = innerCardNavy)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "Rp ${summary.totalPenjualan.toRupiah()}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = tealAccent
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "Penjualan bulan ini",
                                    fontSize = 11.sp,
                                    color = textMutedBanner
                                )
                            }
                        }

                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = innerCardNavy)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "Rp ${summary.totalBiayaPakan.toRupiah()}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = Color(0xFFEF5350)
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "Pembelian pakan bulan ini",
                                    fontSize = 11.sp,
                                    color = textMutedBanner
                                )
                            }
                        }
                    }

                    Button(
                        onClick = onLaporanClick,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = tealAccent)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Assessment,
                            contentDescription = null,
                            tint = midnightNavy,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Lihat Laporan Keuangan", color = midnightNavy, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Stok Produk Section (Clean White Card)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Stok Produk & Ternak",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = textDark
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "${listTernak.size} Ekor",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = textDark
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Total Ternak Terdaftar di Room DB",
                            fontSize = 12.sp,
                            color = textGray
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, tealAccent)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = tealAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Aktif",
                                color = tealAccent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // Daftar Ternak Real-time dari Room DB (Clean White Cards)
        if (listTernak.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Daftar Ternak (Database)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = textDark
                    )
                    Text(
                        text = "${listTernak.size} Item",
                        fontSize = 12.sp,
                        color = textGray,
                        fontWeight = FontWeight.Medium
                    )
                }

                listTernak.forEach { ternak ->
                    val statusColor = warnaStatus(ternak.statusKesehatan)

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onDetailClick(ternak.id) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(midnightNavy),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Pets,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "${ternak.kode} (${ternak.jenis})",
                                        fontWeight = FontWeight.Bold,
                                        color = textDark,
                                        fontSize = 14.sp
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${ternak.umurBulan} bln • ${ternak.beratKg} kg",
                                        color = textGray,
                                        fontSize = 12.sp
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, statusColor)
                            ) {
                                Text(
                                    text = ternak.statusKesehatan,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = statusColor
                                )
                            }
                        }
                    }
                }
            }
        }

        // Footer Links (Hanya Admin yang bisa hapus semua data)
        if (isAdmin) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TextButton(onClick = { showDeleteAllDialog = true }) {
                    Text(
                        text = "Hapus Semua Data (Admin Only)",
                        color = Color(0xFF0284C7),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Data tersimpan aman secara lokal di Room Database.",
                    fontSize = 12.sp,
                    color = textGray
                )
            }
        }
    }

    if (showDeleteAllDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAllDialog = false },
            title = { Text("Hapus Semua Data") },
            text = { Text("Apakah Anda yakin ingin menghapus SELURUH data ternak, pakan, produksi, dan penjualan dari database?") },
            confirmButton = {
                Button(
                    onClick = {
                        onHapusSemuaData()
                        showDeleteAllDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF5350))
                ) {
                    Text("Hapus Semua", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAllDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
fun TernakContent(
    summary: HomeFinancialSummary,
    navigateToItemEntry: () -> Unit,
    onDetailClick: (Int) -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedFilter by rememberSaveable { mutableStateOf("Semua") }

    val lightBg = Color(0xFFF4F6F9)
    val midnightNavy = Color(0xFF0C1E30)
    val tealAccent = Color(0xFF00BFA5)
    val textDark = Color(0xFF0F172A)
    val textGray = Color(0xFF64748B)

    val listTernak = summary.listTernak.filter {
        val matchesSearch = it.kode.contains(searchQuery, ignoreCase = true) || it.jenis.contains(searchQuery, ignoreCase = true)
        val matchesFilter = when (selectedFilter) {
            "Sehat", "Perhatian", "Kritis" -> kategoriStatus(it.statusKesehatan) == selectedFilter
            else -> true
        }
        matchesSearch && matchesFilter
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = navigateToItemEntry,
                containerColor = tealAccent,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Ternak")
            }
        },
        containerColor = lightBg
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                Text(
                    text = "Daftar & Manajemen Ternak",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = textDark
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Kelola data kesehatan, umur, dan berat hewan ternak Anda",
                    fontSize = 13.sp,
                    color = textGray
                )
            }

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cari kode atau jenis ternak...", color = Color.Gray) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = tealAccent,
                    unfocusedBorderColor = Color(0xFFE2E8F0),
                    focusedTextColor = textDark,
                    unfocusedTextColor = textDark,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                singleLine = true
            )

            // Filter Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Semua", "Sehat", "Perhatian", "Kritis").forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.White,
                            labelColor = textDark,
                            selectedContainerColor = tealAccent,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            if (listTernak.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Tidak ada data ternak ditemukan", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(listTernak, key = { it.id }) { ternak ->
                        val statusColor = warnaStatus(ternak.statusKesehatan)

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onDetailClick(ternak.id) },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(midnightNavy),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Pets,
                                            contentDescription = null,
                                            tint = Color.White
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "Kode: ${ternak.kode}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = textDark
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "${ternak.jenis} • ${ternak.umurBulan} Bulan • ${ternak.beratKg} kg",
                                            fontSize = 12.sp,
                                            color = textGray
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, statusColor)
                                ) {
                                    Text(
                                        text = ternak.statusKesehatan,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = statusColor
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
