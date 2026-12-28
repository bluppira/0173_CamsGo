/*
 * File    : TokenStore.kt
 * Package : com.example.projectakhir.data.local
 * Fungsi  : Penyimpanan lokal dengan DataStore (bukan Room).
 * Isi     : accessToken, refreshToken -> token login
 *           notifEnabled              -> pilihan izinkan notifikasi
 *           save(), saveNotif(), clear() (hapus token saat logout)
 *           SessionEvents -> pemberitahuan sesi berakhir, diterima
 *                            AppNavigation untuk membuka halaman Login
 */
package com.example.projectakhir.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "auth")

object SessionEvents {
    val expired = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
}

class TokenStore(private val context: Context) {
    private val accessKey = stringPreferencesKey("access_token")
    private val refreshKey = stringPreferencesKey("refresh_token")
    private val notifKey = booleanPreferencesKey("notif_enabled")

    val accessToken: Flow<String?> = context.dataStore.data.map { it[accessKey] }
    val refreshToken: Flow<String?> = context.dataStore.data.map { it[refreshKey] }
    val notifEnabled: Flow<Boolean> = context.dataStore.data.map { it[notifKey] ?: true }

    suspend fun save(access: String, refresh: String) {
        context.dataStore.edit {
            it[accessKey] = access
            it[refreshKey] = refresh
        }
    }

    suspend fun saveNotif(enabled: Boolean) {
        context.dataStore.edit { it[notifKey] = enabled }
    }

    // Hanya token yang dihapus; pilihan notifikasi tetap tersimpan
    suspend fun clear() {
        context.dataStore.edit {
            it.remove(accessKey)
            it.remove(refreshKey)
        }
    }
}
// ===== AKHIR FILE =====