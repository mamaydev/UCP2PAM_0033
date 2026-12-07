package com.mamay.ternakku.repositori

import android.content.Context
import androidx.core.content.edit

private const val NAMA_PREFS = "sesi_ternakku"
private const val KEY_TOKEN = "token"
private const val KEY_USERNAME = "username"

interface SesiRepository {
    fun ambilToken(): String?
    fun ambilUsername(): String?
    fun simpanSesi(token: String, username: String)
    fun hapusSesi()
}

class PrefsSesiRepository(context: Context) : SesiRepository {
    private val prefs = context.applicationContext
        .getSharedPreferences(NAMA_PREFS, Context.MODE_PRIVATE)

    override fun ambilToken(): String? =
        prefs.getString(KEY_TOKEN, null)?.takeIf { it.isNotBlank() }

    override fun ambilUsername(): String? =
        prefs.getString(KEY_USERNAME, null)?.takeIf { it.isNotBlank() }

    override fun simpanSesi(token: String, username: String) {
        prefs.edit {
            putString(KEY_TOKEN, token)
            putString(KEY_USERNAME, username)
        }
    }

    override fun hapusSesi() {
        prefs.edit {
            remove(KEY_TOKEN)
            remove(KEY_USERNAME)
        }
    }
}
