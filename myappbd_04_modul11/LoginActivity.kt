package com.gawangtanubi.myappbd_04

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException

class LoginActivity : AppCompatActivity() {

    private lateinit var tvTitleAuth: TextView
    private lateinit var etNama: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnSubmitAuth: Button
    private lateinit var btnSwitchMode: Button

    private var isModeRegister = false
    private lateinit var sessionManager: SessionManager

    private val supabaseUrl = "https://nmbkjnioekebismrxdyp.supabase.co/rest/v1/users_umkm"
    private val supabaseApiKey = "sb_publishable_w4oHKA-8X2c8Waj2GkPRcA_Aqd68Ttj"
    private val client = OkHttpClient()
    private val gson = Gson()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        sessionManager = SessionManager(this)

        tvTitleAuth = findViewById(R.id.tvTitleAuth)
        etNama = findViewById(R.id.etNamaLengkap)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnSubmitAuth = findViewById(R.id.btnLogin)
        btnSwitchMode = findViewById(R.id.btnRegister)

        aturTampilanMode()

        btnSwitchMode.setOnClickListener {
            isModeRegister = !isModeRegister
            aturTampilanMode()
        }

        btnSubmitAuth.setOnClickListener {
            if (isModeRegister) prosesDaftarMember() else prosesLogin()
        }
    }

    private fun aturTampilanMode() {
        if (isModeRegister) {
            tvTitleAuth.text = "Registrasi Member Baru"
            etNama.visibility = View.VISIBLE
            btnSubmitAuth.text = "Daftar Sebagai Member"
            btnSwitchMode.text = "Sudah punya akun? Login di sini"
        } else {
            tvTitleAuth.text = "Login (Owner / Admin / Member)"
            etNama.visibility = View.GONE
            btnSubmitAuth.text = "Masuk"
            btnSwitchMode.text = "Belum punya akun? Daftar Member"
        }
    }

    private fun prosesLogin() {
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Email dan password wajib diisi!", Toast.LENGTH_SHORT).show()
            return
        }

        val url = "$supabaseUrl?email=eq.$email&password=eq.$password&select=*"
        val request = Request.Builder()
            .url(url)
            .addHeader("apikey", supabaseApiKey)
            .addHeader("Authorization", "Bearer $supabaseApiKey")
            .get()
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread { Toast.makeText(this@LoginActivity, "Gagal koneksi server!", Toast.LENGTH_SHORT).show() }
            }

            override fun onResponse(call: Call, response: Response) {
                val json = response.body?.string()
                if (response.isSuccessful && !json.isNullOrEmpty()) {
                    val type = object : TypeToken<List<UserUmkm>>() {}.type
                    val users: List<UserUmkm> = gson.fromJson(json, type)

                    runOnUiThread {
                        if (users.isNotEmpty()) {
                            val user = users[0]
                            sessionManager.simpanSesi(user.nama, user.email, user.role)
                            Toast.makeText(this@LoginActivity, "Login berhasil sebagai ${user.role}", Toast.LENGTH_SHORT).show()

                            if (user.role == "OWNER" || user.role == "ADMIN") {
                                startActivity(Intent(this@LoginActivity, DashboardPengelolaActivity::class.java))
                            }
                            finish()
                        } else {
                            Toast.makeText(this@LoginActivity, "Email atau password salah!", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        })
    }

    private fun prosesDaftarMember() {
        val nama = etNama.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()

        if (nama.isEmpty() || email.isEmpty() || password.length < 6) {
            Toast.makeText(this, "Lengkapi data & password minimal 6 karakter!", Toast.LENGTH_SHORT).show()
            return
        }

        val jsonPayload = """
            {
                "nama": "$nama",
                "email": "$email",
                "password": "$password",
                "role": "MEMBER"
            }
        """.trimIndent()

        val request = Request.Builder()
            .url(supabaseUrl)
            .addHeader("apikey", supabaseApiKey)
            .addHeader("Authorization", "Bearer $supabaseApiKey")
            .addHeader("Content-Type", "application/json")
            .post(jsonPayload.toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread { Toast.makeText(this@LoginActivity, "Gagal koneksi!", Toast.LENGTH_SHORT).show() }
            }

            override fun onResponse(call: Call, response: Response) {
                runOnUiThread {
                    if (response.isSuccessful) {
                        Toast.makeText(this@LoginActivity, "Registrasi Member berhasil! Silakan Login.", Toast.LENGTH_LONG).show()
                        isModeRegister = false
                        aturTampilanMode()
                    } else {
                        Toast.makeText(this@LoginActivity, "Email sudah terdaftar!", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        })
    }
}