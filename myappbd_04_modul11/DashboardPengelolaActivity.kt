package com.gawangtanubi.myappbd_04

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import okhttp3.*
import java.io.IOException

class DashboardPengelolaActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager
    private lateinit var tvTotalOmset: TextView

    private val supabaseOrdersUrl = "https://nmbkjnioekebismrxdyp.supabase.co/rest/v1/orders"
    private val supabaseApiKey = "sb_publishable_w4oHKA-8X2c8Waj2GkPRcA_Aqd68Ttj"
    private val client = OkHttpClient()
    private val gson = Gson()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard_pengelola)

        sessionManager = SessionManager(this)
        val role = sessionManager.ambilRole()

        val tvHeaderRole = findViewById<TextView>(R.id.tvHeaderRole)
        val tvSubHeaderNama = findViewById<TextView>(R.id.tvSubHeaderNama)
        val cardOmsetOwner = findViewById<LinearLayout>(R.id.cardOmsetOwner)
        tvTotalOmset = findViewById(R.id.tvTotalOmset)

        val btnMenuKelolaProduk = findViewById<Button>(R.id.btnMenuKelolaProduk)
        val btnMenuOrderan = findViewById<Button>(R.id.btnMenuOrderan)
        val btnMenuLihatMember = findViewById<Button>(R.id.btnMenuLihatMember)
        val btnMenuKelolaAdmin = findViewById<Button>(R.id.btnMenuKelolaAdmin)
        val btnMenuKelolaProfil = findViewById<Button>(R.id.btnMenuKelolaProfil)
        val btnKeModeToko = findViewById<Button>(R.id.btnKeModeToko)

        tvHeaderRole.text = "Dashboard $role"
        tvSubHeaderNama.text = "Pengelola: ${sessionManager.ambilNama()}"

        // Pembatasan Hak Akses OWNER vs ADMIN
        if (role == "OWNER") {
            cardOmsetOwner.visibility = View.VISIBLE
            btnMenuKelolaAdmin.visibility = View.VISIBLE
            btnMenuKelolaProfil.visibility = View.VISIBLE
            hitungOmsetDariSupabase()
        } else {
            // ADMIN tidak bisa melihat omset, tambah admin, maupun ubah profil bisnis
            cardOmsetOwner.visibility = View.GONE
            btnMenuKelolaAdmin.visibility = View.GONE
            btnMenuKelolaProfil.visibility = View.GONE
        }

        val btnMenuProduksi = findViewById<Button>(R.id.btnMenuProduksi)
        btnMenuProduksi.setOnClickListener {
            startActivity(Intent(this, ProduksiActivity::class.java))
        }

        btnMenuKelolaProduk.setOnClickListener {
            startActivity(Intent(this, KelolaProdukActivity::class.java))
        }

        btnMenuOrderan.setOnClickListener {
            startActivity(Intent(this, DaftarOrderActivity::class.java))
        }

        btnMenuLihatMember.setOnClickListener {
            val intent = Intent(this, DaftarUserActivity::class.java)
            intent.putExtra("TARGET_ROLE", "MEMBER")
            startActivity(intent)
        }

        btnMenuKelolaAdmin.setOnClickListener {
            val intent = Intent(this, DaftarUserActivity::class.java)
            intent.putExtra("TARGET_ROLE", "ADMIN")
            startActivity(intent)
        }

        btnMenuKelolaProfil.setOnClickListener {
            startActivity(Intent(this, ProfilBisnisActivity::class.java))
        }

        btnKeModeToko.setOnClickListener {
            finish()
        }
    }

    private fun hitungOmsetDariSupabase() {
        val request = Request.Builder()
            .url("$supabaseOrdersUrl?status_pembayaran=eq.PAID&select=total_bayar")
            .addHeader("apikey", supabaseApiKey)
            .addHeader("Authorization", "Bearer $supabaseApiKey")
            .get()
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {}
            override fun onResponse(call: Call, response: Response) {
                val json = response.body?.string()
                if (response.isSuccessful && !json.isNullOrEmpty()) {
                    val type = object : TypeToken<List<OrderModel>>() {}.type
                    val orders: List<OrderModel> = gson.fromJson(json, type)
                    val totalOmset = orders.sumOf { it.totalBayar }
                    runOnUiThread {
                        tvTotalOmset.text = "Rp $totalOmset"
                    }
                }
            }
        })
    }
}