package com.example.ternakcatat.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ternakcatat.R
import com.example.ternakcatat.backend.AuthStore


@Composable
fun AccountScreen(
    isAdmin: Boolean = true,
    onLogout: () -> Unit = {}
) {
    val lightBg = Color(0xFFF4F6F9)
    val midnightNavy = Color(0xFF0C1E30)
    val tealAccent = Color(0xFF00BFA5)
    val cardBg = Color(0xFFFFFFFF)
    val borderCol = Color(0xFFE2E8F0)
    val textDark = Color(0xFF0F172A)
    val textGray = Color(0xFF64748B)

    val context = LocalContext.current
    // Ambil nama & peternakan dari akun yang tersimpan (bukan teks hardcode)
    var profileName by remember { mutableStateOf(AuthStore.getName(context)) }
    var farmName by remember { mutableStateOf(AuthStore.getFarm(context)) }
    var editName by remember { mutableStateOf("") }
    var editFarm by remember { mutableStateOf("") }
    var showEditDialog by remember { mutableStateOf(false) }
    var dialogMessage by remember { mutableStateOf<String?>(null) }
    var showLogoutDialog by remember { mutableStateOf(false) }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(lightBg)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "Akun & Pengaturan",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = textDark
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (isAdmin) "Kelola profil peternakan dan sistem" else "Profil Akun Petugas Kandang",
                fontSize = 13.sp,
                color = textGray
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Profile Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    editName = profileName
                    editFarm = farmName
                    showEditDialog = true
                },
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            border = BorderStroke(1.dp, borderCol)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                            painter = painterResource(id = R.drawable.logo_ternakcatat),
                            contentDescription = "Foto Profil",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(midnightNavy)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = profileName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = textDark
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = farmName,
                            fontSize = 13.sp,
                            color = textGray
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, tealAccent)
                        ) {
                            Text(
                                text = if (isAdmin) "👑 Role: Admin (Pemilik)" else "🧑‍🌾 Role: User (Pekerja)",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = tealAccent
                            )
                        }
                    }
                }

                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit Profil",
                    tint = tealAccent,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Settings Items (Hanya tampil jika Admin)
        if (isAdmin) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                border = BorderStroke(1.dp, borderCol)
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    SettingItem(
                        icon = Icons.AutoMirrored.Filled.Help,
                        title = "Pusat Bantuan & Panduan Ternak",
                        onClick = { dialogMessage = "Hubungi support@ternakcatat.id untuk panduan lengkap UMKM." }
                    )
                    HorizontalDivider(color = borderCol)
                    SettingItem(
                        icon = Icons.Default.Info,
                        title = "Tentang Aplikasi TernakCatat v1.0",
                        onClick = { dialogMessage = "TernakCatat v1.0 - Solusi Digital Peternak Cerdas & Modern." }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Tombol Logout / Keluar
        OutlinedButton(
            onClick = { showLogoutDialog = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF5350)),
            border = BorderStroke(1.dp, Color(0xFFEF5350))
        ) {
            Icon(imageVector = Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Keluar Akun (Logout)", fontWeight = FontWeight.Bold)
        }
    }

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Profil Peternakan") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Nama Pengguna") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editFarm,
                        onValueChange = { editFarm = it },
                        label = { Text("Nama Peternakan") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        // Simpan permanen; tombol "Batal" sekarang benar-benar membatalkan perubahan
                        if (editName.isNotBlank()) profileName = editName.trim()
                        if (editFarm.isNotBlank()) farmName = editFarm.trim()
                        AuthStore.saveProfile(context, profileName, farmName)
                        showEditDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = tealAccent)
                ) {
                    Text("Simpan", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Keluar Akun") },
            text = { Text("Apakah Anda yakin ingin keluar dari sesi akun ini?") },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF5350))
                ) {
                    Text("Keluar", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (dialogMessage != null) {
        AlertDialog(
            onDismissRequest = { dialogMessage = null },
            title = { Text("Informasi Akun") },
            text = { Text(dialogMessage!!) },
            confirmButton = {
                Button(
                    onClick = { dialogMessage = null },
                    colors = ButtonDefaults.buttonColors(containerColor = tealAccent)
                ) {
                    Text("OK", color = Color.White)
                }
            }
        )
    }
}

@Composable
fun SettingItem(icon: ImageVector, title: String, onClick: () -> Unit) {
    val textDark = Color(0xFF0F172A)
    val textGray = Color(0xFF64748B)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, tint = Color(0xFF00BFA5))
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = textDark)
        }
        Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = textGray)
    }
}
