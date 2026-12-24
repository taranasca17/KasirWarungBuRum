package com.warungburum.kasir.ui.kasir

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.warungburum.kasir.data.local.BarangEntity
import com.warungburum.kasir.ui.theme.CyanContainer
import com.warungburum.kasir.ui.theme.CyanPrimary
import com.warungburum.kasir.ui.theme.SurfaceGray
import com.warungburum.kasir.ui.theme.TextMuted
import com.warungburum.kasir.util.FormatUtil
import java.math.BigDecimal

@Composable
fun KasirScreen(
    viewModel: KasirViewModel,
    onLanjutPembayaran: (List<KeranjangItem>, BigDecimal) -> Unit
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val daftarBarang by viewModel.daftarBarang.collectAsState()
    val keranjang by viewModel.keranjang.collectAsState()
    val totalBelanja by viewModel.totalBelanja.collectAsState()

    var barangDipilih by remember { mutableStateOf<BarangEntity?>(null) }
    var itemDiedit by remember { mutableStateOf<KeranjangItem?>(null) }
    var tampilkanSheetKeranjang by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp)
    ) {
        // Header Ringkas
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Kasir Warung Bu Rum",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = CyanPrimary
        )
        Text(
            text = FormatUtil.formatTanggalHariIni(),
            fontSize = 13.sp,
            color = TextMuted
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Kolom Pencarian
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.onSearchQueryChange(it) },
            placeholder = { Text("Cari nama barang...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari", tint = CyanPrimary) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Daftar Barang
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(daftarBarang, key = { it.id }) { barang ->
                BarangKasirCard(
                    barang = barang,
                    onClick = { barangDipilih = barang }
                )
            }
        }

        // Bar Keranjang & Tombol Bayar di Bagian Bawah
        if (keranjang.isNotEmpty()) {
            Surface(
                color = CyanContainer,
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { tampilkanSheetKeranjang = true }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.ShoppingCart,
                                contentDescription = "Keranjang",
                                tint = CyanPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${keranjang.size} jenis barang (lihat)",
                                fontSize = 13.sp,
                                color = CyanPrimary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Text(
                            text = FormatUtil.formatRupiah(totalBelanja),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = { onLanjutPembayaran(keranjang, totalBelanja) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Bayar", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // Dialog Input Jumlah / Berat Desimal saat barang diklik
    barangDipilih?.let { barang ->
        DialogInputJumlah(
            barang = barang,
            jumlahAwal = if (barang.dukungDesimal) "1" else "1",
            judul = "Tambah ke Keranjang",
            onDismiss = { barangDipilih = null },
            onConfirm = { jumlah ->
                viewModel.tambahKeKeranjang(barang, jumlah)
                barangDipilih = null
            }
        )
    }

    // Dialog Edit Jumlah / Berat dari dalam keranjang
    itemDiedit?.let { item ->
        DialogInputJumlah(
            barang = item.barang,
            jumlahAwal = item.jumlah.stripTrailingZeros().toPlainString(),
            judul = "Ubah Jumlah / Berat",
            onDismiss = { itemDiedit = null },
            onConfirm = { jumlahBaru ->
                viewModel.ubahJumlahBarang(item.barang.id, jumlahBaru)
                itemDiedit = null
            }
        )
    }

    // Dialog Detail Keranjang
    if (tampilkanSheetKeranjang) {
        AlertDialog(
            onDismissRequest = { tampilkanSheetKeranjang = false },
            title = { Text("Keranjang Belanja", fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(keranjang, key = { it.barang.id }) { item ->
                        Surface(
                            color = SurfaceGray,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { itemDiedit = item }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.barang.nama, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        "${item.jumlah.stripTrailingZeros().toPlainString()} ${item.barang.satuan} × ${FormatUtil.formatRupiah(item.barang.hargaJual)}",
                                        fontSize = 12.sp,
                                        color = TextMuted
                                    )
                                    Text(
                                        FormatUtil.formatRupiah(item.subtotal),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CyanPrimary
                                    )
                                }
                                IconButton(onClick = { viewModel.hapusDariKeranjang(item.barang.id) }) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Hapus",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { tampilkanSheetKeranjang = false },
                    colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary)
                ) {
                    Text("Tutup")
                }
            }
        )
    }
}

@Composable
private fun BarangKasirCard(
    barang: BarangEntity,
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
                Text(barang.nama, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    text = "${FormatUtil.formatRupiah(barang.hargaJual)} / ${barang.satuan}",
                    fontSize = 14.sp,
                    color = CyanPrimary,
                    fontWeight = FontWeight.Medium
                )
            }
            FilledIconButton(
                onClick = onClick,
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = CyanPrimary),
                modifier = Modifier.size(36.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah", tint = MaterialTheme.colorScheme.onPrimary)
            }
        }
    }
}

@Composable
private fun DialogInputJumlah(
    barang: BarangEntity,
    jumlahAwal: String,
    judul: String,
    onDismiss: () -> Unit,
    onConfirm: (BigDecimal) -> Unit
) {
    var inputText by remember { mutableStateOf(jumlahAwal) }
    val jumlahParsed = FormatUtil.parseDecimal(inputText)
    val subtotalPratinjau = FormatUtil.hitungSubtotal(barang.hargaJual, jumlahParsed)
    val valid = jumlahParsed > BigDecimal.ZERO

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(judul, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${barang.nama} (${FormatUtil.formatRupiah(barang.hargaJual)} / ${barang.satuan})")

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    label = { Text("Jumlah (${barang.satuan})") },
                    placeholder = { Text(if (barang.dukungDesimal) "Contoh: 0,5 atau 2,5" else "Contoh: 1 atau 2") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (barang.dukungDesimal) KeyboardType.Decimal else KeyboardType.Number
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Tombol cepat khusus barang desimal (kg/L)
                if (barang.dukungDesimal) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf("0.25", "0.5", "1.5", "2.5").forEach { preset ->
                            FilterChip(
                                selected = inputText.replace(",", ".") == preset,
                                onClick = { inputText = preset.replace(".", ",") },
                                label = { Text(preset.replace(".", ",")) }
                            )
                        }
                    }
                }

                Text(
                    text = "Subtotal: ${FormatUtil.formatRupiah(subtotalPratinjau)}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = CyanPrimary
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(jumlahParsed) },
                enabled = valid,
                colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary)
            ) {
                Text("Simpan")
            }
        }
    )
}
