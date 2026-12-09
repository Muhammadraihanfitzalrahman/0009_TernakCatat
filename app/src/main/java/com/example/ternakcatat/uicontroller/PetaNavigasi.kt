package com.example.ternakcatat.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakcatat.view.HalamanDetailTernak
import com.example.ternakcatat.view.HalamanEditTernak
import com.example.ternakcatat.view.HalamanEntry
import com.example.ternakcatat.view.HalamanHome
import com.example.ternakcatat.view.HalamanLaporan
import com.example.ternakcatat.view.auth.HalamanLogin
import com.example.ternakcatat.view.auth.HalamanRegister
import com.example.ternakcatat.view.auth.HalamanWelcome
import com.example.ternakcatat.view.route.DestinasiDetailTernak
import com.example.ternakcatat.view.route.DestinasiEditTernak
import com.example.ternakcatat.view.route.DestinasiEntry
import com.example.ternakcatat.view.route.DestinasiLaporan

@Composable
fun PetaNavigasi(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = "welcome",
        modifier = modifier
    ) {
        composable("welcome") {
            HalamanWelcome(
                onNavigateToRegister = { navController.navigate("register") },
                onNavigateToLogin = { navController.navigate("login") }
            )
        }
        composable("register") {
            HalamanRegister(
                onNavigateBack = { navController.popBackStack() },
                // Setelah daftar kembali ke halaman awal; login hanya lewat tombol "Masuk"
                onRegisterSuccess = {
                    navController.popBackStack("welcome", inclusive = false)
                }
            )
        }
        composable("login") {
            HalamanLogin(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToRegister = { navController.navigate("register") },
                onLoginSuccess = { isAdmin ->
                    navController.navigate("main_app/$isAdmin") {
                        popUpTo("welcome") { inclusive = true }
                    }
                }
            )
        }
        composable(
            route = "main_app/{isAdmin}",
            arguments = listOf(navArgument("isAdmin") { type = NavType.BoolType })
        ) { backStackEntry ->
            val isAdmin = backStackEntry.arguments?.getBoolean("isAdmin") ?: true
            HalamanHome(
                initialIsAdmin = isAdmin,
                onLogout = {
                    navController.navigate("welcome") {
                        popUpTo("main_app/{isAdmin}") { inclusive = true }
                    }
                },
                navigateToItemEntry = { navController.navigate(DestinasiEntry.route) },
                navigateToLaporan = { navController.navigate(DestinasiLaporan.route) },
                onDetailClick = { id ->
                    navController.navigate("${DestinasiDetailTernak.route}/$id")
                }
            )
        }
        composable(DestinasiLaporan.route) {
            HalamanLaporan(
                navigateBack = { navController.popBackStack() }
            )
        }
        composable(DestinasiEntry.route) {
            HalamanEntry(
                navigateBack = { navController.popBackStack() }
            )
        }
        composable(
            route = DestinasiDetailTernak.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetailTernak.ternakIdArg) {
                type = NavType.IntType
            })
        ) {
            HalamanDetailTernak(
                navigateToEditItem = { id ->
                    navController.navigate("${DestinasiEditTernak.route}/$id")
                },
                navigateBack = { navController.popBackStack() }
            )
        }
        composable(
            route = DestinasiEditTernak.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEditTernak.ternakIdArg) {
                type = NavType.IntType
            })
        ) {
            HalamanEditTernak(
                navigateBack = { navController.popBackStack() },
                onNavigateUp = { navController.navigateUp() }
            )
        }
    }
}
