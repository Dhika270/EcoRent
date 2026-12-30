package com.example.ecorent.uicontroller

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ecorent.modeldata.Sesi
import com.example.ecorent.repositori.AplikasiEcoRent
import com.example.ecorent.uicontroller.route.*
import com.example.ecorent.view.*

@Composable
fun EcoRentApp(navController: NavHostController = rememberNavController()) {
    val manajerSesi = (LocalContext.current.applicationContext as AplikasiEcoRent).container.manajerSesi
    val sesi by manajerSesi.sesi.collectAsState()
    val tujuanAwal = remember { if (manajerSesi.sesi.value == null) DestinasiLogin.route else DestinasiHome.route }
    val entry by navController.currentBackStackEntryAsState()
    val halaman = entry?.destination?.route

    // login berhasil -> katalog; logout atau sesi habis -> login
    LaunchedEffect(sesi == null, halaman) {
        val diAuth = halaman == DestinasiLogin.route || halaman == DestinasiRegister.route
        if (halaman != null && sesi == null && !diAuth) {
            navController.navigate(DestinasiLogin.route) { popUpTo(0) }
        } else if (sesi != null && diAuth) {
            navController.navigate(DestinasiHome.route) { popUpTo(0) }
        }
    }

    val menu = listOf(
        Triple(DestinasiHome.route, "Katalog", Icons.Default.Home),
        Triple(DestinasiBooking.route, "Pesanan", Icons.AutoMirrored.Filled.List),
        Triple(DestinasiUlasan.route, "Ulasan", Icons.Default.Star),
        Triple(DestinasiProfil.route, "Profil", Icons.Default.Person)
    )

    Scaffold(
        bottomBar = {
            if (menu.any { it.first == halaman }) {
                NavigationBar {
                    menu.forEach { (route, label, ikon) ->
                        NavigationBarItem(
                            selected = halaman == route,
                            onClick = {
                                navController.navigate(route) {
                                    popUpTo(DestinasiHome.route)
                                    launchSingleTop = true
                                }
                            },
                            icon = { Icon(ikon, contentDescription = label) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        HostNavigasi(
            navController = navController,
            sesi = sesi,
            tujuanAwal = tujuanAwal,
            modifier = Modifier
                .padding(bottom = innerPadding.calculateBottomPadding())
                .consumeWindowInsets(innerPadding)
        )
    }
}

@Composable
fun HostNavigasi(
    navController: NavHostController,
    sesi: Sesi?,
    tujuanAwal: String,
    modifier: Modifier = Modifier
) {
    val isAdmin = sesi?.isAdmin == true
    val userId = sesi?.userId ?: 0
    val kembali: () -> Unit = { navController.popBackStack() }
    val argId = listOf(navArgument("itemId") { type = NavType.IntType })

    NavHost(navController = navController, startDestination = tujuanAwal, modifier = modifier) {
        composable(DestinasiLogin.route) {
            HalamanLogin(onDaftar = { navController.navigate(DestinasiRegister.route) })
        }
        composable(DestinasiRegister.route) {
            HalamanRegister(navigateBack = kembali)
        }
        composable(DestinasiHome.route) {
            HomeScreen(
                isAdmin = isAdmin,
                onTambah = { navController.navigate(DestinasiEntry.route) },
                onDetail = { navController.navigate("${DestinasiDetail.route}/$it") },
                onKategori = { navController.navigate(DestinasiKategori.route) }
            )
        }
        composable(DestinasiEntry.route) {
            HalamanEntry(navigateBack = kembali)
        }
        composable(DestinasiDetail.routeWithArgs, arguments = argId) {
            HalamanDetail(
                isAdmin = isAdmin,
                onUbah = { navController.navigate("${DestinasiEdit.route}/$it") },
                onSewa = { navController.navigate("${DestinasiEntryBooking.route}/$it") },
                navigateBack = kembali
            )
        }
        composable(DestinasiEdit.routeWithArgs, arguments = argId) {
            HalamanEdit(navigateBack = kembali)
        }
        composable(DestinasiKategori.route) {
            HalamanKategori(isAdmin = isAdmin, navigateBack = kembali)
        }
        composable(DestinasiEntryBooking.routeWithArgs, arguments = argId) {
            HalamanEntryBooking(
                navigateBack = kembali,
                onSukses = {
                    navController.navigate(DestinasiBooking.route) { popUpTo(DestinasiHome.route) }
                }
            )
        }
        composable(DestinasiBooking.route) {
            HalamanBooking(
                isAdmin = isAdmin,
                onDetail = { navController.navigate("${DestinasiDetailBooking.route}/$it") }
            )
        }
        composable(DestinasiDetailBooking.routeWithArgs, arguments = argId) {
            HalamanDetailBooking(
                isAdmin = isAdmin,
                userId = userId,
                onUlas = { navController.navigate("${DestinasiFormUlasan.route}/$it/0") },
                navigateBack = kembali
            )
        }
        composable(DestinasiUlasan.route) {
            HalamanUlasan(
                isAdmin = isAdmin,
                userId = userId,
                onUbah = { bookingId, ulasanId ->
                    navController.navigate("${DestinasiFormUlasan.route}/$bookingId/$ulasanId")
                }
            )
        }
        composable(
            DestinasiFormUlasan.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiFormUlasan.bookingIdArg) { type = NavType.IntType },
                navArgument(DestinasiFormUlasan.ulasanIdArg) { type = NavType.IntType }
            )
        ) {
            HalamanFormUlasan(navigateBack = kembali)
        }
        composable(DestinasiProfil.route) {
            HalamanProfil(
                isAdmin = isAdmin,
                onAnggota = { navController.navigate(DestinasiAnggota.route) }
            )
        }
        composable(DestinasiAnggota.route) {
            HalamanAnggota(navigateBack = kembali)
        }
    }
}
