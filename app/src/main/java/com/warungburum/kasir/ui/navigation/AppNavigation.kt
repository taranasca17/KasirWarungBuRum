package com.warungburum.kasir.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Kasir : Screen("kasir", "Kasir", Icons.Default.PointOfSale)
    object Barang : Screen("barang", "Barang", Icons.Default.Inventory2)
    object Riwayat : Screen("riwayat", "Riwayat", Icons.Default.History)
    object Pengaturan : Screen("pengaturan", "Pengaturan", Icons.Default.Settings)
}

val bottomNavItems = listOf(
    Screen.Kasir,
    Screen.Barang,
    Screen.Riwayat,
    Screen.Pengaturan
)
