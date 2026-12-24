package com.warungburum.kasir.ui.pengaturan

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.warungburum.kasir.data.preferences.WarungPreferences
import com.warungburum.kasir.data.repository.WarungRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PengaturanViewModel(
    private val repository: WarungRepository,
    private val preferences: WarungPreferences
) : ViewModel() {

    val namaWarung: StateFlow<String> = preferences.namaWarung
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), WarungPreferences.DEFAULT_NAMA_WARUNG)

    private val _pesanStatus = MutableStateFlow<String?>(null)
    val pesanStatus: StateFlow<String?> = _pesanStatus

    private val _sedangProses = MutableStateFlow(false)
    val sedangProses: StateFlow<Boolean> = _sedangProses

    fun simpanNamaWarung(namaBaru: String) {
        viewModelScope.launch {
            preferences.simpanNamaWarung(namaBaru)
            _pesanStatus.value = "Nama warung berhasil diperbarui"
        }
    }

    fun eksporBackup(context: Context, uri: Uri) {
        viewModelScope.launch {
            _sedangProses.value = true
            try {
                val payload = withContext(Dispatchers.IO) {
                    BackupPayload(
                        namaWarung = preferences.namaWarung.first(),
                        daftarBarang = repository.getAllBarangOnce(),
                        riwayatTransaksi = repository.getAllTransaksiOnce()
                    )
                }
                val jsonString = BackupJsonHelper.gson.toJson(payload)
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { stream ->
                        stream.write(jsonString.toByteArray(Charsets.UTF_8))
                    }
                }
                _pesanStatus.value = "Backup berhasil disimpan (${payload.daftarBarang.size} barang, ${payload.riwayatTransaksi.size} transaksi)"
            } catch (e: Exception) {
                _pesanStatus.value = "Gagal membuat backup: ${e.localizedMessage ?: "error"}"
            } finally {
                _sedangProses.value = false
            }
        }
    }

    fun imporBackup(context: Context, uri: Uri) {
        viewModelScope.launch {
            _sedangProses.value = true
            try {
                val jsonString = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        stream.bufferedReader(Charsets.UTF_8).readText()
                    }
                }
                if (jsonString.isNullOrBlank()) {
                    _pesanStatus.value = "File backup kosong atau tidak valid"
                    return@launch
                }

                val payload = BackupJsonHelper.gson.fromJson(jsonString, BackupPayload::class.java)
                if (payload == null || payload.daftarBarang.isEmpty()) {
                    _pesanStatus.value = "Format file backup tidak dikenali"
                    return@launch
                }

                withContext(Dispatchers.IO) {
                    repository.restoreBackup(payload.daftarBarang, payload.riwayatTransaksi)
                    preferences.simpanNamaWarung(payload.namaWarung)
                }
                _pesanStatus.value = "Backup berhasil dipulihkan (${payload.daftarBarang.size} barang, ${payload.riwayatTransaksi.size} transaksi)"
            } catch (e: Exception) {
                _pesanStatus.value = "Gagal memulihkan backup: ${e.localizedMessage ?: "format salah"}"
            } finally {
                _sedangProses.value = false
            }
        }
    }

    fun hapusSemuaData() {
        viewModelScope.launch {
            _sedangProses.value = true
            try {
                withContext(Dispatchers.IO) {
                    repository.restoreBackup(emptyList(), emptyList())
                }
                _pesanStatus.value = "Seluruh data barang dan transaksi telah dihapus"
            } finally {
                _sedangProses.value = false
            }
        }
    }

    fun bersihkanPesan() {
        _pesanStatus.value = null
    }
}
