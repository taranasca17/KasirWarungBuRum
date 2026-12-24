package com.warungburum.kasir

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.warungburum.kasir.data.preferences.WarungPreferences
import com.warungburum.kasir.data.repository.WarungRepository
import com.warungburum.kasir.ui.barang.BarangViewModel
import com.warungburum.kasir.ui.kasir.KasirViewModel
import com.warungburum.kasir.ui.kasir.PembayaranViewModel
import com.warungburum.kasir.ui.pengaturan.PengaturanViewModel
import com.warungburum.kasir.ui.riwayat.RiwayatViewModel

class WarungViewModelFactory(
    private val repository: WarungRepository,
    private val preferences: WarungPreferences
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(KasirViewModel::class.java) -> {
                KasirViewModel(repository) as T
            }
            modelClass.isAssignableFrom(PembayaranViewModel::class.java) -> {
                PembayaranViewModel(repository) as T
            }
            modelClass.isAssignableFrom(BarangViewModel::class.java) -> {
                BarangViewModel(repository) as T
            }
            modelClass.isAssignableFrom(RiwayatViewModel::class.java) -> {
                RiwayatViewModel(repository) as T
            }
            modelClass.isAssignableFrom(PengaturanViewModel::class.java) -> {
                PengaturanViewModel(repository, preferences) as T
            }
            else -> throw IllegalArgumentException("ViewModel tidak dikenal: ${modelClass.name}")
        }
    }
}
