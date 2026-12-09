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
fun HalamanLogin(
    onNavigateBack: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onLoginSuccess: (isAdmin: Boolean) -> Unit
) {
    val context = LocalContext.current
    var selectedRole by remember { mutableStateOf("Admin") }
    var emailOrHp by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var showErrorDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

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
                text = "Selamat datang kembali",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = textLight
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Masuk menggunakan akun yang telah terdaftar.",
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
                Text("Email atau No. HP", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = textLight)
                OutlinedTextField(
                    value = emailOrHp,
                    onValueChange = { emailOrHp = it },
                    placeholder = { Text(if (selectedRole == "Admin") "admin@gmail.com" else "user@gmail.com", color = Color.Gray) },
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Kata sandi", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = textLight)
                    TextButton(onClick = { /* Lupa sandi */ }) {
                        Text("Lupa kata sandi?", color = tealAccent, fontSize = 12.sp)
                    }
                }
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = { Text("Masukkan kata sandi", color = Color.Gray) },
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
                val isAdminSelected = (selectedRole == "Admin")

                if (AuthStore.cekLogin(context, emailOrHp, password, isAdminSelected)) {
                    onLoginSuccess(isAdminSelected)
                } else {
                    errorMessage = "Login Gagal! Email/No. HP atau Kata sandi tidak sesuai dengan data pendaftaran, atau peran (Admin/User) tidak sesuai."
                    showErrorDialog = true
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = tealAccent)
        ) {
            Text(
                text = "Masuk",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Text("Belum punya akun? ", color = textMuted, fontSize = 13.sp)
            Text(
                text = "Daftar",
                color = tealAccent,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                modifier = Modifier.clickable { onNavigateToRegister() }
            )
        }
    }

    if (showErrorDialog) {
        AlertDialog(
            onDismissRequest = { showErrorDialog = false },
            title = { Text("Akses Ditolak") },
            text = { Text(errorMessage) },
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
