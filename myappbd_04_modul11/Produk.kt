package com.gawangtanubi.myappbd_04

import com.google.gson.annotations.SerializedName

data class Produk(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("nama") val nama: String,
    @SerializedName("harga") val harga: Int,
    @SerializedName("stok") val stok: Int = 0,
    @SerializedName("total_keluar") val totalKeluar: Int = 0,
    @SerializedName("kategori") val kategori: String? = "Umum",
    @SerializedName("is_aktif") val isAktif: Boolean? = true,
    @SerializedName("gambar_url") val gambarUrl: String? = "",
    @SerializedName("deskripsi") val deskripsi: String? = "Produk berkualitas buatan UMKM lokal."
)