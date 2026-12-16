package com.gawangtanubi.myappbd_04

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException

class CheckoutActivity : AppCompatActivity() {

    private val supabaseBaseUrl = "https://nmbkjnioekebismrxdyp.supabase.co/rest/v1"
    private val supabaseApiKey = "sb_publishable_w4oHKA-8X2c8Waj2GkPRcA_Aqd68Ttj"
    private val client = OkHttpClient()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_checkout)

        val session = SessionManager(this)
        val isMember = session.ambilRole() == "MEMBER"
        val tipePembeli = if (isMember) "MEMBER" else "UMUM"

        val tvTotalDiterima = findViewById<TextView>(R.id.tvTotalDiterima)
        val etNamaPembeli = findViewById<EditText>(R.id.etNamaPembeli)
        val etAlamat = findViewById<EditText>(R.id.etAlamat)
        val btnKonfirmasiBayar = findViewById<Button>(R.id.btnKonfirmasiBayar)

        // Jika Member login, otomatis isi nama pembelinya
        if (isMember) {
            etNamaPembeli.setText(session.ambilNama())
        }

        val totalBayar = intent.getIntExtra("EXTRA_TOTAL_BAYAR", 0)
        tvTotalDiterima.text = "Total Pembayaran ($tipePembeli): Rp $totalBayar"

        btnKonfirmasiBayar.setOnClickListener {
            val nama = etNamaPembeli.text.toString().trim()
            val alamat = etAlamat.text.toString().trim()

            if (nama.isEmpty() || alamat.isEmpty()) {
                Toast.makeText(this, "Lengkapi nama dan alamat!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnKonfirmasiBayar.isEnabled = false
            val detailPesanan = CartData.listCartItem.joinToString("\n") {
                "- ${it.namaProduk} (${it.jumlah}x) = Rp ${it.harga * it.jumlah}"
            }

            val jsonPayload = """
                {
                    "nama_pembeli": "$nama",
                    "alamat": "$alamat",
                    "total_bayar": $totalBayar,
                    "detail_pesanan": "${detailPesanan.replace("\n", "\\n")}",
                    "status_pembayaran": "PENDING",
                    "tipe_pembeli": "$tipePembeli",
                    "status_order": "DIPROSES"
                }
            """.trimIndent()

            val request = Request.Builder()
                .url("$supabaseBaseUrl/orders")
                .addHeader("apikey", supabaseApiKey)
                .addHeader("Authorization", "Bearer $supabaseApiKey")
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "return=representation")
                .post(jsonPayload.toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()

            client.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    runOnUiThread { btnKonfirmasiBayar.isEnabled = true }
                }

                override fun onResponse(call: Call, response: Response) {
                    val resBody = response.body?.string() ?: ""
                    if (response.isSuccessful) {
                        potongStokDiSupabase()
                        val createdId = """"id":\s*(\d+)""".toRegex().find(resBody)?.groupValues?.get(1)?.toLongOrNull() ?: 0L

                        runOnUiThread {
                            CartData.listCartItem.clear()
                            val intentPay = Intent(this@CheckoutActivity, PaymentActivity::class.java).apply {
                                putExtra("EXTRA_ORDER_ID", createdId)
                                putExtra("EXTRA_NAMA_PEMBELI", "$nama ($tipePembeli)")
                                putExtra("EXTRA_TOTAL_BAYAR", totalBayar)
                                putExtra("EXTRA_DETAIL_PESANAN", detailPesanan)
                            }
                            startActivity(intentPay)
                            finish()
                        }
                    }
                }
            })
        }
    }

    private fun potongStokDiSupabase() {
        for (item in CartData.listCartItem) {
            val getReq = Request.Builder()
                .url("$supabaseBaseUrl/produk?id=eq.${item.id}&select=stok,total_keluar")
                .addHeader("apikey", supabaseApiKey)
                .addHeader("Authorization", "Bearer $supabaseApiKey")
                .get()
                .build()

            client.newCall(getReq).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {}
                override fun onResponse(call: Call, res: Response) {
                    val resStr = res.body?.string() ?: ""
                    val stokSekarang =
                        """"stok":\s*(\d+)""".toRegex().find(resStr)?.groupValues?.get(1)
                            ?.toIntOrNull() ?: 0
                    val keluarSekarang =
                        """"total_keluar":\s*(\d+)""".toRegex().find(resStr)?.groupValues?.get(1)
                            ?.toIntOrNull() ?: 0

                    val sisaStok = (stokSekarang - item.jumlah).coerceAtLeast(0)
                    val totalKeluarBaru = keluarSekarang + item.jumlah

                    val patchJson = """{"stok": $sisaStok, "total_keluar": $totalKeluarBaru}"""
                    val patchReq = Request.Builder()
                        .url("$supabaseBaseUrl/produk?id=eq.${item.id}")
                        .addHeader("apikey", supabaseApiKey)
                        .addHeader("Authorization", "Bearer $supabaseApiKey")
                        .addHeader("Content-Type", "application/json")
                        .patch(patchJson.toRequestBody("application/json; charset=utf-8".toMediaType()))
                        .build()

                    client.newCall(patchReq).enqueue(object : Callback {
                        override fun onFailure(call: Call, e: IOException) {}
                        override fun onResponse(call: Call, r: Response) {}
                    })
                }
            })
        }
    }
}