package com.gawangtanubi.myappbd_04

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.net.URLEncoder

class PaymentActivity : AppCompatActivity() {

    private lateinit var tvOrderInfo: TextView
    private lateinit var tvNominalBayar: TextView
    private lateinit var tvStatusSaatIni: TextView
    private lateinit var btnSimulasiBayar: Button
    private lateinit var btnSelesaiKembali: Button

    private val supabaseBaseUrl = "https://nmbkjnioekebismrxdyp.supabase.co/rest/v1"
    private val supabaseApiKey = "sb_publishable_w4oHKA-8X2c8Waj2GkPRcA_Aqd68Ttj"

    // Akan diisi otomatis dari tabel profil_bisnis di Supabase
    private var nomorWaAdminDb: String = ""
    private var namaTokoDb: String = "Toko UMKM"

    private val client = OkHttpClient()
    private val gson = Gson()

    private var orderId: Long = 0
    private var namaPembeli: String = ""
    private var totalBayar: Int = 0
    private var detailPesanan: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment)

        tvOrderInfo = findViewById(R.id.tvOrderInfo)
        tvNominalBayar = findViewById(R.id.tvNominalBayar)
        tvStatusSaatIni = findViewById(R.id.tvStatusSaatIni)
        btnSimulasiBayar = findViewById(R.id.btnSimulasiBayar)
        btnSelesaiKembali = findViewById(R.id.btnBatalBayar)

        orderId = intent.getLongExtra("EXTRA_ORDER_ID", 0L)
        namaPembeli = intent.getStringExtra("EXTRA_NAMA_PEMBELI") ?: "Pelanggan"
        totalBayar = intent.getIntExtra("EXTRA_TOTAL_BAYAR", 0)
        detailPesanan = intent.getStringExtra("EXTRA_DETAIL_PESANAN") ?: ""

        tvOrderInfo.text = "Order ID: #$orderId\nPemesan: $namaPembeli"
        tvNominalBayar.text = "Rp $totalBayar"

        // Ambil nomor WhatsApp Admin terbaru yang tersimpan di DB
        ambilNomorWaDariProfilBisnis()

        btnSimulasiBayar.setOnClickListener {
            eksekusiUpdateStatusLunas()
        }

        btnSelesaiKembali.setOnClickListener {
            kembaliKeDashboard()
        }
    }

    private fun ambilNomorWaDariProfilBisnis() {
        val request = Request.Builder()
            .url("$supabaseBaseUrl/profil_bisnis?id=eq.1&select=*")
            .addHeader("apikey", supabaseApiKey)
            .addHeader("Authorization", "Bearer $supabaseApiKey")
            .get()
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {}

            override fun onResponse(call: Call, response: Response) {
                val json = response.body?.string()
                if (response.isSuccessful && !json.isNullOrEmpty()) {
                    val type = object : TypeToken<List<ProfilBisnis>>() {}.type
                    val listProfil: List<ProfilBisnis> = gson.fromJson(json, type)
                    if (listProfil.isNotEmpty()) {
                        nomorWaAdminDb = listProfil[0].noWhatsapp.trim()
                        namaTokoDb = listProfil[0].namaToko.trim()
                    }
                }
            }
        })
    }

    private fun eksekusiUpdateStatusLunas() {
        btnSimulasiBayar.isEnabled = false
        btnSimulasiBayar.text = "Memverifikasi Pembayaran..."

        val jsonUpdate = """{"status_pembayaran": "PAID"}"""
        val body = jsonUpdate.toRequestBody("application/json; charset=utf-8".toMediaType())

        val request = Request.Builder()
            .url("$supabaseBaseUrl/orders?id=eq.$orderId")
            .addHeader("apikey", supabaseApiKey)
            .addHeader("Authorization", "Bearer $supabaseApiKey")
            .addHeader("Content-Type", "application/json")
            .patch(body)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@PaymentActivity, "Gagal koneksi!", Toast.LENGTH_SHORT).show()
                    btnSimulasiBayar.isEnabled = true
                    btnSimulasiBayar.text = "Coba Bayar Lagi"
                }
            }

            override fun onResponse(call: Call, response: Response) {
                runOnUiThread {
                    if (response.isSuccessful) {
                        tvStatusSaatIni.text = "Status: LUNAS (PAID)"
                        tvStatusSaatIni.setTextColor(Color.parseColor("#2E7D32"))
                        btnSimulasiBayar.text = "Sudah Dibayar (Lunas)"
                        btnSelesaiKembali.text = "Kembali ke Beranda"

                        Toast.makeText(this@PaymentActivity, "Pembayaran Berhasil!", Toast.LENGTH_SHORT).show()
                        kirimStrukKeWhatsApp()
                    } else {
                        Toast.makeText(this@PaymentActivity, "Gagal validasi server!", Toast.LENGTH_SHORT).show()
                        btnSimulasiBayar.isEnabled = true
                    }
                }
            }
        })
    }

    private fun kirimStrukKeWhatsApp() {
        if (nomorWaAdminDb.isEmpty()) {
            Toast.makeText(this, "Nomor WA Admin belum diatur di Profil Bisnis!", Toast.LENGTH_LONG).show()
            return
        }

        try {
            val templatePesan = """
                *BUKTI PEMBAYARAN LUNAS - $namaTokoDb*
                -------------------------------------
                *No. Transaksi:* #$orderId
                *Nama:* $namaPembeli
                *Total Bayar:* Rp $totalBayar
                *Status:* SUDAH DIBAYAR (LUNAS)
                -------------------------------------
                *Detail Pesanan:*
                $detailPesanan
                -------------------------------------
                Pembayaran terverifikasi sistem. Mohon diproses!
            """.trimIndent()

            val pesanEncoded = URLEncoder.encode(templatePesan, "UTF-8")
            val urlWA = "https://wa.me/$nomorWaAdminDb?text=$pesanEncoded"

            val intentWA = Intent(Intent.ACTION_VIEW)
            intentWA.data = Uri.parse(urlWA)
            startActivity(intentWA)
        } catch (e: Exception) {
            Toast.makeText(this, "Aplikasi WhatsApp tidak ditemukan!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun kembaliKeDashboard() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        startActivity(intent)
        finish()
    }
}