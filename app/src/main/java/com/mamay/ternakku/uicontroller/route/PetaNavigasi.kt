package com.mamay.ternakku.uicontroller.route

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mamay.ternakku.R
import com.mamay.ternakku.TernakKuApp
import com.mamay.ternakku.view.DaftarScreen
import com.mamay.ternakku.view.DetailScreen
import com.mamay.ternakku.view.EditScreen
import com.mamay.ternakku.view.EntryScreen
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
    val pesanSesiBerakhir = stringResource(R.string.pesan_sesi_berakhir)
    val pesanRegistrasiBerhasil = stringResource(R.string.pesan_registrasi_berhasil)

    val kembaliKeLogin: () -> Unit = {
        aplikasi.container.sesiRepository.hapusSesi()
        navController.navigate(DestinasiLogin.route) {
            popUpTo(navController.graph.startDestinationId) { inclusive = true }
            launchSingleTop = true
        }
    }

    val kembaliKeHome: () -> Unit = {
        navController.navigate(DestinasiHome.route) {
            popUpTo(DestinasiHome.route) { inclusive = true }
        }
    }

    val sesiBerakhir: () -> Unit = {
        Toast.makeText(
            konteks,
            pesanSesiBerakhir,
            Toast.LENGTH_LONG
        ).show()
        kembaliKeLogin()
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
                },
                onDaftar = { navController.navigate(DestinasiDaftar.route) }
            )
        }
        composable(DestinasiDaftar.route) {
            DaftarScreen(
                onMasuk = { navController.popBackStack() },
                onDaftarSelesai = {
                    Toast.makeText(
                        konteks,
                        pesanRegistrasiBerhasil,
                        Toast.LENGTH_LONG
                    ).show()
                    navController.popBackStack()
                }
            )
        }
        composable(DestinasiHome.route) {
            HomeScreen(
                onTambah = { navController.navigate(DestinasiTambah.route) },
                onDetail = { id ->
                    navController.navigate("${DestinasiDetail.route}/$id")
                },
                onKeluar = kembaliKeLogin,
                onSesiBerakhir = sesiBerakhir,
                username = aplikasi.container.sesiRepository.ambilUsername()
            )
        }
        composable(
            route = DestinasiDetail.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiDetail.argIdHewan) { type = NavType.IntType }
            )
        ) {
            DetailScreen(
                onKembali = { navController.navigateUp() },
                onUbah = { id -> navController.navigate("${DestinasiEdit.route}/$id") },
                onHapusSelesai = kembaliKeHome,
                onSesiBerakhir = sesiBerakhir
            )
        }
        composable(DestinasiTambah.route) {
            EntryScreen(
                onKembali = { navController.navigateUp() },
                onSimpanSelesai = kembaliKeHome,
                onSesiBerakhir = sesiBerakhir
            )
        }
        composable(
            route = DestinasiEdit.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiEdit.argIdHewan) { type = NavType.IntType }
            )
        ) {
            EditScreen(
                onKembali = { navController.navigateUp() },
                onSimpanSelesai = kembaliKeHome,
                onSesiBerakhir = sesiBerakhir
            )
        }
    }
}
