package com.warungburum.kasir.ui.kasir

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.warungburum.kasir.data.local.BarangEntity
import com.warungburum.kasir.data.repository.WarungRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.math.BigDecimal

class KasirViewModel(private val repository: WarungRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    // Daftar barang terfilter dari Room Database
    val daftarBarang: StateFlow<List<BarangEntity>> = combine(
        repository.allBarang,
        _searchQuery
    ) { barangList, query ->
        if (query.isBlank()) {
            barangList
        } else {
            barangList.filter { it.nama.contains(query, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // State keranjang belanja
    private val _keranjang = MutableStateFlow<List<KeranjangItem>>(emptyList())
    val keranjang: StateFlow<List<KeranjangItem>> = _keranjang

    // Total belanja selalu dihitung ulang dengan BigDecimal
    val totalBelanja: StateFlow<BigDecimal> = _keranjang.combine(_searchQuery) { items, _ ->
        items.fold(BigDecimal.ZERO) { acc, item -> acc.add(item.subtotal) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BigDecimal.ZERO)

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    /**
     * Menambahkan barang ke keranjang dengan jumlah tertentu.
     * Jika barang sudah ada di keranjang, jumlahnya dijumlahkan (bukan duplikat baris).
     */
    fun tambahKeKeranjang(barang: BarangEntity, jumlah: BigDecimal) {
        if (jumlah <= BigDecimal.ZERO) return // Cegah jumlah negatif atau 0

        val current = _keranjang.value.toMutableList()
        val index = current.indexOfFirst { it.barang.id == barang.id }

        if (index >= 0) {
            val existing = current[index]
            current[index] = existing.copy(jumlah = existing.jumlah.add(jumlah))
        } else {
            current.add(KeranjangItem(barang = barang, jumlah = jumlah))
        }
        _keranjang.value = current
    }

    /**
     * Mengubah jumlah/berat barang secara langsung (misal dari 1.5 kg menjadi 2.5 kg).
     */
    fun ubahJumlahBarang(barangId: Long, jumlahBaru: BigDecimal) {
        val current = _keranjang.value.toMutableList()
        val index = current.indexOfFirst { it.barang.id == barangId }
        if (index < 0) return

        if (jumlahBaru <= BigDecimal.ZERO) {
            current.removeAt(index)
        } else {
            current[index] = current[index].copy(jumlah = jumlahBaru)
        }
        _keranjang.value = current
    }

    fun hapusDariKeranjang(barangId: Long) {
        _keranjang.value = _keranjang.value.filterNot { it.barang.id == barangId }
    }

    fun kosongkanKeranjang() {
        _keranjang.value = emptyList()
    }
}
