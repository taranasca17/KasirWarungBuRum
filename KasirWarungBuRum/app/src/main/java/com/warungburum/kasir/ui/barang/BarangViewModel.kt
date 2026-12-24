package com.warungburum.kasir.ui.barang

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.warungburum.kasir.data.local.BarangEntity
import com.warungburum.kasir.data.repository.WarungRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.math.BigDecimal

class BarangViewModel(private val repository: WarungRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    // Daftar barang terfilter dari Room Database
    val daftarBarang: StateFlow<List<BarangEntity>> = combine(
        repository.allBarang,
        _searchQuery
    ) { list, query ->
        if (query.isBlank()) {
            list
        } else {
            list.filter { it.nama.contains(query, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun tambahBarang(
        nama: String,
        harga: BigDecimal,
        satuan: String,
        dukungDesimal: Boolean
    ) {
        if (nama.isBlank() || harga <= BigDecimal.ZERO || satuan.isBlank()) return
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            repository.tambahBarang(
                BarangEntity(
                    nama = nama.trim(),
                    hargaJual = harga,
                    satuan = satuan.trim(),
                    dukungDesimal = dukungDesimal,
                    createdAt = now,
                    updatedAt = now
                )
            )
        }
    }

    fun editBarang(
        barangLama: BarangEntity,
        namaBaru: String,
        hargaBaru: BigDecimal,
        satuanBaru: String,
        dukungDesimal: Boolean
    ) {
        if (namaBaru.isBlank() || hargaBaru <= BigDecimal.ZERO || satuanBaru.isBlank()) return
        viewModelScope.launch {
            repository.ubahBarang(
                barangLama.copy(
                    nama = namaBaru.trim(),
                    hargaJual = hargaBaru,
                    satuan = satuanBaru.trim(),
                    dukungDesimal = dukungDesimal,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun hapusBarang(barang: BarangEntity) {
        viewModelScope.launch {
            repository.hapusBarang(barang)
        }
    }
}
