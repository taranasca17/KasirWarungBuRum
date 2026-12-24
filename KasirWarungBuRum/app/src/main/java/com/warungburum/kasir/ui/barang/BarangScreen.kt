package com.warungburum.kasir.ui.barang

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.warungburum.kasir.data.local.BarangEntity
import com.warungburum.kasir.ui.theme.CyanPrimary
import com.warungburum.kasir.ui.theme.ErrorRed
import com.warungburum.kasir.ui.theme.SurfaceGray
import com.warungburum.kasir.ui.theme.TextMuted
import com.warungburum.kasir.util.FormatUtil
import java.math.BigDecimal

private val SATUAN_BAWAAN = listOf(
    "kg", "g", "L", "ml", "pcs", "butir", "bungkus", "botol", "sachet"
)

private val SATUAN_DESIMAL_DEFAULT = setOf("kg", "g", "L", "ml")

@Composable
fun BarangScreen(viewModel: BarangViewModel) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val daftarBarang by viewModel.daftarBarang.collectAsState()

    var tampilkanDialogTambah by remember { mutableStateOf(false) }
    var barangDiedit by remember { mutableStateOf<BarangEntity?>(null) }
    var barangDihapus by remember { mutableStateOf<BarangEntity?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { tampilkanDialogTambah = true },
                containerColor = CyanPrimary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Barang")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Daftar Barang",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = CyanPrimary
            )
            Text(
                text = "${daftarBarang.size} barang tersimpan",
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
            if (daftarBarang.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Inventory2,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Barang tidak ditemukan", color = TextMuted)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 84.dp)
                ) {
                    items(daftarBarang, key = { it.id }) { barang ->
                        BarangManageCard(
                            barang = barang,
                            onEdit = { barangDiedit = barang },
                            onDelete = { barangDihapus = barang }
                        )
                    }
                }
            }
        }
    }

    // Dialog Tambah Barang
    if (tampilkanDialogTambah) {
        DialogFormBarang(
            judul = "Tambah Barang Baru",
            barangAwal = null,
            onDismiss = { tampilkanDialogTambah = false },
            onSimpan = { nama, harga, satuan, dukungDesimal ->
                viewModel.tambahBarang(nama, harga, satuan, dukungDesimal)
                tampilkanDialogTambah = false
            }
        )
    }

    // Dialog Edit Barang
    barangDiedit?.let { barang ->
        DialogFormBarang(
            judul = "Edit Barang",
            barangAwal = barang,
            onDismiss = { barangDiedit = null },
            onSimpan = { nama, harga, satuan, dukungDesimal ->
                viewModel.editBarang(barang, nama, harga, satuan, dukungDesimal)
                barangDiedit = null
            }
        )
    }

    // Dialog Konfirmasi Hapus
    barangDihapus?.let { barang ->
        AlertDialog(
            onDismissRequest = { barangDihapus = null },
            title = { Text("Hapus Barang?", fontWeight = FontWeight.Bold, color = ErrorRed) },
            text = {
                Text("Yakin ingin menghapus \"${barang.nama}\"? Riwayat transaksi lama tetap aman dan tidak akan berubah.")
            },
            dismissButton = {
                TextButton(onClick = { barangDihapus = null }) { Text("Batal") }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.hapusBarang(barang)
                        barangDihapus = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                ) {
                    Text("Hapus")
                }
            }
        )
    }
}

@Composable
private fun BarangManageCard(
    barang: BarangEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        color = SurfaceGray,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(barang.nama, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    text = "${FormatUtil.formatRupiah(barang.hargaJual)} / ${barang.satuan}",
                    fontSize = 14.sp,
                    color = CyanPrimary,
                    fontWeight = FontWeight.Medium
                )
                if (barang.dukungDesimal) {
                    Text(
                        text = "Mendukung berat desimal (contoh: 0,5 ${barang.satuan})",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = CyanPrimary)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = ErrorRed)
            }
        }
    }
}

@Composable
private fun DialogFormBarang(
    judul: String,
    barangAwal: BarangEntity?,
    onDismiss: () -> Unit,
    onSimpan: (nama: String, harga: BigDecimal, satuan: String, dukungDesimal: Boolean) -> Unit
) {
    var nama by remember { mutableStateOf(barangAwal?.nama ?: "") }
    var hargaText by remember { mutableStateOf(barangAwal?.hargaJual?.toPlainString() ?: "") }
    var satuanDipilih by remember { mutableStateOf(barangAwal?.satuan ?: "pcs") }
    var gunakanSatuanKustom by remember {
        mutableStateOf(barangAwal != null && barangAwal.satuan !in SATUAN_BAWAAN)
    }
    var satuanKustom by remember {
        mutableStateOf(if (barangAwal != null && barangAwal.satuan !in SATUAN_BAWAAN) barangAwal.satuan else "")
    }
    var dukungDesimal by remember {
        mutableStateOf(barangAwal?.dukungDesimal ?: false)
    }

    val hargaParsed = FormatUtil.parseDecimal(hargaText)
    val satuanFinal = if (gunakanSatuanKustom) satuanKustom.trim() else satuanDipilih
    val formValid = nama.isNotBlank() && hargaParsed > BigDecimal.ZERO && satuanFinal.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(judul, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text("Nama Barang") },
                    placeholder = { Text("Contoh: Beras") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = hargaText,
                    onValueChange = { hargaText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Harga Jual (Rp)") },
                    placeholder = { Text("Contoh: 15000") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Pilih Satuan", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextMuted)

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(SATUAN_BAWAAN) { s ->
                        FilterChip(
                            selected = !gunakanSatuanKustom && satuanDipilih == s,
                            onClick = {
                                gunakanSatuanKustom = false
                                satuanDipilih = s
                                dukungDesimal = s in SATUAN_DESIMAL_DEFAULT
                            },
                            label = { Text(s) }
                        )
                    }
                    item {
                        FilterChip(
                            selected = gunakanSatuanKustom,
                            onClick = { gunakanSatuanKustom = true },
                            label = { Text("Lainnya") }
                        )
                    }
                }

                if (gunakanSatuanKustom) {
                    OutlinedTextField(
                        value = satuanKustom,
                        onValueChange = { satuanKustom = it },
                        label = { Text("Satuan Kustom") },
                        placeholder = { Text("Contoh: ikat, dus, krat") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Dukung angka desimal?", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Text(
                            "Aktifkan untuk berat seperti 0,5 kg atau 1,5 L",
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }
                    Switch(
                        checked = dukungDesimal,
                        onCheckedChange = { dukungDesimal = it }
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        },
        confirmButton = {
            Button(
                onClick = { onSimpan(nama, hargaParsed, satuanFinal, dukungDesimal) },
                enabled = formValid,
                colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary)
            ) {
                Text("Simpan")
            }
        }
    )
}
