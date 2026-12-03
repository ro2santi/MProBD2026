package com.gawangtanubi.myappbd_04

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class BahanAdapter(
    private val listBahan: MutableList<BahanBaku>,
    private val onGunakanClick: (BahanBaku) -> Unit
) : RecyclerView.Adapter<BahanAdapter.BahanViewHolder>() {

    class BahanViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNamaBahan: TextView = itemView.findViewById(R.id.tvNamaBahan)
        val tvSisaStok: TextView = itemView.findViewById(R.id.tvSisaStok)
        val btnGunakan: Button = itemView.findViewById(R.id.btnGunakan)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BahanViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_bahan, parent, false)
        return BahanViewHolder(view)
    }

    override fun onBindViewHolder(holder: BahanViewHolder, position: Int) {
        val bahan = listBahan[position]
        holder.tvNamaBahan.text = bahan.namaBahan
        holder.tvSisaStok.text = "Sisa: ${bahan.stok} ${bahan.satuan}"

        // Indikator peringatan bahan baku mau habis
        if (bahan.stok <= 5) {
            holder.tvSisaStok.setTextColor(Color.RED)
            holder.tvSisaStok.text = "KRITIS! Sisa: ${bahan.stok} ${bahan.satuan}"
        } else {
            holder.tvSisaStok.setTextColor(Color.DKGRAY)
        }

        holder.btnGunakan.setOnClickListener {
            onGunakanClick(bahan)
        }
    }

    override fun getItemCount(): Int = listBahan.size
}