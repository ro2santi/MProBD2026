package com.gawangtanubi.myappbd_04

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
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

class KelolaProdukActivity : AppCompatActivity() {

    private lateinit var cardFormProduk: CardView
    private lateinit var etNama: EditText
    private lateinit var etGambar: EditText
    private lateinit var etDeskripsi: EditText
    private lateinit var etHarga: EditText
    private lateinit var etStok: EditText
    private lateinit var etKategori: EditText
    private lateinit var btnSimpan: Button
    private lateinit var btnBatalEdit: Button
    private lateinit var rvProduk: RecyclerView

    private val supabaseUrl = "https://nmbkjnioekebismrxdyp.supabase.co/rest/v1/produk"
    private val supabaseApiKey = "sb_publishable_w4oHKA-8X2c8Waj2GkPRcA_Aqd68Ttj"
    private val client = OkHttpClient()
    private val gson = Gson()

    private val listProduk = mutableListOf<Produk>()
    private lateinit var adapter: KelolaProdukAdapter
    private var idProdukDiedit: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_kelola_produk)

        val isOwner = SessionManager(this).ambilRole() == "OWNER"

        cardFormProduk = findViewById(R.id.cardFormProduk)
        etNama = findViewById(R.id.etInputNamaProduk)
        etHarga = findViewById(R.id.etInputHargaProduk)
        etStok = findViewById(R.id.etInputStokProduk)
        etKategori = findViewById(R.id.etInputKategoriProduk)
        btnSimpan = findViewById(R.id.btnSimpanProduk)
        btnBatalEdit = findViewById(R.id.btnBatalEditProduk)
        rvProduk = findViewById(R.id.rvKelolaProduk)
        etGambar = findViewById(R.id.etInputGambarProduk)
        etDeskripsi = findViewById(R.id.etInputDeskripsiProduk)

        // Sembunyikan form tambah/edit jika yang login adalah OWNER
        if (isOwner) {
            cardFormProduk.visibility = View.GONE
        } else {
            cardFormProduk.visibility = View.VISIBLE
        }

        adapter = KelolaProdukAdapter(
            listProduk = listProduk,
            isOwner = isOwner,
            onToggleAktifClick = { produk -> toggleStatusAktif(produk) },
            onRestockClick = { produk -> tambahStokCepat(produk, 5) },
            onEditClick = { produk -> masukModeEdit(produk) },
            onHapusClick = { produk -> konfirmasiHapusProduk(produk) }
        )

        rvProduk.layoutManager = LinearLayoutManager(this)
        rvProduk.adapter = adapter

        ambilSemuaProduk()

        btnSimpan.setOnClickListener { simpanAtauUpdateProduk() }
        btnBatalEdit.setOnClickListener { resetForm() }
    }

    private fun ambilSemuaProduk() {
        val request = Request.Builder()
            .url("$supabaseUrl?select=*&order=id.desc")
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
                        listProduk.clear()
                        listProduk.addAll(data)
                        adapter.notifyDataSetChanged()
                    }
                }
            }
        })
    }

    private fun toggleStatusAktif(produk: Produk) {
        val aktifSekarang = produk.isAktif ?: true
        val statusBaru = !aktifSekarang
        val body = """{"is_aktif": $statusBaru}""".toRequestBody("application/json; charset=utf-8".toMediaType())

        val request = Request.Builder()
            .url("$supabaseUrl?id=eq.${produk.id}")
            .addHeader("apikey", supabaseApiKey)
            .addHeader("Authorization", "Bearer $supabaseApiKey")
            .addHeader("Content-Type", "application/json")
            .patch(body)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {}
            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful) {
                    runOnUiThread {
                        val info = if (statusBaru) "diaktifkan" else "dinonaktifkan"
                        Toast.makeText(this@KelolaProdukActivity, "Produk $info!", Toast.LENGTH_SHORT).show()
                        ambilSemuaProduk()
                    }
                }
            }
        })
    }

    private fun simpanAtauUpdateProduk() {
        val nama = etNama.text.toString().trim()
        val harga = etHarga.text.toString().trim().toIntOrNull()
        val stok = etStok.text.toString().trim().toIntOrNull()
        val kategori = etKategori.text.toString().trim().ifEmpty { "Umum" }
        val gambarUrl = etGambar.text.toString().trim()
        val deskripsi = etDeskripsi.text.toString().trim().ifEmpty { "Produk berkualitas buatan UMKM lokal." }

        if (nama.isEmpty() || harga == null || stok == null) {
            Toast.makeText(this, "Lengkapi nama, harga, dan stok!", Toast.LENGTH_SHORT).show()
            return
        }

        val jsonPayload = """
            {
                "nama": "$nama",
                "harga": $harga,
                "stok": $stok,
                "kategori": "$kategori",
                "gambar_url": "$gambarUrl",
                "deskripsi": "$deskripsi"
            }
        """.trimIndent()
        val body = jsonPayload.toRequestBody("application/json; charset=utf-8".toMediaType())

        val builder = Request.Builder()
            .addHeader("apikey", supabaseApiKey)
            .addHeader("Authorization", "Bearer $supabaseApiKey")
            .addHeader("Content-Type", "application/json")

        val request = if (idProdukDiedit == null) builder.url(supabaseUrl).post(body).build()
        else builder.url("$supabaseUrl?id=eq.$idProdukDiedit").patch(body).build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {}
            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful) {
                    runOnUiThread {
                        Toast.makeText(this@KelolaProdukActivity, "Berhasil disimpan!", Toast.LENGTH_SHORT).show()
                        resetForm()
                        ambilSemuaProduk()
                    }
                }
            }
        })
    }

    private fun tambahStokCepat(produk: Produk, tambahan: Int) {
        val body = """{"stok": ${produk.stok + tambahan}}""".toRequestBody("application/json; charset=utf-8".toMediaType())
        val request = Request.Builder()
            .url("$supabaseUrl?id=eq.${produk.id}")
            .addHeader("apikey", supabaseApiKey)
            .addHeader("Authorization", "Bearer $supabaseApiKey")
            .addHeader("Content-Type", "application/json")
            .patch(body)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {}
            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful) runOnUiThread { ambilSemuaProduk() }
            }
        })
    }

    private fun konfirmasiHapusProduk(produk: Produk) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Produk")
            .setMessage("Hapus '${produk.nama}'?")
            .setPositiveButton("Hapus") { _, _ ->
                val req = Request.Builder()
                    .url("$supabaseUrl?id=eq.${produk.id}")
                    .addHeader("apikey", supabaseApiKey)
                    .addHeader("Authorization", "Bearer $supabaseApiKey")
                    .delete()
                    .build()
                client.newCall(req).enqueue(object : Callback {
                    override fun onFailure(call: Call, e: IOException) {}
                    override fun onResponse(call: Call, response: Response) {
                        if (response.isSuccessful) runOnUiThread { ambilSemuaProduk() }
                    }
                })
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun masukModeEdit(produk: Produk) {
        idProdukDiedit = produk.id
        etNama.setText(produk.nama)
        etHarga.setText(produk.harga.toString())
        etStok.setText(produk.stok.toString())
        etKategori.setText(produk.kategori ?: "Umum")
        etGambar.setText(produk.gambarUrl ?: "")
        etDeskripsi.setText(produk.deskripsi ?: "")
        btnSimpan.text = "Update Produk"
        btnBatalEdit.visibility = View.VISIBLE
    }

    private fun resetForm() {
        idProdukDiedit = null
        etNama.text.clear()
        etHarga.text.clear()
        etStok.text.clear()
        etKategori.text.clear()
        etGambar.text.clear()
        etDeskripsi.text.clear()
        btnSimpan.text = "Simpan Produk"
        btnBatalEdit.visibility = View.GONE
    }
}