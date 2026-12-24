package com.warungburum.kasir.ui.pengaturan

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.JsonPrimitive
import com.google.gson.JsonSerializationContext
import com.google.gson.JsonSerializer
import com.warungburum.kasir.data.local.BarangEntity
import com.warungburum.kasir.data.local.TransaksiDenganItem
import java.lang.reflect.Type
import java.math.BigDecimal

data class BackupPayload(
    val version: Int = 1,
    val namaWarung: String,
    val tanggalBackup: Long = System.currentTimeMillis(),
    val daftarBarang: List<BarangEntity>,
    val riwayatTransaksi: List<TransaksiDenganItem>
)

object BackupJsonHelper {
    private val bigDecimalSerializer = object : JsonSerializer<BigDecimal> {
        override fun serialize(
            src: BigDecimal?,
            typeOfSrc: Type?,
            context: JsonSerializationContext?
        ): JsonElement {
            return JsonPrimitive(src?.toPlainString() ?: "0")
        }
    }

    private val bigDecimalDeserializer = object : JsonDeserializer<BigDecimal> {
        override fun deserialize(
            json: JsonElement?,
            typeOfT: Type?,
            context: JsonDeserializationContext?
        ): BigDecimal {
            return try {
                BigDecimal(json?.asString ?: "0")
            } catch (e: Exception) {
                BigDecimal.ZERO
            }
        }
    }

    val gson: Gson = GsonBuilder()
        .registerTypeAdapter(BigDecimal::class.java, bigDecimalSerializer)
        .registerTypeAdapter(BigDecimal::class.java, bigDecimalDeserializer)
        .setPrettyPrinting()
        .create()
}
