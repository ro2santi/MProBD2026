package com.gawangtanubi.myappbd_04

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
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

class ProfilBisnisActivity : AppCompatActivity() {

    private lateinit var tvPreviewNamaToko: TextView
    private lateinit var tvPreviewDeskripsi: TextView
    private lateinit var tvPreviewInfoKontak: TextView
    private lateinit var btnHubungiWaToko: Button
    private lateinit var layoutFormEditProfil: LinearLayout

    private lateinit var etNamaToko: EditText
    private lateinit var etDeskripsiToko: EditText
    private lateinit var etAlamatToko: EditText
    private lateinit var etNoWhatsapp: EditText
    private lateinit var etJamOperasional: EditText
    private lateinit var btnSimpanProfil: Button

    private val supabaseUrl = "https://nmbkjnioekebismrxdyp.supabase.co/rest/v1/profil_bisnis"
    private val supabaseApiKey = "sb_publishable_w4oHKA-8X2c8Waj2GkPRcA_Aqd68Ttj"
    private val client = OkHttpClient()
    private val gson = Gson()

    private var nomorWaTersimpan = ""
    private var namaTokoTersimpan = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profil_bisnis)

        val role = SessionManager(this).ambilRole()

        tvPreviewNamaToko = findViewById(R.id.tvPreviewNamaToko)
        tvPreviewDeskripsi = findViewById(R.id.tvPreviewDeskripsi)
        tvPreviewInfoKontak = findViewById(R.id.tvPreviewInfoKontak)
        btnHubungiWaToko = findViewById(R.id.btnHubungiWaToko)
        layoutFormEditProfil = findViewById(R.id.layoutFormEditProfil)

        etNamaToko = findViewById(R.id.etNamaToko)
        etDeskripsiToko = findViewById(R.id.etDeskripsiToko)
        etAlamatToko = findViewById(R.id.etAlamatToko)
        etNoWhatsapp = findViewById(R.id.etNoWhatsapp)
        etJamOperasional = findViewById(R.id.etJamOperasional)
        btnSimpanProfil = findViewById(R.id.btnSimpanProfil)

        // Atur visibilitas berdasarkan Role
        if (role == "OWNER") {
            layoutFormEditProfil.visibility = View.VISIBLE
            btnHubungiWaToko.visibility = View.GONE // Hilangkan tombol uji coba WA di Owner
        } else {
            layoutFormEditProfil.visibility = View.GONE
            btnHubungiWaToko.visibility = View.VISIBLE
        }

        ambilProfilDariSupabase()

        btnSimpanProfil.setOnClickListener { simpanPerubahanProfil() }

        btnHubungiWaToko.setOnClickListener {
            if (nomorWaTersimpan.isNotEmpty()) {
                val pesan = URLEncoder.encode("Halo admin $namaTokoTersimpan, saya ingin bertanya tentang produk.", "UTF-8")
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$nomorWaTersimpan?text=$pesan")))
            } else {
                Toast.makeText(this, "Nomor WhatsApp toko belum tersedia", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun ambilProfilDariSupabase() {
        val request = Request.Builder()
            .url("$supabaseUrl?id=eq.1&select=*")
            .addHeader("apikey", supabaseApiKey)
            .addHeader("Authorization", "Bearer $supabaseApiKey")
            .get()
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {}
            override fun onResponse(call: Call, response: Response) {
                val jsonBody = response.body?.string()
                if (response.isSuccessful && !jsonBody.isNullOrEmpty()) {
                    val type = object : TypeToken<List<ProfilBisnis>>() {}.type
                    val listProfil: List<ProfilBisnis> = gson.fromJson(jsonBody, type)
                    if (listProfil.isNotEmpty()) {
                        val p = listProfil[0]
                        nomorWaTersimpan = p.noWhatsapp
                        namaTokoTersimpan = p.namaToko

                        runOnUiThread {
                            tvPreviewNamaToko.text = p.namaToko
                            tvPreviewDeskripsi.text = p.deskripsi
                            tvPreviewInfoKontak.text = "Alamat: ${p.alamatToko}\nWhatsApp: ${p.noWhatsapp}\nJam Operasional: ${p.jamOperasional}"

                            etNamaToko.setText(p.namaToko)
                            etDeskripsiToko.setText(p.deskripsi)
                            etAlamatToko.setText(p.alamatToko)
                            etNoWhatsapp.setText(p.noWhatsapp)
                            etJamOperasional.setText(p.jamOperasional)
                        }
                    }
                }
            }
        })
    }

    private fun simpanPerubahanProfil() {
        val nama = etNamaToko.text.toString().trim()
        val deskripsi = etDeskripsiToko.text.toString().trim()
        val alamat = etAlamatToko.text.toString().trim()
        val noWa = etNoWhatsapp.text.toString().trim()
        val jam = etJamOperasional.text.toString().trim()

        if (nama.isEmpty() || alamat.isEmpty() || noWa.isEmpty()) {
            Toast.makeText(this, "Nama toko, alamat, dan nomor WA wajib diisi!", Toast.LENGTH_SHORT).show()
            return
        }

        val jsonPatch = """
            {
                "nama_toko": "$nama",
                "deskripsi": "$deskripsi",
                "alamat_toko": "$alamat",
                "no_whatsapp": "$noWa",
                "jam_operasional": "$jam"
            }
        """.trimIndent()

        val request = Request.Builder()
            .url("$supabaseUrl?id=eq.1")
            .addHeader("apikey", supabaseApiKey)
            .addHeader("Authorization", "Bearer $supabaseApiKey")
            .addHeader("Content-Type", "application/json")
            .patch(jsonPatch.toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {}
            override fun onResponse(call: Call, response: Response) {
                runOnUiThread {
                    if (response.isSuccessful) {
                        Toast.makeText(this@ProfilBisnisActivity, "Profil diperbarui!", Toast.LENGTH_SHORT).show()
                        ambilProfilDariSupabase()
                    }
                }
            }
        })
    }
}