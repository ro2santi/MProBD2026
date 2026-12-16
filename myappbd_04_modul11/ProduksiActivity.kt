package com.gawangtanubi.myappbd_04

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException

class ProduksiActivity : AppCompatActivity() {

    private lateinit var spinnerProdukJadi: Spinner
    private lateinit var spinnerBahanDipakai: Spinner
    private lateinit var etJumlahBahanPakai: EditText
    private lateinit var etJumlahProdukHasil: EditText
    private lateinit var btnProsesProduksi: Button

    private lateinit var etNamaBahan: EditText
    private lateinit var etStokBahan: EditText
    private lateinit var etSatuanBahan: EditText
    private lateinit var btnSimpanBahan: Button
    private lateinit var rvBahanBaku: RecyclerView
    private lateinit var tvRiwayatProduksi: TextView

    private lateinit var dbHelper: DatabaseHelper
    private val listBahan = mutableListOf<BahanBaku>()
    private val listProdukCloud = mutableListOf<Produk>()
    private lateinit var bahanAdapter: BahanAdapter

    private val supabaseProdukUrl = "https://nmbkjnioekebismrxdyp.supabase.co/rest/v1/produk"
    private val supabaseApiKey = "sb_publishable_w4oHKA-8X2c8Waj2GkPRcA_Aqd68Ttj"
    private val client = OkHttpClient()
    private val gson = Gson()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_produksi)

        val isOwner = SessionManager(this).ambilRole() == "OWNER"

        val cardProsesProduksi = findViewById<CardView>(R.id.cardProsesProduksi)
        val cardTambahBahan = findViewById<CardView>(R.id.cardTambahBahan)

        // Owner hanya memantau stok bahan & riwayat produksi; Admin yang mengeksekusi
        if (isOwner) {
            cardProsesProduksi.visibility = View.GONE
            cardTambahBahan.visibility = View.GONE
        }

        spinnerProdukJadi = findViewById(R.id.spinnerProdukJadi)
        spinnerBahanDipakai = findViewById(R.id.spinnerBahanDipakai)
        etJumlahBahanPakai = findViewById(R.id.etJumlahBahanPakai)
        etJumlahProdukHasil = findViewById(R.id.etJumlahProdukHasil)
        btnProsesProduksi = findViewById(R.id.btnProsesProduksi)

        etNamaBahan = findViewById(R.id.etNamaBahan)
        etStokBahan = findViewById(R.id.etStokBahan)
        etSatuanBahan = findViewById(R.id.etSatuanBahan)
        btnSimpanBahan = findViewById(R.id.btnSimpanBahan)
        rvBahanBaku = findViewById(R.id.rvBahanBaku)
        tvRiwayatProduksi = findViewById(R.id.tvRiwayatProduksi)

        dbHelper = DatabaseHelper(this)

        bahanAdapter = BahanAdapter(listBahan) { bahan ->
            if (!isOwner && bahan.stok > 0) {
                dbHelper.updateStokBahan(bahan.id, bahan.stok - 1)
                muatDataLokal()
                Toast.makeText(this, "Stok ${bahan.namaBahan} berkurang 1", Toast.LENGTH_SHORT).show()
            }
        }
        rvBahanBaku.layoutManager = LinearLayoutManager(this)
        rvBahanBaku.adapter = bahanAdapter

        muatDataLokal()
        ambilProdukDariSupabase()

        btnSimpanBahan.setOnClickListener { simpanBahanBaru() }
        btnProsesProduksi.setOnClickListener { eksekusiProduksiTerintegrasi() }
    }

    private fun muatDataLokal() {
        listBahan.clear()
        listBahan.addAll(dbHelper.ambilSemuaBahan())
        bahanAdapter.notifyDataSetChanged()

        // Isi Spinner Bahan Baku
        val namaBahanList = listBahan.map { "${it.namaBahan} (Sisa: ${it.stok} ${it.satuan})" }
        val adapterSpinnerBahan = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, namaBahanList)
        spinnerBahanDipakai.adapter = adapterSpinnerBahan

        // Muat Log Riwayat Produksi
        val riwayat = dbHelper.ambilRiwayatProduksi()
        tvRiwayatProduksi.text = if (riwayat.isEmpty()) {
            "Belum ada catatan produksi."
        } else {
            riwayat.joinToString("\n")
        }
    }

    private fun ambilProdukDariSupabase() {
        val request = Request.Builder()
            .url("$supabaseProdukUrl?select=*&order=nama.asc")
            .addHeader("apikey", supabaseApiKey)
            .addHeader("Authorization", "Bearer $supabaseApiKey")
            .get()
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {}
            override fun onResponse(call: Call, response: Response) {
                val json = response.body?.string()
                if (response.isSuccessful && !json.isNullOrEmpty()) {
                    val type = object : TypeToken<List<Produk>>() {}.type
                    val data: List<Produk> = gson.fromJson(json, type)
                    runOnUiThread {
                        listProdukCloud.clear()
                        listProdukCloud.addAll(data)
                        val namaProdukList = listProdukCloud.map { "${it.nama} (Stok: ${it.stok})" }
                        spinnerProdukJadi.adapter = ArrayAdapter(
                            this@ProduksiActivity,
                            android.R.layout.simple_spinner_dropdown_item,
                            namaProdukList
                        )
                    }
                }
            }
        })
    }

    private fun simpanBahanBaru() {
        val nama = etNamaBahan.text.toString().trim()
        val stok = etStokBahan.text.toString().trim().toIntOrNull()
        val satuan = etSatuanBahan.text.toString().trim()

        if (nama.isEmpty() || stok == null || satuan.isEmpty()) {
            Toast.makeText(this, "Lengkapi data bahan baku!", Toast.LENGTH_SHORT).show()
            return
        }

        if (dbHelper.tambahBahan(nama, stok, satuan)) {
            Toast.makeText(this, "Bahan baku tersimpan!", Toast.LENGTH_SHORT).show()
            etNamaBahan.text.clear()
            etStokBahan.text.clear()
            etSatuanBahan.text.clear()
            muatDataLokal()
        }
    }

    private fun eksekusiProduksiTerintegrasi() {
        if (listProdukCloud.isEmpty() || listBahan.isEmpty()) {
            Toast.makeText(this, "Pastikan data produk & bahan baku sudah tersedia!", Toast.LENGTH_SHORT).show()
            return
        }

        val produkTerpilih = listProdukCloud[spinnerProdukJadi.selectedItemPosition]
        val bahanTerpilih = listBahan[spinnerBahanDipakai.selectedItemPosition]

        val jmlBahanPakai = etJumlahBahanPakai.text.toString().trim().toIntOrNull()
        val jmlProdukHasil = etJumlahProdukHasil.text.toString().trim().toIntOrNull()

        if (jmlBahanPakai == null || jmlProdukHasil == null || jmlBahanPakai <= 0 || jmlProdukHasil <= 0) {
            Toast.makeText(this, "Masukkan jumlah bahan & hasil produksi yang valid!", Toast.LENGTH_SHORT).show()
            return
        }

        if (bahanTerpilih.stok < jmlBahanPakai) {
            Toast.makeText(this, "Stok ${bahanTerpilih.namaBahan} tidak mencukupi!", Toast.LENGTH_SHORT).show()
            return
        }

        btnProsesProduksi.isEnabled = false
        btnProsesProduksi.text = "Menyinkronkan Stok..."

        // 1. Tambah Stok Produk Jadi ke Supabase Cloud (PATCH)
        val stokProdukBaru = produkTerpilih.stok + jmlProdukHasil
        val body = """{"stok": $stokProdukBaru}""".toRequestBody("application/json; charset=utf-8".toMediaType())

        val request = Request.Builder()
            .url("$supabaseProdukUrl?id=eq.${produkTerpilih.id}")
            .addHeader("apikey", supabaseApiKey)
            .addHeader("Authorization", "Bearer $supabaseApiKey")
            .addHeader("Content-Type", "application/json")
            .patch(body)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    btnProsesProduksi.isEnabled = true
                    btnProsesProduksi.text = "Proses Produksi & Update Stok"
                    Toast.makeText(this@ProduksiActivity, "Gagal update stok ke Cloud!", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                runOnUiThread {
                    btnProsesProduksi.isEnabled = true
                    btnProsesProduksi.text = "Proses Produksi & Update Stok"

                    if (response.isSuccessful) {
                        // 2. Kurangi Stok Bahan Baku di SQLite Lokal
                        dbHelper.updateStokBahan(bahanTerpilih.id, bahanTerpilih.stok - jmlBahanPakai)

                        // 3. Catat ke Riwayat Produksi
                        dbHelper.catatLogProduksi(
                            namaProduk = produkTerpilih.nama,
                            jumlahHasil = jmlProdukHasil,
                            bahanTerpakai = "$jmlBahanPakai ${bahanTerpilih.satuan} ${bahanTerpilih.namaBahan}"
                        )

                        etJumlahBahanPakai.text.clear()
                        etJumlahProdukHasil.text.clear()

                        muatDataLokal()
                        ambilProdukDariSupabase()

                        Toast.makeText(
                            this@ProduksiActivity,
                            "Produksi Sukses! Stok ${produkTerpilih.nama} menjadi $stokProdukBaru",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        })
    }
}