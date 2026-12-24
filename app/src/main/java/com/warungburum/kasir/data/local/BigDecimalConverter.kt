package com.warungburum.kasir.data.local

import androidx.room.TypeConverter
import java.math.BigDecimal

class BigDecimalConverter {
    @TypeConverter
    fun fromBigDecimal(value: BigDecimal?): String {
        return value?.toPlainString() ?: "0"
    }

    @TypeConverter
    fun toBigDecimal(value: String?): BigDecimal {
        return try {
            if (value.isNullOrBlank()) BigDecimal.ZERO else BigDecimal(value)
        } catch (e: NumberFormatException) {
            BigDecimal.ZERO
        }
    }
}
