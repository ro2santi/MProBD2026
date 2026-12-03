package com.gawangtanubi.myappbd_04

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ProduksiActivity : AppCompatActivity() {

    private lateinit var etNamaBahan: EditText
    private lateinit var etStokBahan: EditText
    private lateinit var etSatuanBahan: EditText
    private lateinit var btnSimpanBahan: Button
    private lateinit var rvBahanBaku: RecyclerView

    private lateinit var dbHelper: DatabaseHelper
    private val listBahan = mutableListOf<BahanBaku>()
    private lateinit var bahanAdapter: BahanAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_produksi)

        etNamaBahan = findViewById(R.id.etNamaBahan)
        etStokBahan = findViewById(R.id.etStokBahan)
        etSatuanBahan = findViewById(R.id.etSatuanBahan)
        btnSimpanBahan = findViewById(R.id.btnSimpanBahan)
        rvBahanBaku = findViewById(R.id.rvBahanBaku)

        dbHelper = DatabaseHelper(this)

        // Setup RecyclerView
        bahanAdapter = BahanAdapter(listBahan) { bahanTerpilih ->
            kurangiStokProduksi(bahanTerpilih)
        }
        rvBahanBaku.layoutManager = LinearLayoutManager(this)
        rvBahanBaku.adapter = bahanAdapter

        // Muat data yang sudah tersimpan permanen di SQLite
        muatDataBahan()

        btnSimpanBahan.setOnClickListener {
            simpanBahanBaru()
        }
    }

    private fun muatDataBahan() {
        listBahan.clear()
        listBahan.addAll(dbHelper.ambilSemuaBahan())
        bahanAdapter.notifyDataSetChanged()
    }

    private fun simpanBahanBaru() {
        val nama = etNamaBahan.text.toString().trim()
        val stokStr = etStokBahan.text.toString().trim()
        val satuan = etSatuanBahan.text.toString().trim()

        if (nama.isEmpty() || stokStr.isEmpty() || satuan.isEmpty()) {
            Toast.makeText(this, "Lengkapi semua kolom bahan baku!", Toast.LENGTH_SHORT).show()
            return
        }

        val stok = stokStr.toInt()
        val berhasil = dbHelper.tambahBahan(nama, stok, satuan)

        if (berhasil) {
            Toast.makeText(this, "Bahan baku tersimpan di SQLite!", Toast.LENGTH_SHORT).show()
            etNamaBahan.text.clear()
            etStokBahan.text.clear()
            etSatuanBahan.text.clear()
            muatDataBahan() // Refresh tampilan data lokal
        } else {
            Toast.makeText(this, "Gagal menyimpan bahan!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun kurangiStokProduksi(bahan: BahanBaku) {
        if (bahan.stok > 0) {
            val stokBaru = bahan.stok - 1
            dbHelper.updateStokBahan(bahan.id, stokBaru)
            muatDataBahan()
            Toast.makeText(this, "Stok ${bahan.namaBahan} berkurang 1", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Stok ${bahan.namaBahan} habis! Produksi terhenti.", Toast.LENGTH_SHORT).show()
        }
    }
}