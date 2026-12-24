package com.warungburum.kasir.data.repository

import com.warungburum.kasir.data.local.BarangEntity
import com.warungburum.kasir.data.local.TransaksiDenganItem
import com.warungburum.kasir.data.local.TransaksiEntity
import com.warungburum.kasir.data.local.TransaksiItemEntity
import com.warungburum.kasir.data.local.WarungDao
import kotlinx.coroutines.flow.Flow

class WarungRepository(private val dao: WarungDao) {
    val allBarang: Flow<List<BarangEntity>> = dao.getAllBarang()
    val allTransaksi: Flow<List<TransaksiDenganItem>> = dao.getAllTransaksiDenganItem()

    fun searchBarang(query: String): Flow<List<BarangEntity>> = dao.searchBarang(query)

    suspend fun tambahBarang(barang: BarangEntity) = dao.insertBarang(barang)

    suspend fun ubahBarang(barang: BarangEntity) =
        dao.updateBarang(barang.copy(updatedAt = System.currentTimeMillis()))

    suspend fun hapusBarang(barang: BarangEntity) = dao.deleteBarang(barang)

    suspend fun simpanTransaksi(
        transaksi: TransaksiEntity,
        items: List<TransaksiItemEntity>
    ): Long = dao.simpanTransaksiLengkap(transaksi, items)

    suspend fun getAllBarangOnce(): List<BarangEntity> = dao.getAllBarangOnce()
    suspend fun getAllTransaksiOnce(): List<TransaksiDenganItem> = dao.getAllTransaksiDenganItemOnce()

    suspend fun restoreBackup(
        barangList: List<BarangEntity>,
        transaksiList: List<TransaksiDenganItem>
    ) = dao.restoreBackup(barangList, transaksiList)
}
