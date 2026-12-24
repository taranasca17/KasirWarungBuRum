package com.warungburum.kasir.ui.kasir

import com.warungburum.kasir.data.local.BarangEntity
import com.warungburum.kasir.util.FormatUtil
import java.math.BigDecimal

data class KeranjangItem(
    val barang: BarangEntity,
    val jumlah: BigDecimal
) {
    val subtotal: BigDecimal
        get() = FormatUtil.hitungSubtotal(barang.hargaJual, jumlah)
}
