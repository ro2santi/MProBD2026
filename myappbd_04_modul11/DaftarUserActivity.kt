package com.gawangtanubi.myappbd_04

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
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
import java.net.URLEncoder
import kotlin.math.abs

class DaftarUserActivity : AppCompatActivity() {

    private lateinit var rvUsers: RecyclerView
    private lateinit var tvDaftarPromoRingkas: TextView
    private var targetRole = "MEMBER"
    private val semuaUser = mutableListOf<UserUmkm>()
    private val daftarPromoAktif = mutableListOf<PromoMember>()

    private val supabaseBaseUrl = "https://nmbkjnioekebismrxdyp.supabase.co/rest/v1"
    private val supabaseApiKey = "sb_publishable_w4oHKA-8X2c8Waj2GkPRcA_Aqd68Ttj"
    private val client = OkHttpClient()
    private val gson = Gson()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_daftar_user)

        targetRole = intent.getStringExtra("TARGET_ROLE") ?: "MEMBER"
        val currentRole = SessionManager(this).ambilRole()

        val tvJudul = findViewById<TextView>(R.id.tvJudulDaftarUser)
        val layoutPromoMember = findViewById<LinearLayout>(R.id.layoutPromoMember)
        tvDaftarPromoRingkas = findViewById(R.id.tvDaftarPromoRingkas)
        val btnBukaKelolaPromo = findViewById<Button>(R.id.btnBukaKelolaPromo)

        val etCariUser = findViewById<EditText>(R.id.etCariUser)
        val layoutTambahAdmin = findViewById<LinearLayout>(R.id.layoutTambahAdmin)
        rvUsers = findViewById(R.id.rvUsers)
        rvUsers.layoutManager = LinearLayoutManager(this)

        if (targetRole == "ADMIN") {
            tvJudul.text = "Kelola Daftar Admin"
            layoutPromoMember.visibility = View.GONE
        } else {
            tvJudul.text = "Kelola Member & Promo CRM"
            layoutPromoMember.visibility = View.VISIBLE

            // 2d. Buka halaman kelola tabel promo_member
            btnBukaKelolaPromo.setOnClickListener {
                startActivity(Intent(this, KelolaPromoActivity::class.java))
            }
        }

        etCariUser.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s?.toString()?.trim() ?: ""
                val filtered = semuaUser.filter {
                    it.nama.contains(query, ignoreCase = true) || it.email.contains(query, ignoreCase = true)
                }
                rvUsers.adapter = UserAdapter(filtered)
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        if (currentRole == "OWNER" && targetRole == "ADMIN") {
            layoutTambahAdmin.visibility = View.VISIBLE
            val etNama = findViewById<EditText>(R.id.etAdminNama)
            val etEmail = findViewById<EditText>(R.id.etAdminEmail)
            val etPass = findViewById<EditText>(R.id.etAdminPassword)
            val btnTambah = findViewById<Button>(R.id.btnTambahAdmin)

            btnTambah.setOnClickListener {
                val nama = etNama.text.toString().trim()
                val email = etEmail.text.toString().trim()
                val pass = etPass.text.toString().trim()
                if (nama.isNotEmpty() && email.isNotEmpty() && pass.length >= 6) {
                    tambahAdminBaru(nama, email, pass) {
                        etNama.text.clear()
                        etEmail.text.clear()
                        etPass.text.clear()
                    }
                } else {
                    Toast.makeText(this, "Isi data lengkap (password min 6 karakter)", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        ambilDaftarUser()
        if (targetRole == "MEMBER") {
            ambilPromoAktifDariSupabase()
        }
    }

    private fun ambilPromoAktifDariSupabase() {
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
                    val list: List<PromoMember> = gson.fromJson(json, type)
                    runOnUiThread {
                        daftarPromoAktif.clear()
                        daftarPromoAktif.addAll(list)
                        tvDaftarPromoRingkas.text = if (list.isEmpty()) {
                            "Belum ada promo aktif."
                        } else {
                            list.joinToString(" • ") { "${it.kodePromo} (Rp ${it.potonganRupiah})" }
                        }
                    }
                }
            }
        })
    }

    private fun ambilDaftarUser() {
        val request = Request.Builder()
            .url("$supabaseBaseUrl/users_umkm?role=eq.$targetRole&select=*&order=id.desc")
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
                    runOnUiThread {
                        semuaUser.clear()
                        semuaUser.addAll(users)
                        rvUsers.adapter = UserAdapter(semuaUser)
                    }
                }
            }
        })
    }

    private fun tambahAdminBaru(nama: String, email: String, pass: String, onSuccess: () -> Unit) {
        val json = """{"nama": "$nama", "email": "$email", "password": "$pass", "role": "ADMIN"}"""
        val request = Request.Builder()
            .url("$supabaseBaseUrl/users_umkm")
            .addHeader("apikey", supabaseApiKey)
            .addHeader("Authorization", "Bearer $supabaseApiKey")
            .addHeader("Content-Type", "application/json")
            .post(json.toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {}
            override fun onResponse(call: Call, response: Response) {
                runOnUiThread {
                    if (response.isSuccessful) {
                        Toast.makeText(this@DaftarUserActivity, "Admin berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
                        onSuccess()
                        ambilDaftarUser()
                    } else {
                        Toast.makeText(this@DaftarUserActivity, "Gagal: Email sudah digunakan!", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        })
    }

    // 2c. Dialog Kelola Poin (+5 Poin / -5 Poin / Edit Manual) + Catat ke tabel riwayat_poin
    private fun tampilkanDialogKelolaPoin(member: UserUmkm) {
        val inputPoin = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(member.poinLoyalitas.toString())
        }

        AlertDialog.Builder(this)
            .setTitle("Kelola Poin: ${member.nama}")
            .setMessage("Saldo saat ini: ${member.poinLoyalitas} Poin.\nUbah angka untuk edit manual, atau pilih tombol cepat:")
            .setView(inputPoin)
            .setPositiveButton("Simpan Manual") { _, _ ->
                val poinBaru = inputPoin.text.toString().trim().toIntOrNull()
                if (poinBaru != null && poinBaru >= 0) {
                    updatePoinDanCatatRiwayat(member, poinBaru, "Penyesuaian manual oleh Pengelola")
                }
            }
            .setNeutralButton("+5 Bonus Poin") { _, _ ->
                updatePoinDanCatatRiwayat(member, member.poinLoyalitas + 5, "Bonus poin spesial dari Pengelola")
            }
            .setNegativeButton("-5 Kurangi Poin") { _, _ ->
                val poinBaru = (member.poinLoyalitas - 5).coerceAtLeast(0)
                updatePoinDanCatatRiwayat(member, poinBaru, "Pengurangan poin oleh Pengelola")
            }
            .show()
    }

    private fun updatePoinDanCatatRiwayat(member: UserUmkm, poinBaru: Int, alasan: String) {
        val selisih = poinBaru - member.poinLoyalitas
        val body = """{"poin_loyalitas": $poinBaru}""".toRequestBody("application/json; charset=utf-8".toMediaType())

        val request = Request.Builder()
            .url("$supabaseBaseUrl/users_umkm?id=eq.${member.id}")
            .addHeader("apikey", supabaseApiKey)
            .addHeader("Authorization", "Bearer $supabaseApiKey")
            .addHeader("Content-Type", "application/json")
            .patch(body)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {}
            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful) {
                    // Catat mutasi ke tabel riwayat_poin
                    if (selisih != 0) {
                        val tipeMutasi = if (selisih > 0) "MASUK" else "KELUAR"
                        val jsonLog = """
                            {
                                "email_member": "${member.email}",
                                "tipe": "$tipeMutasi",
                                "jumlah_poin": ${abs(selisih)},
                                "keterangan": "$alasan"
                            }
                        """.trimIndent()

                        val reqLog = Request.Builder()
                            .url("$supabaseBaseUrl/riwayat_poin")
                            .addHeader("apikey", supabaseApiKey)
                            .addHeader("Authorization", "Bearer $supabaseApiKey")
                            .addHeader("Content-Type", "application/json")
                            .post(jsonLog.toRequestBody("application/json; charset=utf-8".toMediaType()))
                            .build()
                        client.newCall(reqLog).enqueue(object : Callback {
                            override fun onFailure(call: Call, e: IOException) {}
                            override fun onResponse(call: Call, r: Response) {}
                        })
                    }

                    runOnUiThread {
                        Toast.makeText(this@DaftarUserActivity, "Poin member diperbarui menjadi $poinBaru!", Toast.LENGTH_SHORT).show()
                        ambilDaftarUser()
                    }
                }
            }
        })
    }

    // 2b. Tombol Kirim WA ke Member (Pilihan Sapaan Poin atau Info Promo dari tabel promo_member)
    private fun kirimWaKeMember(member: UserUmkm) {
        val nomorWa = member.noHp ?: ""
        if (nomorWa.isEmpty()) {
            Toast.makeText(this, "Member belum mengisi nomor WhatsApp!", Toast.LENGTH_SHORT).show()
            return
        }

        val infoPromoTeks = if (daftarPromoAktif.isNotEmpty()) {
            daftarPromoAktif.joinToString("\n") { "- *[${it.kodePromo}]* ${it.judulPromo} (Potongan Rp ${it.potonganRupiah})" }
        } else {
            "- Dapatkan bonus poin di setiap transaksi melalui aplikasi!"
        }

        val pilihanPesan = arrayOf(
            "1. Sapaan & Info Saldo Poin",
            "2. Kirim Info Promo Khusus Member"
        )

        AlertDialog.Builder(this)
            .setTitle("Kirim WhatsApp ke ${member.nama}")
            .setItems(pilihanPesan) { _, which ->
                val teksPesan = if (which == 0) {
                    "Halo Kak ${member.nama}, terima kasih telah menjadi member setia kami! Saat ini Kakak memiliki *${member.poinLoyalitas} Poin Loyalitas* yang bisa ditukar potongan harga di aplikasi."
                } else {
                    "Halo Kak ${member.nama}! Spesial untuk Member kami, nikmati promo aktif berikut:\n\n$infoPromoTeks\n\nYuk belanja sekarang melalui aplikasi!"
                }
                val encoded = URLEncoder.encode(teksPesan, "UTF-8")
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$nomorWa?text=$encoded")))
            }
            .show()
    }

    inner class UserAdapter(private val items: List<UserUmkm>) : RecyclerView.Adapter<UserAdapter.VH>() {
        inner class VH(v: View) : RecyclerView.ViewHolder(v) {
            val tvNama: TextView = v.findViewById(R.id.tvNamaUserCrm)
            val tvInfo: TextView = v.findViewById(R.id.tvInfoUserCrm)
            val tvBadgePoin: TextView = v.findViewById(R.id.tvBadgePoinCrm)
            val layoutAksi: LinearLayout = v.findViewById(R.id.layoutAksiMemberCrm)
            val btnKirimWa: Button = v.findViewById(R.id.btnKirimWaMember)
            val btnKelolaPoin: Button = v.findViewById(R.id.btnKelolaPoinMember)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_user_crm, parent, false)
            return VH(view)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val u = items[position]
            val nomorWa = u.noHp ?: "-"

            holder.tvNama.text = u.nama
            if (u.role == "MEMBER") {
                holder.tvInfo.text = "${u.email}\nWA: $nomorWa"
                holder.tvBadgePoin.text = "${u.poinLoyalitas} Poin"
                holder.layoutAksi.visibility = View.VISIBLE

                holder.btnKirimWa.setOnClickListener { kirimWaKeMember(u) }
                holder.btnKelolaPoin.setOnClickListener { tampilkanDialogKelolaPoin(u) }
            } else {
                holder.tvInfo.text = u.email
                holder.tvBadgePoin.text = u.role
                holder.layoutAksi.visibility = View.GONE
            }
        }

        override fun getItemCount(): Int = items.size
    }
}