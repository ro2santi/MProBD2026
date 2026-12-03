package com.gawangtanubi.myappbd_04

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CartAdapter(
    private val listCart: MutableList<CartItem>,
    private val onQuantityChanged: () -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    class CartViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNama: TextView = itemView.findViewById(R.id.tvNamaProduk)
        val tvHarga: TextView = itemView.findViewById(R.id.tvHargaProduk)
        val tvJumlah: TextView = itemView.findViewById(R.id.tvJumlah)
        val btnTambah: Button = itemView.findViewById(R.id.btnTambah)
        val btnKurang: Button = itemView.findViewById(R.id.btnKurang)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_cart, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val item = listCart[position]

        holder.tvNama.text = item.namaProduk
        holder.tvHarga.text = "Rp ${item.harga}"
        holder.tvJumlah.text = item.jumlah.toString()

        holder.btnTambah.setOnClickListener {
            item.jumlah++
            holder.tvJumlah.text = item.jumlah.toString()
            onQuantityChanged()
        }

        holder.btnKurang.setOnClickListener {
            if (item.jumlah > 1) {
                item.jumlah--
                holder.tvJumlah.text = item.jumlah.toString()
            } else {
                listCart.removeAt(position)
                notifyItemRemoved(position)
                notifyItemRangeChanged(position, listCart.size)
            }
            onQuantityChanged()
        }
    }

    override fun getItemCount(): Int = listCart.size
}