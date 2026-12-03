package com.gawangtanubi.myappbd_04

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class KelolaProdukAdapter(
    private val listProduk: MutableList<Produk>,
    private val isOwner: Boolean,
    private val onToggleAktifClick: (Produk) -> Unit,
    private val onRestockClick: (Produk) -> Unit,
    private val onEditClick: (Produk) -> Unit,
    private val onHapusClick: (Produk) -> Unit
) : RecyclerView.Adapter<KelolaProdukAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNama: TextView = itemView.findViewById(R.id.tvNamaProdukAdmin)
        val tvHargaStok: TextView = itemView.findViewById(R.id.tvHargaStokAdmin)
        val tvKategori: TextView = itemView.findViewById(R.id.tvKategoriAdmin)
        val btnToggleAktif: Button = itemView.findViewById(R.id.btnToggleAktif)
        val btnRestock: Button = itemView.findViewById(R.id.btnRestockProduk)
        val btnEdit: Button = itemView.findViewById(R.id.btnEditProduk)
        val btnHapus: Button = itemView.findViewById(R.id.btnHapusProduk)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_kelola_produk, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val produk = listProduk[position]
        val statusTeks = if (produk.isAktif) "AKTIF" else "NONAKTIF"
        holder.tvNama.text = "${produk.nama} [$statusTeks]"
        holder.tvKategori.text = produk.kategori
        holder.tvHargaStok.text = "Rp ${produk.harga} | Stok: ${produk.stok}"
        holder.tvHargaStok.setTextColor(if (produk.isAktif) Color.parseColor("#059669") else Color.GRAY)

        // Hanya OWNER yang bisa menonaktifkan/mengaktifkan produk
        if (isOwner) {
            holder.btnToggleAktif.visibility = View.VISIBLE
            holder.btnToggleAktif.text = if (produk.isAktif) "Nonaktifkan" else "Aktifkan"
            holder.btnToggleAktif.setOnClickListener { onToggleAktifClick(produk) }
        } else {
            holder.btnToggleAktif.visibility = View.GONE
        }

        holder.btnRestock.setOnClickListener { onRestockClick(produk) }
        holder.btnEdit.setOnClickListener { onEditClick(produk) }
        holder.btnHapus.setOnClickListener { onHapusClick(produk) }
    }

    override fun getItemCount(): Int = listProduk.size
}