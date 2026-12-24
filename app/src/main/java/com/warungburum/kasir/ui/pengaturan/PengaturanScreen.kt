package com.warungburum.kasir.ui.pengaturan

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.warungburum.kasir.ui.theme.CyanContainer
import com.warungburum.kasir.ui.theme.CyanPrimary
import com.warungburum.kasir.ui.theme.ErrorRed
import com.warungburum.kasir.ui.theme.SurfaceGray
import com.warungburum.kasir.ui.theme.TextMuted

@Composable
fun PengaturanScreen(viewModel: PengaturanViewModel) {
    val context = LocalContext.current
    val namaWarung by viewModel.namaWarung.collectAsState()
    val pesanStatus by viewModel.pesanStatus.collectAsState()
    val sedangProses by viewModel.sedangProses.collectAsState()

    var inputNamaWarung by remember(namaWarung) { mutableStateOf(namaWarung) }
    var tampilkanDialogHapus by remember { mutableStateOf(false) }

    // Launcher untuk menyimpan file backup JSON
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) viewModel.eksporBackup(context, uri)
    }

    // Launcher untuk memilih file backup JSON
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.imporBackup(context, uri)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Pengaturan",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = CyanPrimary
        )

        // Notifikasi status backup / simpan
        pesanStatus?.let { pesan ->
            Surface(
                color = CyanContainer,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(pesan, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    TextButton(onClick = { viewModel.bersihkanPesan() }) {
                        Text("OK", color = CyanPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // ===== NAMA WARUNG =====
        Surface(
            color = SurfaceGray,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Store, contentDescription = null, tint = CyanPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Identitas Warung", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                OutlinedTextField(
                    value = inputNamaWarung,
                    onValueChange = { inputNamaWarung = it },
                    label = { Text("Nama Warung") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = { viewModel.simpanNamaWarung(inputNamaWarung) },
                    enabled = inputNamaWarung.isNotBlank() && !sedangProses,
                    colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Simpan Nama")
                }
            }
        }

        // ===== BACKUP & PEMULIHAN DATA =====
        Surface(
            color = SurfaceGray,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Backup & Pemulihan Data", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(
                    "Backup mencakup seluruh daftar barang dan riwayat transaksi dalam format JSON lokal (offline).",
                    fontSize = 13.sp,
                    color = TextMuted
                )

                Button(
                    onClick = { exportLauncher.launch("backup_warung_bu_rum.json") },
                    enabled = !sedangProses,
                    colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Default.CloudUpload, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ekspor Backup Data (.json)")
                }

                OutlinedButton(
                    onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                    enabled = !sedangProses,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Default.CloudDownload, contentDescription = null, tint = CyanPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Impor / Pulihkan Backup", color = CyanPrimary)
                }
            }
        }

        // ===== HAPUS DATA =====
        Surface(
            color = SurfaceGray,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Zona Bahaya", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = ErrorRed)
                Text(
                    "Menghapus seluruh daftar barang dan riwayat transaksi secara permanen.",
                    fontSize = 13.sp,
                    color = TextMuted
                )
                OutlinedButton(
                    onClick = { tampilkanDialogHapus = true },
                    enabled = !sedangProses,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Default.DeleteForever, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Hapus Semua Data")
                }
            }
        }

        // ===== INFORMASI VERSI =====
        Surface(
            color = SurfaceGray,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Info, contentDescription = null, tint = CyanPrimary)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("Kasir Warung Bu Rum", fontWeight = FontWeight.SemiBold)
                    Text("Versi 1.0.0 • Offline (Room Database)", fontSize = 12.sp, color = TextMuted)
                }
            }
        }
    }

    // Dialog Konfirmasi Hapus Data
    if (tampilkanDialogHapus) {
        AlertDialog(
            onDismissRequest = { tampilkanDialogHapus = false },
            title = { Text("Hapus Semua Data?", fontWeight = FontWeight.Bold, color = ErrorRed) },
            text = {
                Text("Seluruh daftar barang dan riwayat transaksi akan dihapus permanen. Pastikan kamu sudah melakukan Ekspor Backup terlebih dahulu.")
            },
            dismissButton = {
                TextButton(onClick = { tampilkanDialogHapus = false }) { Text("Batal") }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.hapusSemuaData()
                        tampilkanDialogHapus = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                ) {
                    Text("Ya, Hapus")
                }
            }
        )
    }
}
