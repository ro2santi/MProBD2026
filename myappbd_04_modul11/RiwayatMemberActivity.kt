package com.gawangtanubi.myappbd_04

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException

class RiwayatMemberActivity : AppCompatActivity() {

    private lateinit var tvNamaMemberHeader: TextView
    private lateinit var tvPoinMember: TextView
    private lateinit var tvPromoKhususMember: TextView

    private lateinit var etEditEmailMember: EditText
    private lateinit var etEditNamaMember: EditText
    private lateinit var etEditNoHpMember: EditText
    private lateinit var etEditPasswordMember: EditText
    private lateinit var btnSimpanProfilMember: Button
    private lateinit var rvRiwayatMember: RecyclerView

    private lateinit var session: SessionManager
    private var emailMember = ""

    private val supabaseBaseUrl = "https://nmbkjnioekebismrxdyp.supabase.co/rest/v1"
    private val supabaseApiKey = "sb_publishable_w4oHKA-8X2c8Waj2GkPRcA_Aqd68Ttj"
    private val client = OkHttpClient()
    private val gson = Gson()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_riwayat_member)

        session = SessionManager(this)
        emailMember = session.ambilEmail()

        tvNamaMemberHeader = findViewById(R.id.tvNamaMemberHeader)
        tvPoinMember = findViewById(R.id.tvPoinMember)
        tvPromoKhususMember = findViewById(R.id.tvPromoKhususMember)

        etEditEmailMember = findViewById(R.id.etEditEmailMember)
        etEditNamaMember = findViewById(R.id.etEditNamaMember)
        etEditNoHpMember = findViewById(R.id.etEditNoHpMember)
        etEditPasswordMember = findViewById(R.id.etEditPasswordMember)
        btnSimpanProfilMember = findViewById(R.id.btnSimpanProfilMember)
        rvRiwayatMember = findViewById(R.id.rvRiwayatMember)

        tvNamaMemberHeader.text = "Member: ${session.ambilNama()}"
        etEditEmailMember.setText(emailMember)
        etEditNamaMember.setText(session.ambilNama())

        rvRiwayatMember.layoutManager = LinearLayoutManager(this)

        ambilDataProfilDanPoinMember()
        ambilDaftarPromoMemberAktif()
        ambilRiwayatOrderMember()

        btnSimpanProfilMember.setOnClickListener {
            simpanPerubahanProfilMember()
        }
    }

    // 1a. Ambil Saldo Poin & Data Profil dari tabel users_umkm
    private fun ambilDataProfilDanPoinMember() {
        val request = Request.Builder()
            .url("$supabaseBaseUrl/users_umkm?email=eq.$emailMember&select=*")
            .addHeader("apikey", supabaseApiKey)
            .addHeader("Authorization", "Bearer $supabaseApiKey")
            .get()
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {}
            override fun onResponse(call: Call, response: Response) {
                val json = response.body?.string()
                if (response.isSuccessful && !json.isNullOrEmpty()) {
                    val type = object : TypeToken<List<UserUmkm>>() {}.type
                    val users: List<UserUmkm> = gson.fromJson(json, type)
                    if (users.isNotEmpty()) {
                        val user = users[0]
                        runOnUiThread {
                            tvNamaMemberHeader.text = "Member: ${user.nama}"
                            tvPoinMember.text = "${user.poinLoyalitas} Poin Loyalitas"
                            etEditNamaMember.setText(user.nama)
                            etEditNoHpMember.setText(user.noHp ?: "")
                        }
                    }
                }
            }
        })
    }

    // 1a. Ambil Daftar Promo Khusus Member yang Aktif dari tabel promo_member
    private fun ambilDaftarPromoMemberAktif() {
        val request = Request.Builder()
            .url("$supabaseBaseUrl/promo_member?is_aktif=eq.true&select=*&order=id.desc")
            .addHeader("apikey", supabaseApiKey)
            .addHeader("Authorization", "Bearer $supabaseApiKey")
            .get()
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {}
            override fun onResponse(call: Call, response: Response) {
                val json = response.body?.string()
                if (response.isSuccessful && !json.isNullOrEmpty()) {
                    val type = object : TypeToken<List<PromoMember>>() {}.type
                    val listPromo: List<PromoMember> = gson.fromJson(json, type)
                    runOnUiThread {
                        if (listPromo.isEmpty()) {
                            tvPromoKhususMember.text = "Belum ada promo aktif saat ini."
                        } else {
                            val teksPromo = listPromo.joinToString("\n\n") { p ->
                                "• [${p.kodePromo}] ${p.judulPromo}\n  Potongan Rp ${p.potonganRupiah} (Min. belanja Rp ${p.minBelanja})"
                            }
                            tvPromoKhususMember.text = teksPromo
                        }
                    }
                }
            }
        })
    }

    // 1b. Update Profil Member (Nama, No. WA, Password) ke Supabase (PATCH)
    private fun simpanPerubahanProfilMember() {
        val namaBaru = etEditNamaMember.text.toString().trim()
        val noHpBaru = etEditNoHpMember.text.toString().trim()
        val passBaru = etEditPasswordMember.text.toString().trim()

        if (namaBaru.isEmpty()) {
            Toast.makeText(this, "Nama tidak boleh kosong!", Toast.LENGTH_SHORT).show()
            return
        }

        if (passBaru.isNotEmpty() && passBaru.length < 6) {
            Toast.makeText(this, "Password baru minimal 6 karakter!", Toast.LENGTH_SHORT).show()
            return
        }

        btnSimpanProfilMember.isEnabled = false
        btnSimpanProfilMember.text = "Menyimpan..."

        val jsonPatch = if (passBaru.isNotEmpty()) {
            """{"nama": "$namaBaru", "no_hp": "$noHpBaru", "password": "$passBaru"}"""
        } else {
            """{"nama": "$namaBaru", "no_hp": "$noHpBaru"}"""
        }

        val request = Request.Builder()
            .url("$supabaseBaseUrl/users_umkm?email=eq.$emailMember")
            .addHeader("apikey", supabaseApiKey)
            .addHeader("Authorization", "Bearer $supabaseApiKey")
            .addHeader("Content-Type", "application/json")
            .patch(jsonPatch.toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    btnSimpanProfilMember.isEnabled = true
                    btnSimpanProfilMember.text = "Simpan Perubahan Profil"
                    Toast.makeText(this@RiwayatMemberActivity, "Gagal koneksi!", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                runOnUiThread {
                    btnSimpanProfilMember.isEnabled = true
                    btnSimpanProfilMember.text = "Simpan Perubahan Profil"

                    if (response.isSuccessful) {
                        session.perbaruiNamaSesi(namaBaru)
                        etEditPasswordMember.text.clear()
                        Toast.makeText(this@RiwayatMemberActivity, "Profil berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                        ambilDataProfilDanPoinMember()
                    } else {
                        Toast.makeText(this@RiwayatMemberActivity, "Gagal memperbarui profil!", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        })
    }

    // 1c. Ambil Daftar Riwayat Pesanan Member
    private fun ambilRiwayatOrderMember() {
        val request = Request.Builder()
            .url("$supabaseBaseUrl/orders?email_pembeli=eq.$emailMember&select=*&order=id.desc")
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
                    runOnUiThread {
                        rvRiwayatMember.adapter = RiwayatAdapter(orders)
                    }
                }
            }
        })
    }

    inner class RiwayatAdapter(private val items: List<OrderModel>) : RecyclerView.Adapter<RiwayatAdapter.VH>() {
        inner class VH(v: View) : RecyclerView.ViewHolder(v) {
            val tvHeader: TextView = v.findViewById(R.id.tvOrderHeader)
            val tvDetail: TextView = v.findViewById(R.id.tvOrderDetail)
            val tvStatus: TextView = v.findViewById(R.id.tvOrderStatus)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_order, parent, false)
            return VH(view)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val o = items[position]
            holder.tvHeader.text = "Transaksi #${o.id}"
            holder.tvDetail.text = o.detailPesanan
            holder.tvStatus.text = "Total: Rp ${o.totalBayar} | Bayar: ${o.statusPembayaran} | Status: ${o.statusOrder}"
        }

        override fun getItemCount(): Int = items.size
    }
}