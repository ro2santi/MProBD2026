package com.gawangtanubi.myappbd_04

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var tvStatusUser: TextView
    private lateinit var btnAuthAction: Button
    private lateinit var btnBukaProfil: Button
    private lateinit var btnBukaKatalog: Button
    private lateinit var btnPanelPengelola: Button
    private lateinit var rvCart: RecyclerView
    private lateinit var tvTotalHarga: TextView
    private lateinit var btnCheckout: Button

    private lateinit var sessionManager: SessionManager
    private lateinit var cartAdapter: CartAdapter
    private var totalBelanja = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        sessionManager = SessionManager(this)

        tvStatusUser = findViewById(R.id.tvStatusUser)
        btnAuthAction = findViewById(R.id.btnAuthAction)
        btnBukaProfil = findViewById(R.id.btnBukaProfil)
        btnBukaKatalog = findViewById(R.id.btnBukaKatalog)
        btnPanelPengelola = findViewById(R.id.btnPanelPengelola)
        rvCart = findViewById(R.id.rvCart)
        tvTotalHarga = findViewById(R.id.tvTotalHarga)
        btnCheckout = findViewById(R.id.btnCheckout)

        cartAdapter = CartAdapter(CartData.listCartItem) {
            hitungTotalHarga()
        }
        rvCart.layoutManager = LinearLayoutManager(this)
        rvCart.adapter = cartAdapter

        btnBukaKatalog.setOnClickListener {
            startActivity(Intent(this, KatalogActivity::class.java))
        }

        btnBukaProfil.setOnClickListener {
            startActivity(Intent(this, ProfilBisnisActivity::class.java))
        }

        btnCheckout.setOnClickListener {
            if (CartData.listCartItem.isEmpty()) {
                Toast.makeText(this, "Keranjang belanja masih kosong!", Toast.LENGTH_SHORT).show()
            } else {
                val intent = Intent(this, CheckoutActivity::class.java)
                intent.putExtra("EXTRA_TOTAL_BAYAR", totalBelanja)
                startActivity(intent)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        perbaruiTampilanRole()
        cartAdapter.notifyDataSetChanged()
        hitungTotalHarga()
    }

    private fun perbaruiTampilanRole() {
        val role = sessionManager.ambilRole()
        val nama = sessionManager.ambilNama()

        if (!sessionManager.sudahLogin()) {
            // Mode Publik / Umum
            tvStatusUser.text = "Mode: Pembeli Umum (Tanpa Login)"
            btnAuthAction.text = "Login / Daftar"
            btnPanelPengelola.visibility = View.GONE

            btnAuthAction.setOnClickListener {
                startActivity(Intent(this, LoginActivity::class.java))
            }
        } else {
            // Sudah Login (MEMBER, ADMIN, atau OWNER)
            tvStatusUser.text = "Halo, $nama ($role)"
            btnAuthAction.text = "Logout"

            btnAuthAction.setOnClickListener {
                sessionManager.logout()
                CartData.listCartItem.clear()
                Toast.makeText(this, "Berhasil Logout", Toast.LENGTH_SHORT).show()
                perbaruiTampilanRole()
            }

            // Atur tombol kanan sesuai Role yang login
            when (role) {
                "OWNER" -> {
                    btnPanelPengelola.visibility = View.VISIBLE
                    btnPanelPengelola.text = "Dashboard Owner"
                    btnPanelPengelola.setOnClickListener {
                        startActivity(Intent(this, DashboardPengelolaActivity::class.java))
                    }
                }
                "ADMIN" -> {
                    btnPanelPengelola.visibility = View.VISIBLE
                    btnPanelPengelola.text = "Dashboard Admin"
                    btnPanelPengelola.setOnClickListener {
                        startActivity(Intent(this, DashboardPengelolaActivity::class.java))
                    }
                }
                "MEMBER" -> {
                    btnPanelPengelola.visibility = View.VISIBLE
                    btnPanelPengelola.text = "Profil, Poin & Riwayat"
                    btnPanelPengelola.setOnClickListener {
                        startActivity(Intent(this, RiwayatMemberActivity::class.java))
                    }
                }
                else -> {
                    btnPanelPengelola.visibility = View.GONE
                }
            }
        }
    }

    private fun hitungTotalHarga() {
        totalBelanja = 0
        for (item in CartData.listCartItem) {
            totalBelanja += (item.harga * item.jumlah)
        }
        tvTotalHarga.text = "Total: Rp $totalBelanja"
    }
}