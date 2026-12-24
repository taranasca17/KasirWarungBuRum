package com.warungburum.kasir.ui.kasir

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.warungburum.kasir.ui.theme.CyanContainer
import com.warungburum.kasir.ui.theme.CyanPrimary
import com.warungburum.kasir.ui.theme.ErrorRed
import com.warungburum.kasir.ui.theme.SurfaceGray
import com.warungburum.kasir.ui.theme.TextMuted
import com.warungburum.kasir.util.FormatUtil
import java.math.BigDecimal

@Composable
fun PembayaranScreen(
    keranjang: List<KeranjangItem>,
    totalBelanja: BigDecimal,
    viewModel: PembayaranViewModel,
    onKembali: () -> Unit,
    onTransaksiSukses: () -> Unit
) {
    var inputBayar by remember { mutableStateOf("") }
    val sedangMenyimpan by viewModel.sedangMenyimpan.collectAsState()

    val uangDibayar = FormatUtil.parseDecimal(inputBayar)
    val selisih = uangDibayar.subtract(totalBelanja)
    val pembayaranCukup = uangDibayar >= totalBelanja && totalBelanja > BigDecimal.ZERO
    val adaInput = inputBayar.isNotBlank()

    val nominalCepat = listOf(
        BigDecimal("10000"),
        BigDecimal("20000"),
        BigDecimal("50000"),
        BigDecimal("100000"),
        BigDecimal("200000")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header dengan tombol kembali
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onKembali, enabled = !sedangMenyimpan) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Kembali", tint = CyanPrimary)
            }
            Text(
                text = "Pembayaran",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = CyanPrimary
            )
        }

        // Kartu Total Belanja
        Surface(
            color = CyanContainer,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Total Belanja", fontSize = 14.sp, color = TextMuted)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = FormatUtil.formatRupiah(totalBelanja),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyanPrimary
                )
                Text(
                    text = "${keranjang.size} jenis barang",
                    fontSize = 13.sp,
                    color = TextMuted
                )
            }
        }

        // Input Uang Pembayaran Manual
        OutlinedTextField(
            value = inputBayar,
            onValueChange = { value ->
                // Hanya terima angka
                inputBayar = value.filter { it.isDigit() }
            },
            label = { Text("Uang Pembayaran (Rp)") },
            placeholder = { Text("Contoh: 100000") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            textStyle = LocalTextStyle.current.copy(
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        )

        // Tombol Nominal Cepat
        Text("Nominal Cepat", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextMuted)

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                nominalCepat.take(3).forEach { nominal ->
                    OutlinedButton(
                        onClick = { inputBayar = nominal.toPlainString() },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(FormatUtil.formatRupiah(nominal), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                nominalCepat.drop(3).forEach { nominal ->
                    OutlinedButton(
                        onClick = { inputBayar = nominal.toPlainString() },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(FormatUtil.formatRupiah(nominal), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }
                OutlinedButton(
                    onClick = { inputBayar = totalBelanja.toPlainString() },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CyanPrimary)
                ) {
                    Text("Uang Pas", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Ringkasan Kembalian / Peringatan Kekurangan
        if (adaInput) {
            if (pembayaranCukup) {
                Surface(
                    color = Color(0xFFE8F5E9),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Kembalian", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF2E7D32))
                        }
                        Text(
                            text = FormatUtil.formatRupiah(selisih),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32)
                        )
                    }
                }
            } else {
                Surface(
                    color = Color(0xFFFFEBEE),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = ErrorRed)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Uang Kurang", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = ErrorRed)
                        }
                        Text(
                            text = FormatUtil.formatRupiah(selisih.abs()),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = ErrorRed
                        )
                    }
                }
            }
        }

        // Ringkasan Item Singkat
        Surface(
            color = SurfaceGray,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("Ringkasan Belanja", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextMuted)
                keranjang.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "${item.barang.nama} (${item.jumlah.stripTrailingZeros().toPlainString()} ${item.barang.satuan})",
                            fontSize = 13.sp
                        )
                        Text(
                            FormatUtil.formatRupiah(item.subtotal),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Tombol Selesaikan Transaksi
        Button(
            onClick = {
                viewModel.selesaikanTransaksi(
                    keranjang = keranjang,
                    totalBelanja = totalBelanja,
                    uangDibayar = uangDibayar,
                    onSelesai = {
                        viewModel.resetStatus()
                        onTransaksiSukses()
                    }
                )
            },
            enabled = pembayaranCukup && !sedangMenyimpan,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            if (sedangMenyimpan) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Menyimpan...")
            } else {
                Text("Selesaikan Transaksi", fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
