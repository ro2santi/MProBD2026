package com.gawangtanubi.myappbd_04

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException

class KelolaPromoActivity : AppCompatActivity() {

    private lateinit var rvPromo: RecyclerView
    private val listPromo = mutableListOf<PromoMember>()

    private val supabaseUrl = "https://nmbkjnioekebismrxdyp.supabase.co/rest/v1/promo_member"
    private val supabaseApiKey = "sb_publishable_w4oHKA-8X2c8Waj2GkPRcA_Aqd68Ttj"
    private val client = OkHttpClient()
    private val gson = Gson()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_kelola_promo)

        val etKode = findViewById<EditText>(R.id.etKodePromo)
        val etPotongan = findViewById<EditText>(R.id.etPotonganPromo)
        val etJudul = findViewById<EditText>(R.id.etJudulPromo)
        val etMinBelanja = findViewById<EditText>(R.id.etMinBelanjaPromo)
        val btnSimpan = findViewById<Button>(R.id.btnSimpanPromo)

        rvPromo = findViewById(R.id.rvPromoMember)
        rvPromo.layoutManager = LinearLayoutManager(this)

        ambilSemuaPromo()

        btnSimpan.setOnClickListener {
            val kode = etKode.text.toString().trim().uppercase()
            val judul = etJudul.text.toString().trim()
            val potongan = etPotongan.text.toString().trim().toIntOrNull() ?: 0
            val minBelanja = etMinBelanja.text.toString().trim().toIntOrNull() ?: 0

            if (kode.isEmpty() || judul.isEmpty() || potongan <= 0) {
                Toast.makeText(this, "Lengkapi kode, judul, dan nominal diskon!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val json = """
                {
                    "kode_promo": "$kode",
                    "judul_promo": "$judul",
                    "deskripsi": "Min. belanja Rp $minBelanja",
                    "potongan_rupiah": $potongan,
                    "min_belanja": $minBelanja,
                    "is_aktif": true
                }
            """.trimIndent()

            val req = Request.Builder()
                .url(supabaseUrl)
                .addHeader("apikey", supabaseApiKey)
                .addHeader("Authorization", "Bearer $supabaseApiKey")
                .addHeader("Content-Type", "application/json")
                .post(json.toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()

            client.newCall(req).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    runOnUiThread {
                        Toast.makeText(this@KelolaPromoActivity, "Gagal terhubung ke server!", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onResponse(call: Call, response: Response) {
                    runOnUiThread {
                        if (response.isSuccessful) {
                            Toast.makeText(this@KelolaPromoActivity, "Promo berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
                            etKode.text.clear()
                            etJudul.text.clear()
                            etPotongan.text.clear()
                            etMinBelanja.text.clear()
                            ambilSemuaPromo()
                        } else {
                            Toast.makeText(this@KelolaPromoActivity, "Gagal: Kode promo sudah digunakan!", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            })
        }
    }

    private fun ambilSemuaPromo() {
        val req = Request.Builder()
            .url("$supabaseUrl?select=*&order=id.desc")
            .addHeader("apikey", supabaseApiKey)
            .addHeader("Authorization", "Bearer $supabaseApiKey")
            .get()
            .build()

        client.newCall(req).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {}
            override fun onResponse(call: Call, response: Response) {
                val json = response.body?.string()
                if (response.isSuccessful && !json.isNullOrEmpty()) {
                    val type = object : TypeToken<List<PromoMember>>() {}.type
                    val data: List<PromoMember> = gson.fromJson(json, type)
                    runOnUiThread {
                        listPromo.clear()
                        listPromo.addAll(data)
                        rvPromo.adapter = PromoAdapter(listPromo)
                    }
                }
            }
        })
    }

    private fun toggleStatusPromo(promo: PromoMember) {
        val statusBaru = !promo.isAktif
        val body = """{"is_aktif": $statusBaru}""".toRequestBody("application/json; charset=utf-8".toMediaType())

        val req = Request.Builder()
            .url("$supabaseUrl?id=eq.${promo.id}")
            .addHeader("apikey", supabaseApiKey)
            .addHeader("Authorization", "Bearer $supabaseApiKey")
            .addHeader("Content-Type", "application/json")
            .patch(body)
            .build()

        client.newCall(req).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {}
            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful) {
                    runOnUiThread {
                        val statusTeks = if (statusBaru) "diaktifkan" else "dinonaktifkan"
                        Toast.makeText(this@KelolaPromoActivity, "Promo ${promo.kodePromo} $statusTeks!", Toast.LENGTH_SHORT).show()
                        ambilSemuaPromo()
                    }
                }
            }
        })
    }

    private fun hapusPromo(promo: PromoMember) {
        val req = Request.Builder()
            .url("$supabaseUrl?id=eq.${promo.id}")
            .addHeader("apikey", supabaseApiKey)
            .addHeader("Authorization", "Bearer $supabaseApiKey")
            .delete()
            .build()

        client.newCall(req).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {}
            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful) {
                    runOnUiThread {
                        Toast.makeText(this@KelolaPromoActivity, "Promo ${promo.kodePromo} dihapus!", Toast.LENGTH_SHORT).show()
                        ambilSemuaPromo()
                    }
                }
            }
        })
    }

    inner class PromoAdapter(private val items: List<PromoMember>) : RecyclerView.Adapter<PromoAdapter.VH>() {
        inner class VH(v: View) : RecyclerView.ViewHolder(v) {
            val tv1: TextView = v.findViewById(android.R.id.text1)
            val tv2: TextView = v.findViewById(android.R.id.text2)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val view = LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_2, parent, false)
            return VH(view)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val p = items[position]
            val status = if (p.isAktif) "AKTIF" else "NONAKTIF"
            holder.tv1.text = "[${p.kodePromo}] ${p.judulPromo} ($status)"
            holder.tv2.text = "Diskon: Rp ${p.potonganRupiah} | Min. Belanja: Rp ${p.minBelanja} (Klik untuk opsi)"

            holder.itemView.setOnClickListener {
                val opsi = arrayOf(
                    if (p.isAktif) "Nonaktifkan Promo" else "Aktifkan Promo",
                    "Hapus Promo"
                )
                AlertDialog.Builder(this@KelolaPromoActivity)
                    .setTitle("Kelola Promo: ${p.kodePromo}")
                    .setItems(opsi) { _, which ->
                        if (which == 0) toggleStatusPromo(p) else hapusPromo(p)
                    }
                    .show()
            }
        }

        override fun getItemCount(): Int = items.size
    }
}