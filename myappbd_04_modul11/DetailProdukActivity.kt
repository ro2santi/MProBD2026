package com.gawangtanubi.myappbd_04

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide

class DetailProdukActivity : AppCompatActivity() {

    private var jumlahBeli = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_produk)

        val ivGambar = findViewById<ImageView>(R.id.ivDetailGambar)
        val tvKategori = findViewById<TextView>(R.id.tvDetailKategori)
        val tvNama = findViewById<TextView>(R.id.tvDetailNama)
        val tvHarga = findViewById<TextView>(R.id.tvDetailHarga)
        val tvStok = findViewById<TextView>(R.id.tvDetailStok)
        val tvDeskripsi = findViewById<TextView>(R.id.tvDetailDeskripsi)

        val btnKurang = findViewById<Button>(R.id.btnDetailKurang)
        val tvJumlah = findViewById<TextView>(R.id.tvDetailJumlah)
        val btnTambah = findViewById<Button>(R.id.btnDetailTambah)
        val btnMasukKeranjang = findViewById<Button>(R.id.btnDetailMasukKeranjang)

        val id = intent.getIntExtra("EXTRA_ID", 0)
        val nama = intent.getStringExtra("EXTRA_NAMA") ?: ""
        val harga = intent.getIntExtra("EXTRA_HARGA", 0)
        val stok = intent.getIntExtra("EXTRA_STOK", 0)
        val kategori = intent.getStringExtra("EXTRA_KATEGORI") ?: "Umum"
        val gambarUrl = intent.getStringExtra("EXTRA_GAMBAR") ?: ""
        val deskripsi = intent.getStringExtra("EXTRA_DESKRIPSI") ?: ""

        tvKategori.text = kategori
        tvNama.text = nama
        tvHarga.text = "Rp $harga"
        tvStok.text = if (stok > 0) "Sisa Stok: $stok" else "Stok Habis"
        tvDeskripsi.text = deskripsi

        if (gambarUrl.isNotEmpty()) {
            Glide.with(this)
                .load(gambarUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .centerCrop()
                .into(ivGambar)
        }

        if (stok <= 0) {
            btnMasukKeranjang.isEnabled = false
            btnMasukKeranjang.text = "Stok Habis"
        }

        btnKurang.setOnClickListener {
            if (jumlahBeli > 1) {
                jumlahBeli--
                tvJumlah.text = jumlahBeli.toString()
            }
        }

        btnTambah.setOnClickListener {
            if (jumlahBeli < stok) {
                jumlahBeli++
                tvJumlah.text = jumlahBeli.toString()
            } else {
                Toast.makeText(this, "Maksimal sesuai stok tersedia ($stok)", Toast.LENGTH_SHORT).show()
            }
        }

        btnMasukKeranjang.setOnClickListener {
            val produkObj = Produk(
                id = id,
                nama = nama,
                harga = harga,
                stok = stok,
                kategori = kategori,
                gambarUrl = gambarUrl,
                deskripsi = deskripsi
            )
            repeat(jumlahBeli) {
                CartData.tambahKeKeranjang(produkObj)
            }
            Toast.makeText(this, "$jumlahBeli x $nama ditambahkan ke keranjang!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}