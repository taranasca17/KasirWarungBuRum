package com.warungburum.kasir.ui.riwayat

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.warungburum.kasir.data.local.TransaksiDenganItem
import com.warungburum.kasir.ui.theme.CyanContainer
import com.warungburum.kasir.ui.theme.CyanPrimary
import com.warungburum.kasir.ui.theme.SurfaceGray
import com.warungburum.kasir.ui.theme.TextMuted
import com.warungburum.kasir.util.FormatUtil

@Composable
fun RiwayatScreen(viewModel: RiwayatViewModel) {
    val dashboard by viewModel.dashboardSummary.collectAsState()
    val daftarTransaksi by viewModel.daftarTransaksi.collectAsState()
    val totalPeriode by viewModel.totalPeriodeTerpilih.collectAsState()
    val filterAktif by viewModel.filterPeriode.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    var transaksiTerpilih by remember { mutableStateOf<TransaksiDenganItem?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Riwayat & Dashboard",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = CyanPrimary
        )

        Spacer(modifier = Modifier.height(12.dp))

        // ===== DASHBOARD RINGKAS HARI INI =====
        Surface(
            color = CyanContainer,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Penjualan Hari Ini",
                    fontSize = 13.sp,
                    color = TextMuted
                )
                Text(
                    text = FormatUtil.formatRupiah(dashboard.totalPenjualanHariIni),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyanPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DashboardMiniStat(
                        label = "Transaksi Hari Ini",
                        nilai = "${dashboard.jumlahTransaksiHariIni}",
                        modifier = Modifier.weight(1f)
                    )
                    DashboardMiniStat(
                        label = "Barang Terdaftar",
                        nilai = "${dashboard.jumlahBarangTerdaftar}",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ===== KOLOM PENCARIAN =====
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.onSearchQueryChange(it) },
            placeholder = { Text("Cari ID (#1) atau nama barang...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari", tint = CyanPrimary) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        // ===== FILTER PERIODE =====
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(FilterPeriode.entries) { periode ->
                FilterChip(
                    selected = filterAktif == periode,
                    onClick = { viewModel.onFilterPeriodeChange(periode) },
                    label = { Text(periode.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyanPrimary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Ringkasan Periode Aktif
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${daftarTransaksi.size} transaksi (${filterAktif.label})",
                fontSize = 13.sp,
                color = TextMuted
            )
            Text(
                text = "Total: ${FormatUtil.formatRupiah(totalPeriode)}",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = CyanPrimary
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // ===== DAFTAR TRANSAKSI =====
        if (daftarTransaksi.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.ReceiptLong,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Belum ada transaksi pada periode ini", color = TextMuted)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(daftarTransaksi, key = { it.transaksi.id }) { data ->
                    TransaksiCard(
                        data = data,
                        onClick = { transaksiTerpilih = data }
                    )
                }
            }
        }
    }

    // ===== DIALOG DETAIL TRANSAKSI =====
    transaksiTerpilih?.let { data ->
        DialogDetailTransaksi(
            data = data,
            onDismiss = { transaksiTerpilih = null }
        )
    }
}

@Composable
private fun DashboardMiniStat(
    label: String,
    nilai: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(label, fontSize = 12.sp, color = TextMuted)
            Text(nilai, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun TransaksiCard(
    data: TransaksiDenganItem,
    onClick: () -> Unit
) {
    Surface(
        color = SurfaceGray,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Transaksi #${data.transaksi.id}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = FormatUtil.formatWaktu(data.transaksi.tanggalWaktu),
                    fontSize = 12.sp,
                    color = TextMuted
                )
                Text(
                    text = "${data.items.size} jenis barang",
                    fontSize = 12.sp,
                    color = TextMuted
                )
            }
            Text(
                text = FormatUtil.formatRupiah(data.transaksi.totalBelanja),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = CyanPrimary
            )
        }
    }
}

@Composable
private fun DialogDetailTransaksi(
    data: TransaksiDenganItem,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Detail Transaksi #${data.transaksi.id}", fontWeight = FontWeight.Bold)
                Text(
                    FormatUtil.formatWaktu(data.transaksi.tanggalWaktu),
                    fontSize = 12.sp,
                    color = TextMuted
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                data.items.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.namaBarang, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text(
                                "${item.jumlah.stripTrailingZeros().toPlainString()} ${item.satuan} × ${FormatUtil.formatRupiah(item.hargaSatuan)}",
                                fontSize = 12.sp,
                                color = TextMuted
                            )
                        }
                        Text(
                            FormatUtil.formatRupiah(item.subtotal),
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        )
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                BarisRingkasan("Total Belanja", FormatUtil.formatRupiah(data.transaksi.totalBelanja), isBold = true)
                BarisRingkasan("Uang Dibayar", FormatUtil.formatRupiah(data.transaksi.uangDibayar))
                BarisRingkasan("Kembalian", FormatUtil.formatRupiah(data.transaksi.uangKembalian), isBold = true)
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary)
            ) {
                Text("Tutup")
            }
        }
    )
}

@Composable
private fun BarisRingkasan(label: String, nilai: String, isBold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 14.sp, color = if (isBold) MaterialTheme.colorScheme.onSurface else TextMuted)
        Text(
            nilai,
            fontSize = 14.sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            color = if (isBold) CyanPrimary else MaterialTheme.colorScheme.onSurface
        )
    }
}
