package com.gawangtanubi.myappbd_04

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class ProdukAdapter(
    private var listProduk: List<Produk>,
    private val onItemClick: (Produk) -> Unit,
    private val onBeliClick: (Produk) -> Unit
) : RecyclerView.Adapter<ProdukAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivGambar: ImageView = itemView.findViewById(R.id.ivGambarProduk)
        val tvKategori: TextView = itemView.findViewById(R.id.tvKategoriItem)
        val tvNama: TextView = itemView.findViewById(R.id.tvNamaProduk)
        val tvHarga: TextView = itemView.findViewById(R.id.tvHargaProduk)
        val tvStok: TextView = itemView.findViewById(R.id.tvStokProduk)
        val btnBeli: Button = itemView.findViewById(R.id.btnTambahKeCart)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_produk, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val produk = listProduk[position]

        holder.tvKategori.text = produk.kategori ?: "Umum"
        holder.tvNama.text = produk.nama
        holder.tvHarga.text = "Rp ${produk.harga}"

        val urlGambar = produk.gambarUrl ?: ""
        if (urlGambar.isNotEmpty()) {
            Glide.with(holder.itemView.context)
                .load(urlGambar)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .centerCrop()
                .into(holder.ivGambar)
        } else {
            holder.ivGambar.setImageResource(android.R.drawable.ic_menu_gallery)
        }

        if (produk.stok > 0) {
            holder.tvStok.text = "Stok: ${produk.stok}"
            holder.tvStok.setTextColor(Color.parseColor("#64748B"))
            holder.btnBeli.isEnabled = true
            holder.btnBeli.text = "+ Beli"
        } else {
            holder.tvStok.text = "Stok Habis"
            holder.tvStok.setTextColor(Color.parseColor("#DC2626"))
            holder.btnBeli.isEnabled = false
            holder.btnBeli.text = "Habis"
        }

        // Klik pada kartu produk -> Buka halaman Detail Produk
        holder.itemView.setOnClickListener { onItemClick(produk) }

        // Klik tombol + Beli -> Langsung masuk ke Keranjang
        holder.btnBeli.setOnClickListener { onBeliClick(produk) }
    }

    override fun getItemCount(): Int = listProduk.size

    fun updateList(newList: List<Produk>) {
        listProduk = newList
        notifyDataSetChanged()
    }
}