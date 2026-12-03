package com.gawangtanubi.myappbd_04

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException

class DaftarUserActivity : AppCompatActivity() {

    private lateinit var rvUsers: RecyclerView
    private var targetRole = "MEMBER"
    private val supabaseUrl = "https://nmbkjnioekebismrxdyp.supabase.co/rest/v1/users_umkm"
    private val supabaseApiKey = "sb_publishable_w4oHKA-8X2c8Waj2GkPRcA_Aqd68Ttj"
    private val client = OkHttpClient()
    private val gson = Gson()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_daftar_user)

        targetRole = intent.getStringExtra("TARGET_ROLE") ?: "MEMBER"
        val currentRole = SessionManager(this).ambilRole()

        val tvJudul = findViewById<TextView>(R.id.tvJudulDaftarUser)
        val layoutTambahAdmin = findViewById<LinearLayout>(R.id.layoutTambahAdmin)
        rvUsers = findViewById(R.id.rvUsers)
        rvUsers.layoutManager = LinearLayoutManager(this)

        tvJudul.text = if (targetRole == "ADMIN") "Kelola Daftar Admin" else "Daftar Member Terdaftar"

        // Form tambah Admin hanya muncul jika dibuka oleh OWNER untuk role ADMIN
        if (currentRole == "OWNER" && targetRole == "ADMIN") {
            layoutTambahAdmin.visibility = View.VISIBLE
            val etNama = findViewById<EditText>(R.id.etAdminNama)
            val etEmail = findViewById<EditText>(R.id.etAdminEmail)
            val etPass = findViewById<EditText>(R.id.etAdminPassword)
            val btnTambah = findViewById<Button>(R.id.btnTambahAdmin)

            btnTambah.setOnClickListener {
                val nama = etNama.text.toString().trim()
                val email = etEmail.text.toString().trim()
                val pass = etPass.text.toString().trim()
                if (nama.isNotEmpty() && email.isNotEmpty() && pass.length >= 6) {
                    tambahAdminBaru(nama, email, pass) {
                        etNama.text.clear()
                        etEmail.text.clear()
                        etPass.text.clear()
                    }
                } else {
                    Toast.makeText(this, "Isi data lengkap (password min 6 karakter)", Toast.LENGTH_SHORT).show()
                }
            }
        }

        ambilDaftarUser()
    }

    private fun ambilDaftarUser() {
        val request = Request.Builder()
            .url("$supabaseUrl?role=eq.$targetRole&select=*&order=id.desc")
            .addHeader("apikey", supabaseApiKey)
            .addHeader("Authorization", "Bearer $supabaseApiKey")
            .get()
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {}
            override fun onResponse(call: Call, response: Response) {
                val json = response.body?.string()
                if (response.isSuccessful && !json.isNullOrEmpty()) {
                    val type = object : TypeToken<List<UserUmkm>>() {}.type
                    val users: List<UserUmkm> = gson.fromJson(json, type)
                    runOnUiThread {
                        rvUsers.adapter = UserAdapter(users)
                    }
                }
            }
        })
    }

    private fun tambahAdminBaru(nama: String, email: String, pass: String, onSuccess: () -> Unit) {
        val json = """{"nama": "$nama", "email": "$email", "password": "$pass", "role": "ADMIN"}"""
        val request = Request.Builder()
            .url(supabaseUrl)
            .addHeader("apikey", supabaseApiKey)
            .addHeader("Authorization", "Bearer $supabaseApiKey")
            .addHeader("Content-Type", "application/json")
            .post(json.toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {}
            override fun onResponse(call: Call, response: Response) {
                runOnUiThread {
                    if (response.isSuccessful) {
                        Toast.makeText(this@DaftarUserActivity, "Admin berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
                        onSuccess()
                        ambilDaftarUser()
                    } else {
                        Toast.makeText(this@DaftarUserActivity, "Gagal: Email sudah digunakan!", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        })
    }

    inner class UserAdapter(private val items: List<UserUmkm>) : RecyclerView.Adapter<UserAdapter.VH>() {
        inner class VH(v: View) : RecyclerView.ViewHolder(v) {
            val tv1: TextView = v.findViewById(android.R.id.text1)
            val tv2: TextView = v.findViewById(android.R.id.text2)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val view = LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_2, parent, false)
            return VH(view)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val u = items[position]
            holder.tv1.text = "${u.nama} (${u.role})"
            holder.tv2.text = u.email
        }

        override fun getItemCount(): Int = items.size
    }
}