package com.gawangtanubi.myappbd_04

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import okhttp3.*
import java.io.IOException

class KatalogActivity : AppCompatActivity() {

    private lateinit var etCariProduk: EditText
    private lateinit var chipGroupKategori: ChipGroup
    private lateinit var rvKatalog: RecyclerView
    private lateinit var produkAdapter: ProdukAdapter

    private val semuaProdukAktif = mutableListOf<Produk>()
    private var kategoriTerpilih = "Semua"
    private var kataKunciCari = ""

    private val supabaseUrl = "https://nmbkjnioekebismrxdyp.supabase.co/rest/v1/produk"
    private val supabaseApiKey = "sb_publishable_w4oHKA-8X2c8Waj2GkPRcA_Aqd68Ttj"
    private val client = OkHttpClient()
    private val gson = Gson()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_katalog)

        etCariProduk = findViewById(R.id.etCariProduk)
        chipGroupKategori = findViewById(R.id.chipGroupKategori)
        rvKatalog = findViewById(R.id.rvKatalog)

        produkAdapter = ProdukAdapter(
            listProduk = emptyList(),
            onItemClick = { produk ->
                val intent = Intent(this, DetailProdukActivity::class.java).apply {
                    putExtra("EXTRA_ID", produk.id)
                    putExtra("EXTRA_NAMA", produk.nama)
                    putExtra("EXTRA_HARGA", produk.harga)
                    putExtra("EXTRA_STOK", produk.stok)
                    putExtra("EXTRA_KATEGORI", produk.kategori ?: "Umum")
                    putExtra("EXTRA_GAMBAR", produk.gambarUrl ?: "")
                    putExtra("EXTRA_DESKRIPSI", produk.deskripsi ?: "Produk berkualitas UMKM.")
                }
                startActivity(intent)
            },
            onBeliClick = { produk ->
                if (produk.stok > 0) {
                    CartData.tambahKeKeranjang(produk)
                    Toast.makeText(this, "${produk.nama} masuk keranjang!", Toast.LENGTH_SHORT).show()
                }
            }
        )

        rvKatalog.layoutManager = LinearLayoutManager(this)
        rvKatalog.adapter = produkAdapter

        etCariProduk.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                kataKunciCari = s?.toString()?.trim() ?: ""
                terapkanFilterDanPencarian()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        ambilProdukAktifDariSupabase()
    }

    private fun ambilProdukAktifDariSupabase() {
        val request = Request.Builder()
            .url("$supabaseUrl?is_aktif=eq.true&select=*&order=id.desc")
            .addHeader("apikey", supabaseApiKey)
            .addHeader("Authorization", "Bearer $supabaseApiKey")
            .get()
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@KatalogActivity, "Gagal memuat katalog!", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val json = response.body?.string()
                if (response.isSuccessful && !json.isNullOrEmpty()) {
                    val type = object : TypeToken<List<Produk>>() {}.type
                    val data: List<Produk> = gson.fromJson(json, type)
                    runOnUiThread {
                        semuaProdukAktif.clear()
                        semuaProdukAktif.addAll(data)
                        bangunChipKategoriDinamis()
                        terapkanFilterDanPencarian()
                    }
                }
            }
        })
    }

    private fun bangunChipKategoriDinamis() {
        chipGroupKategori.removeAllViews()

        val daftarKategori = mutableListOf("Semua")
        // Aman terhadap nilai null dari database
        val kategoriUnik = semuaProdukAktif
            .map { (it.kategori ?: "Umum").trim() }
            .filter { it.isNotEmpty() }
            .distinct()
        daftarKategori.addAll(kategoriUnik)

        for (kat in daftarKategori) {
            val chip = Chip(this).apply {
                text = kat
                isCheckable = true
                isChecked = (kat == kategoriTerpilih)
                setOnClickListener {
                    kategoriTerpilih = kat
                    terapkanFilterDanPencarian()
                }
            }
            chipGroupKategori.addView(chip)
        }
    }

    private fun terapkanFilterDanPencarian() {
        val hasilFilter = semuaProdukAktif.filter { produk ->
            val kategoriProduk = (produk.kategori ?: "Umum").trim()
            val cocokKategori = (kategoriTerpilih == "Semua") ||
                    kategoriProduk.equals(kategoriTerpilih, ignoreCase = true)
            val cocokNama = kataKunciCari.isEmpty() ||
                    produk.nama.contains(kataKunciCari, ignoreCase = true)
            cocokKategori && cocokNama
        }
        produkAdapter.updateList(hasilFilter)
    }
}