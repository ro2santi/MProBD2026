package com.gawangtanubi.myappbd_04

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ProdukAdapter(
    private val listProduk: List<Produk>,
    private val onAddToCartClick: (Produk) -> Unit
) : RecyclerView.Adapter<ProdukAdapter.ProdukViewHolder>() {

    class ProdukViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        val tvNama: TextView =
            itemView.findViewById(R.id.tvNamaProduk)
        val tvHarga: TextView =
            itemView.findViewById(R.id.tvHargaProduk)
        val tvStok: TextView =
            itemView.findViewById(R.id.tvStokProduk)
        val btnTambahKeCart: Button =
            itemView.findViewById(R.id.btnTambahKeCart)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType:
    Int): ProdukViewHolder {
        val view =
            LayoutInflater.from(parent.context).inflate(R.layout.item_produk
                , parent, false)
        return ProdukViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProdukViewHolder,
                                  position: Int) {
        val produk = listProduk[position]

        holder.tvNama.text = produk.nama
        holder.tvHarga.text = "Rp ${produk.harga}"
        holder.tvStok.text = "Stok: ${produk.stok}"

        holder.btnTambahKeCart.setOnClickListener {
            onAddToCartClick(produk)
        }
    }

    override fun getItemCount(): Int = listProduk.size
}