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
        val aktif = produk.isAktif ?: true
        val kategoriTeks = produk.kategori ?: "Umum"
        val statusTeks = if (aktif) "AKTIF" else "NONAKTIF"

        holder.tvNama.text = "${produk.nama} [$statusTeks]"
        holder.tvKategori.text = kategoriTeks
        holder.tvHargaStok.text = "Rp ${produk.harga} | Stok: ${produk.stok} | Terjual/Keluar: ${produk.totalKeluar}"
        holder.tvHargaStok.setTextColor(if (aktif) Color.parseColor("#059669") else Color.GRAY)

        if (isOwner) {
            // OWNER: Hanya bisa mengubah status Aktif / Nonaktif
            holder.btnToggleAktif.visibility = View.VISIBLE
            holder.btnToggleAktif.text = if (aktif) "Nonaktifkan Produk" else "Aktifkan Produk"
            holder.btnToggleAktif.setOnClickListener { onToggleAktifClick(produk) }

            holder.btnRestock.visibility = View.GONE
            holder.btnEdit.visibility = View.GONE
            holder.btnHapus.visibility = View.GONE
        } else {
            // ADMIN: Hanya bisa Restock, Edit, dan Hapus
            holder.btnToggleAktif.visibility = View.GONE

            holder.btnRestock.visibility = View.VISIBLE
            holder.btnEdit.visibility = View.VISIBLE
            holder.btnHapus.visibility = View.VISIBLE

            holder.btnRestock.setOnClickListener { onRestockClick(produk) }
            holder.btnEdit.setOnClickListener { onEditClick(produk) }
            holder.btnHapus.setOnClickListener { onHapusClick(produk) }
        }
    }

    override fun getItemCount(): Int = listProduk.size
}