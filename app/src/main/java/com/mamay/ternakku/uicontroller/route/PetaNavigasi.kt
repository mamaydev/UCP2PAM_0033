package com.mamay.ternakku.uicontroller.route

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mamay.ternakku.TernakKuApp
import com.mamay.ternakku.view.DetailScreen
import com.mamay.ternakku.view.HomeScreen
import com.mamay.ternakku.view.LoginScreen

@Composable
fun PetaNavigasi(
    mulai: String,
    modifier: Modifier = Modifier
) {
    val konteks = LocalContext.current
    val aplikasi = konteks.applicationContext as TernakKuApp
    val navController = rememberNavController()

    val keluar = {
        aplikasi.container.sesiRepository.hapusSesi()
        navController.navigate(DestinasiLogin.route) {
            popUpTo(navController.graph.startDestinationId) { inclusive = true }
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = mulai,
        modifier = modifier
    ) {
        composable(DestinasiLogin.route) {
            LoginScreen(
                onMasuk = {
                    navController.navigate(DestinasiHome.route) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                    }
                }
            )
        }
        composable(DestinasiHome.route) {
            HomeScreen(
                onDetail = { id ->
                    navController.navigate("${DestinasiDetail.route}/$id")
                },
                onKeluar = keluar
            )
        }
        composable(
            route = DestinasiDetail.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiDetail.argIdHewan) { type = NavType.IntType }
            )
        ) {
            DetailScreen(
                onKembali = { navController.navigateUp() }
            )
        }
    }
}
