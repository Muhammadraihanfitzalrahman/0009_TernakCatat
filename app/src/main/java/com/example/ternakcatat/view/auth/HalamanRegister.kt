package com.example.ternakcatat.view.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ternakcatat.backend.AuthStore

@Composable
fun HalamanRegister(
    onNavigateBack: () -> Unit,
    onRegisterSuccess: () -> Unit
) {
    val context = LocalContext.current
    var selectedRole by remember { mutableStateOf("Admin") }
    var namaLengkap by remember { mutableStateOf("") }
    var emailOrHp by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var showErrorDialog by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }

    val darkBg = Color(0xFF0C1E30)
    val tealAccent = Color(0xFF00BFA5)
    val textLight = Color(0xFFFFFFFF)
    val textMuted = Color(0xFF94A3B8)
    val fieldBg = Color(0xFF142C44)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(darkBg)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.clickable { onNavigateBack() },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = tealAccent)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Kembali", color = tealAccent, fontWeight = FontWeight.Bold)
        }

        Column {
            Text(
                text = "Buat akun baru",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = textLight
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Mulai catat peternakanmu dalam beberapa menit.",
                fontSize = 14.sp,
                color = textMuted
            )
        }

        // Role Selector Segmented Control
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedRole == "Admin",
                onClick = { selectedRole = "Admin" },
                label = { Text("👑 Admin (Pemilik)", fontWeight = FontWeight.Bold) },
                modifier = Modifier.weight(1f),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = fieldBg,
                    labelColor = textLight,
                    selectedContainerColor = tealAccent,
                    selectedLabelColor = Color.White
                )
            )
            FilterChip(
                selected = selectedRole == "User",
                onClick = { selectedRole = "User" },
                label = { Text("🧑‍🌾 User (Pekerja)", fontWeight = FontWeight.Bold) },
                modifier = Modifier.weight(1f),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = fieldBg,
                    labelColor = textLight,
                    selectedContainerColor = tealAccent,
                    selectedLabelColor = Color.White
                )
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Input Fields
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Nama lengkap", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = textLight)
                OutlinedTextField(
                    value = namaLengkap,
                    onValueChange = { namaLengkap = it },
                    placeholder = { Text("Contoh: M.Raihan F.R", color = Color.Gray) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = tealAccent,
                        unfocusedBorderColor = Color(0xFF1E3954),
                        focusedTextColor = textLight,
                        unfocusedTextColor = textLight,
                        focusedContainerColor = fieldBg,
                        unfocusedContainerColor = fieldBg
                    ),
                    singleLine = true
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Email atau No. HP", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = textLight)
                OutlinedTextField(
                    value = emailOrHp,
                    onValueChange = { emailOrHp = it },
                    placeholder = { Text("nama@email.com", color = Color.Gray) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = tealAccent,
                        unfocusedBorderColor = Color(0xFF1E3954),
                        focusedTextColor = textLight,
                        unfocusedTextColor = textLight,
                        focusedContainerColor = fieldBg,
                        unfocusedContainerColor = fieldBg
                    ),
                    singleLine = true
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Kata sandi", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = textLight)
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = { Text("Minimal 6 karakter", color = Color.Gray) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        TextButton(onClick = { passwordVisible = !passwordVisible }) {
                            Text(if (passwordVisible) "Sembunyikan" else "Lihat", color = tealAccent, fontSize = 12.sp)
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = tealAccent,
                        unfocusedBorderColor = Color(0xFF1E3954),
                        focusedTextColor = textLight,
                        unfocusedTextColor = textLight,
                        focusedContainerColor = fieldBg,
                        unfocusedContainerColor = fieldBg
                    ),
                    singleLine = true
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                val berhasil = AuthStore.daftar(
                    context = context,
                    emailOrHp = emailOrHp,
                    password = password,
                    namaLengkap = namaLengkap,
                    isAdmin = (selectedRole == "Admin")
                )
                if (berhasil) {
                    showSuccessDialog = true
                } else {
                    showErrorDialog = true
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = tealAccent)
        ) {
            Text("Daftar", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Pendaftaran Berhasil!") },
            text = { Text("Akun Anda berhasil didaftarkan.") },
            confirmButton = {
                Button(
                    onClick = {
                        showSuccessDialog = false
                        onRegisterSuccess()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = tealAccent)
                ) {
                    Text("OK", color = Color.White)
                }
            }
        )
    }

    if (showErrorDialog) {
        AlertDialog(
            onDismissRequest = { showErrorDialog = false },
            title = { Text("Pendaftaran Gagal") },
            text = { Text("Mohon isi Email/No. HP dengan benar dan Kata sandi minimal 6 karakter.") },
            confirmButton = {
                Button(
                    onClick = { showErrorDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = tealAccent)
                ) {
                    Text("OK", color = Color.White)
                }
            }
        )
    }
}
