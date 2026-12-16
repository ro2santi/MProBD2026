package com.gawangtanubi.myappbd_04

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("UMKM_SESSION", Context.MODE_PRIVATE)

    fun simpanSesi(nama: String, email: String, role: String) {
        prefs.edit().apply {
            putBoolean("is_logged_in", true)
            putString("user_nama", nama)
            putString("user_email", email)
            putString("user_role", role)
            apply()
        }
    }

    fun perbaruiNamaSesi(namaBaru: String) {
        prefs.edit().putString("user_nama", namaBaru).apply()
    }

    fun sudahLogin(): Boolean = prefs.getBoolean("is_logged_in", false)
    fun ambilNama(): String = prefs.getString("user_nama", "Pembeli Umum") ?: "Pembeli Umum"
    fun ambilEmail(): String = prefs.getString("user_email", "") ?: ""
    fun ambilRole(): String = prefs.getString("user_role", "PUBLIC") ?: "PUBLIC"

    fun logout() {
        prefs.edit().clear().apply()
    }
}