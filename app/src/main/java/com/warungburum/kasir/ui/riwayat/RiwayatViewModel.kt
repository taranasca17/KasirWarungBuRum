package com.warungburum.kasir.ui.riwayat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.warungburum.kasir.data.local.TransaksiDenganItem
import com.warungburum.kasir.data.repository.WarungRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.math.BigDecimal
import java.util.Calendar

enum class FilterPeriode(val label: String) {
    SEMUA("Semua"),
    HARI_INI("Hari Ini"),
    TUJUH_HARI("7 Hari"),
    BULAN_INI("Bulan Ini")
}

data class DashboardSummary(
    val totalPenjualanHariIni: BigDecimal = BigDecimal.ZERO,
    val jumlahTransaksiHariIni: Int = 0,
    val jumlahBarangTerdaftar: Int = 0
)

class RiwayatViewModel(repository: WarungRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _filterPeriode = MutableStateFlow(FilterPeriode.HARI_INI)
    val filterPeriode: StateFlow<FilterPeriode> = _filterPeriode

    // Dashboard ringkas (otomatis terupdate setiap ada transaksi atau barang baru)
    val dashboardSummary: StateFlow<DashboardSummary> = combine(
        repository.allTransaksi,
        repository.allBarang
    ) { allTransaksi, allBarang ->
        val awalHariIni = getStartOfTodayMillis()
        val transaksiHariIni = allTransaksi.filter { it.transaksi.tanggalWaktu >= awalHariIni }
        val totalHariIni = transaksiHariIni.fold(BigDecimal.ZERO) { acc, data ->
            acc.add(data.transaksi.totalBelanja)
        }
        DashboardSummary(
            totalPenjualanHariIni = totalHariIni,
            jumlahTransaksiHariIni = transaksiHariIni.size,
            jumlahBarangTerdaftar = allBarang.size
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardSummary())

    // Daftar transaksi terfilter berdasarkan periode dan kata kunci pencarian
    val daftarTransaksi: StateFlow<List<TransaksiDenganItem>> = combine(
        repository.allTransaksi,
        _filterPeriode,
        _searchQuery
    ) { allTransaksi, periode, query ->
        val batasWaktu = getStartTimeForPeriode(periode)
        allTransaksi.filter { data ->
            val cocokPeriode = data.transaksi.tanggalWaktu >= batasWaktu
            val cocokQuery = if (query.isBlank()) {
                true
            } else {
                val q = query.trim().removePrefix("#")
                val cocokId = data.transaksi.id.toString().contains(q)
                val cocokBarang = data.items.any { it.namaBarang.contains(q, ignoreCase = true) }
                cocokId || cocokBarang
            }
            cocokPeriode && cocokQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Total penjualan dari daftar transaksi yang sedang difilter
    val totalPeriodeTerpilih: StateFlow<BigDecimal> = daftarTransaksi.map { list ->
        list.fold(BigDecimal.ZERO) { acc, data -> acc.add(data.transaksi.totalBelanja) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BigDecimal.ZERO)

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun onFilterPeriodeChange(periode: FilterPeriode) {
        _filterPeriode.value = periode
    }

    private fun getStartOfTodayMillis(): Long {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    private fun getStartTimeForPeriode(periode: FilterPeriode): Long {
        return when (periode) {
            FilterPeriode.SEMUA -> 0L
            FilterPeriode.HARI_INI -> getStartOfTodayMillis()
            FilterPeriode.TUJUH_HARI -> {
                val cal = Calendar.getInstance().apply {
                    add(Calendar.DAY_OF_YEAR, -6)
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                cal.timeInMillis
            }
            FilterPeriode.BULAN_INI -> {
                val cal = Calendar.getInstance().apply {
                    set(Calendar.DAY_OF_MONTH, 1)
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                cal.timeInMillis
            }
        }
    }
}
