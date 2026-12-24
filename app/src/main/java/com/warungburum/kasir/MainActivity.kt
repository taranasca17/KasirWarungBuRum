package com.warungburum.kasir

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.warungburum.kasir.data.local.AppDatabase
import com.warungburum.kasir.data.preferences.WarungPreferences
import com.warungburum.kasir.data.repository.WarungRepository
import com.warungburum.kasir.ui.barang.BarangScreen
import com.warungburum.kasir.ui.barang.BarangViewModel
import com.warungburum.kasir.ui.kasir.KasirScreen
import com.warungburum.kasir.ui.kasir.KasirViewModel
import com.warungburum.kasir.ui.kasir.PembayaranScreen
import com.warungburum.kasir.ui.kasir.PembayaranViewModel
import com.warungburum.kasir.ui.navigation.Screen
import com.warungburum.kasir.ui.navigation.bottomNavItems
import com.warungburum.kasir.ui.pengaturan.PengaturanScreen
import com.warungburum.kasir.ui.pengaturan.PengaturanViewModel
import com.warungburum.kasir.ui.riwayat.RiwayatScreen
import com.warungburum.kasir.ui.riwayat.RiwayatViewModel
import com.warungburum.kasir.ui.theme.CyanPrimary
import com.warungburum.kasir.ui.theme.KasirWarungTheme
import kotlinx.coroutines.launch

private const val ROUTE_PEMBAYARAN = "pembayaran"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inisialisasi database lokal & DataStore
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = WarungRepository(database.warungDao())
        val preferences = WarungPreferences(applicationContext)
        val factory = WarungViewModelFactory(repository, preferences)

        setContent {
            KasirWarungTheme {
                KasirWarungApp(factory = factory)
            }
        }
    }
}

@Composable
fun KasirWarungApp(factory: WarungViewModelFactory) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Inisialisasi seluruh ViewModel sekali di level atas agar state keranjang tetap aman
    val kasirViewModel: KasirViewModel = viewModel(factory = factory)
    val pembayaranViewModel: PembayaranViewModel = viewModel(factory = factory)
    val barangViewModel: BarangViewModel = viewModel(factory = factory)
    val riwayatViewModel: RiwayatViewModel = viewModel(factory = factory)
    val pengaturanViewModel: PengaturanViewModel = viewModel(factory = factory)

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Sembunyikan bottom bar saat berada di layar Pembayaran
    val tampilkanBottomBar = currentRoute != ROUTE_PEMBAYARAN

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (tampilkanBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    bottomNavItems.forEach { screen ->
                        val selected = currentRoute == screen.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (currentRoute != screen.route) {
                                    navController.navigate(screen.route) {
                                        popUpTo(Screen.Kasir.route) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = screen.icon,
                                    contentDescription = screen.title
                                )
                            },
                            label = {
                                Text(
                                    text = screen.title,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = CyanPrimary,
                                selectedTextColor = CyanPrimary
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Kasir.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            // 1. HALAMAN KASIR
            composable(Screen.Kasir.route) {
                KasirScreen(
                    viewModel = kasirViewModel,
                    onLanjutPembayaran = { _, _ ->
                        navController.navigate(ROUTE_PEMBAYARAN)
                    }
                )
            }

            // 1B. HALAMAN PEMBAYARAN
            composable(ROUTE_PEMBAYARAN) {
                val keranjang by kasirViewModel.keranjang.collectAsState()
                val totalBelanja by kasirViewModel.totalBelanja.collectAsState()

                PembayaranScreen(
                    keranjang = keranjang,
                    totalBelanja = totalBelanja,
                    viewModel = pembayaranViewModel,
                    onKembali = { navController.popBackStack() },
                    onTransaksiSukses = {
                        kasirViewModel.kosongkanKeranjang()
                        navController.popBackStack(Screen.Kasir.route, inclusive = false)
                        scope.launch {
                            snackbarHostState.showSnackbar("Transaksi berhasil disimpan!")
                        }
                    }
                )
            }

            // 2. HALAMAN DAFTAR BARANG
            composable(Screen.Barang.route) {
                BarangScreen(viewModel = barangViewModel)
            }

            // 3. HALAMAN RIWAYAT & DASHBOARD
            composable(Screen.Riwayat.route) {
                RiwayatScreen(viewModel = riwayatViewModel)
            }

            // 4. HALAMAN PENGATURAN & BACKUP
            composable(Screen.Pengaturan.route) {
                PengaturanScreen(viewModel = pengaturanViewModel)
            }
        }
    }
}
