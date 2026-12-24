package com.warungburum.kasir.ui.kasir

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.warungburum.kasir.data.local.TransaksiEntity
import com.warungburum.kasir.data.local.TransaksiItemEntity
import com.warungburum.kasir.data.repository.WarungRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.math.BigDecimal

class PembayaranViewModel(private val repository: WarungRepository) : ViewModel() {

    private val _sedangMenyimpan = MutableStateFlow(false)
    val sedangMenyimpan: StateFlow<Boolean> = _sedangMenyimpan

    private val _transaksiBerhasil = MutableStateFlow(false)
    val transaksiBerhasil: StateFlow<Boolean> = _transaksiBerhasil

    fun selesaikanTransaksi(
        keranjang: List<KeranjangItem>,
        totalBelanja: BigDecimal,
        uangDibayar: BigDecimal,
        onSelesai: () -> Unit
    ) {
        // Pengaman 1: Cegah klik ganda / transaksi duplikat
        if (_sedangMenyimpan.value || _transaksiBerhasil.value) return
        // Pengaman 2: Cegah pembayaran kurang atau keranjang kosong
        if (keranjang.isEmpty() || uangDibayar < totalBelanja) return

        _sedangMenyimpan.value = true

        viewModelScope.launch {
            try {
                val kembalian = uangDibayar.subtract(totalBelanja)
                val transaksi = TransaksiEntity(
                    tanggalWaktu = System.currentTimeMillis(),
                    totalBelanja = totalBelanja,
                    uangDibayar = uangDibayar,
                    uangKembalian = kembalian
                )

                // Snapshot nama, harga satuan, dan satuan saat transaksi terjadi
                val items = keranjang.map { item ->
                    TransaksiItemEntity(
                        transaksiId = 0, // Diisi otomatis oleh Room di simpanTransaksiLengkap()
                        namaBarang = item.barang.nama,
                        hargaSatuan = item.barang.hargaJual,
                        jumlah = item.jumlah,
                        satuan = item.barang.satuan,
                        subtotal = item.subtotal
                    )
                }

                repository.simpanTransaksi(transaksi, items)
                _transaksiBerhasil.value = true
                onSelesai()
            } finally {
                _sedangMenyimpan.value = false
            }
        }
    }

    fun resetStatus() {
        _sedangMenyimpan.value = false
        _transaksiBerhasil.value = false
    }
}
