package com.gawangtanubi.myappbd_04

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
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

class DaftarOrderActivity : AppCompatActivity() {

    private lateinit var rvOrders: RecyclerView
    private val listOrders = mutableListOf<OrderModel>()
    private val supabaseUrl = "https://nmbkjnioekebismrxdyp.supabase.co/rest/v1/orders"
    private val supabaseApiKey = "sb_publishable_w4oHKA-8X2c8Waj2GkPRcA_Aqd68Ttj"
    private val client = OkHttpClient()
    private val gson = Gson()
    private var isAdmin = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_daftar_order)

        isAdmin = SessionManager(this).ambilRole() == "ADMIN"
        rvOrders = findViewById(R.id.rvOrders)
        rvOrders.layoutManager = LinearLayoutManager(this)

        ambilOrders()
    }

    private fun ambilOrders() {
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
                    val type = object : TypeToken<List<OrderModel>>() {}.type
                    val data: List<OrderModel> = gson.fromJson(json, type)
                    runOnUiThread {
                        listOrders.clear()
                        listOrders.addAll(data)
                        rvOrders.adapter = OrderAdapter(listOrders)
                    }
                }
            }
        })
    }

    private fun selesaikanOrder(orderId: Long) {
        val body = """{"status_order": "SELESAI"}""".toRequestBody("application/json; charset=utf-8".toMediaType())
        val request = Request.Builder()
            .url("$supabaseUrl?id=eq.$orderId")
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
                        Toast.makeText(this@DaftarOrderActivity, "Order #$orderId selesai!", Toast.LENGTH_SHORT).show()
                        ambilOrders()
                    }
                }
            }
        })
    }

    inner class OrderAdapter(private val items: List<OrderModel>) : RecyclerView.Adapter<OrderAdapter.VH>() {
        inner class VH(v: View) : RecyclerView.ViewHolder(v) {
            val tvHeader: TextView = v.findViewById(R.id.tvOrderHeader)
            val tvDetail: TextView = v.findViewById(R.id.tvOrderDetail)
            val tvStatus: TextView = v.findViewById(R.id.tvOrderStatus)
            val btnSelesai: Button = v.findViewById(R.id.btnSelesaikanOrder)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_order, parent, false)
            return VH(view)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val o = items[position]
            holder.tvHeader.text = "Order #${o.id} - ${o.namaPembeli} [${o.tipePembeli}]"
            holder.tvDetail.text = "Alamat: ${o.alamat}\n${o.detailPesanan}"
            holder.tvStatus.text = "Rp ${o.totalBayar} | Bayar: ${o.statusPembayaran} | Status: ${o.statusOrder}"

            // Admin bisa mengelola status orderan menjadi SELESAI
            if (isAdmin && o.statusOrder != "SELESAI") {
                holder.btnSelesai.visibility = View.VISIBLE
                holder.btnSelesai.setOnClickListener { selesaikanOrder(o.id) }
            } else {
                holder.btnSelesai.visibility = View.GONE
            }
        }

        override fun getItemCount(): Int = items.size
    }
}