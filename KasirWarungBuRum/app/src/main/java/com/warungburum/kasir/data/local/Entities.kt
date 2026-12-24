package com.warungburum.kasir.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import java.math.BigDecimal

@Entity(tableName = "barang")
data class BarangEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nama: String,
    val hargaJual: BigDecimal,       // Contoh: 15000
    val satuan: String,              // Contoh: "kg", "butir", "botol", "bungkus"
    val dukungDesimal: Boolean = false, // true untuk kg, g, L, ml (agar keyboard desimal muncul)
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "transaksi")
data class TransaksiEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val tanggalWaktu: Long = System.currentTimeMillis(),
    val totalBelanja: BigDecimal,
    val uangDibayar: BigDecimal,
    val uangKembalian: BigDecimal
)

@Entity(
    tableName = "transaksi_item",
    foreignKeys = [
        ForeignKey(
            entity = TransaksiEntity::class,
            parentColumns = ["id"],
            childColumns = ["transaksiId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("transaksiId")]
)
data class TransaksiItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val transaksiId: Long,
    val namaBarang: String,          // Snapshot nama saat beli
    val hargaSatuan: BigDecimal,     // Snapshot harga saat beli
    val jumlah: BigDecimal,          // Contoh: 2.5 atau 1.5 atau 2
    val satuan: String,              // Snapshot satuan saat beli
    val subtotal: BigDecimal         // hargaSatuan * jumlah (dibulatkan HALF_UP)
)

// Relasi untuk membaca 1 Transaksi beserta seluruh daftar item-nya
data class TransaksiDenganItem(
    @Embedded val transaksi: TransaksiEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "transaksiId"
    )
    val items: List<TransaksiItemEntity>
)
