package com.warungburum.kasir.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WarungDao {

    // ===== MANAJEMEN BARANG =====
    @Query("SELECT * FROM barang ORDER BY nama ASC")
    fun getAllBarang(): Flow<List<BarangEntity>>

    @Query("SELECT * FROM barang ORDER BY nama ASC")
    suspend fun getAllBarangOnce(): List<BarangEntity>

    @Query("SELECT * FROM barang WHERE nama LIKE '%' || :query || '%' ORDER BY nama ASC")
    fun searchBarang(query: String): Flow<List<BarangEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBarang(barang: BarangEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllBarang(daftarBarang: List<BarangEntity>)

    @Update
    suspend fun updateBarang(barang: BarangEntity)

    @Delete
    suspend fun deleteBarang(barang: BarangEntity)

    @Query("DELETE FROM barang")
    suspend fun deleteAllBarang()

    // ===== TRANSAKSI & RIWAYAT =====
    @Insert
    suspend fun insertTransaksi(transaksi: TransaksiEntity): Long

    @Insert
    suspend fun insertTransaksiItems(items: List<TransaksiItemEntity>)

    /**
     * Menyimpan transaksi dan seluruh item-nya dalam satu proses atomik.
     * Jika salah satu gagal, seluruh penyimpanan dibatalkan agar data tidak korup.
     */
    @Transaction
    suspend fun simpanTransaksiLengkap(
        transaksi: TransaksiEntity,
        items: List<TransaksiItemEntity>
    ): Long {
        val transaksiId = insertTransaksi(transaksi)
        val itemsWithId = items.map { it.copy(transaksiId = transaksiId) }
        insertTransaksiItems(itemsWithId)
        return transaksiId
    }

    @Transaction
    @Query("SELECT * FROM transaksi ORDER BY tanggalWaktu DESC")
    fun getAllTransaksiDenganItem(): Flow<List<TransaksiDenganItem>>

    @Transaction
    @Query("SELECT * FROM transaksi ORDER BY tanggalWaktu DESC")
    suspend fun getAllTransaksiDenganItemOnce(): List<TransaksiDenganItem>

    @Transaction
    @Query("SELECT * FROM transaksi WHERE id = :id LIMIT 1")
    suspend fun getTransaksiById(id: Long): TransaksiDenganItem?

    @Transaction
    @Query("""
        SELECT * FROM transaksi 
        WHERE tanggalWaktu BETWEEN :startTime AND :endTime 
        ORDER BY tanggalWaktu DESC
    """)
    fun getTransaksiByPeriode(startTime: Long, endTime: Long): Flow<List<TransaksiDenganItem>>

    @Query("DELETE FROM transaksi")
    suspend fun deleteAllTransaksi()

    // ===== UNTUK PEMULIHAN BACKUP =====
    @Transaction
    suspend fun restoreBackup(
        barangList: List<BarangEntity>,
        transaksiList: List<TransaksiDenganItem>
    ) {
        deleteAllTransaksi()
        deleteAllBarang()
        insertAllBarang(barangList)
        for (data in transaksiList) {
            val newId = insertTransaksi(data.transaksi.copy(id = 0))
            val newItems = data.items.map { it.copy(id = 0, transaksiId = newId) }
            insertTransaksiItems(newItems)
        }
    }
}
