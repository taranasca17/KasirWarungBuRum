package com.warungburum.kasir.util

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object FormatUtil {
    private val localeID = Locale("id", "ID")
    private val rupiahFormat = NumberFormat.getCurrencyInstance(localeID).apply {
        maximumFractionDigits = 0
    }

    fun formatRupiah(amount: BigDecimal): String {
        val rounded = amount.setScale(0, RoundingMode.HALF_UP)
        return rupiahFormat.format(rounded).replace("Rp", "Rp ").trim()
    }

    fun parseDecimal(input: String): BigDecimal {
        // Mendukung koma (0,5) maupun titik (0.5)
        val clean = input.trim().replace(",", ".")
        return clean.toBigDecimalOrNull() ?: BigDecimal.ZERO
    }

    fun formatTanggalHariIni(): String {
        val sdf = SimpleDateFormat("EEEE, dd MMMM yyyy", localeID)
        return sdf.format(Date())
    }

    fun formatWaktu(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", localeID)
        return sdf.format(Date(timestamp))
    }

    fun hitungSubtotal(hargaSatuan: BigDecimal, jumlah: BigDecimal): BigDecimal {
        return hargaSatuan.multiply(jumlah).setScale(0, RoundingMode.HALF_UP)
    }
}
