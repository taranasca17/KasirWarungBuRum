package com.warungburum.kasir.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.math.BigDecimal

@Database(
    entities = [
        BarangEntity::class,
        TransaksiEntity::class,
        TransaksiItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(BigDecimalConverter::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun warungDao(): WarungDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kasir_warung_bu_rum.db"
                )
                    .addCallback(DatabaseCallback(context.applicationContext))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(private val context: Context) : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            CoroutineScope(Dispatchers.IO).launch {
                val dao = getDatabase(context).warungDao()
                dao.insertAllBarang(dataAwalPengujian())
            }
        }

        private fun dataAwalPengujian(): List<BarangEntity> = listOf(
            BarangEntity(nama = "Beras", hargaJual = BigDecimal("15000"), satuan = "kg", dukungDesimal = true),
            BarangEntity(nama = "Telur (kg)", hargaJual = BigDecimal("30000"), satuan = "kg", dukungDesimal = true),
            BarangEntity(nama = "Telur (butir)", hargaJual = BigDecimal("2000"), satuan = "butir", dukungDesimal = false),
            BarangEntity(nama = "Minyak Goreng", hargaJual = BigDecimal("18000"), satuan = "botol", dukungDesimal = false),
            BarangEntity(nama = "Gula Pasir", hargaJual = BigDecimal("17500"), satuan = "kg", dukungDesimal = true),
            BarangEntity(nama = "Tepung Terigu", hargaJual = BigDecimal("12000"), satuan = "kg", dukungDesimal = true),
            BarangEntity(nama = "Mi Instan", hargaJual = BigDecimal("3500"), satuan = "bungkus", dukungDesimal = false),
            BarangEntity(nama = "Kopi Sachet", hargaJual = BigDecimal("2000"), satuan = "sachet", dukungDesimal = false),
            BarangEntity(nama = "Teh", hargaJual = BigDecimal("7000"), satuan = "bungkus", dukungDesimal = false),
            BarangEntity(nama = "Garam", hargaJual = BigDecimal("3000"), satuan = "bungkus", dukungDesimal = false),
            BarangEntity(nama = "Kecap", hargaJual = BigDecimal("10000"), satuan = "botol", dukungDesimal = false),
            BarangEntity(nama = "Susu", hargaJual = BigDecimal("6000"), satuan = "pcs", dukungDesimal = false),
            BarangEntity(nama = "Air Mineral", hargaJual = BigDecimal("3500"), satuan = "botol", dukungDesimal = false)
        )
    }
}
