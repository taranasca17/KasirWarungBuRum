package com.warungburum.kasir.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "warung_settings")

class WarungPreferences(private val context: Context) {
    companion object {
        private val KEY_NAMA_WARUNG = stringPreferencesKey("nama_warung")
        const val DEFAULT_NAMA_WARUNG = "Warung Bu Rum"
    }

    val namaWarung: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_NAMA_WARUNG] ?: DEFAULT_NAMA_WARUNG
    }

    suspend fun simpanNamaWarung(nama: String) {
        val namaBersih = nama.trim().ifEmpty { DEFAULT_NAMA_WARUNG }
        context.dataStore.edit { prefs ->
            prefs[KEY_NAMA_WARUNG] = namaBersih
        }
    }
}
