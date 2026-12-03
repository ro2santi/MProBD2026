package com.gawangtanubi.myappbd_04

import com.google.gson.annotations.SerializedName

data class Produk(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("nama") val nama: String,
    @SerializedName("harga") val harga: Int,
    @SerializedName("stok") val stok: Int = 0,
    @SerializedName("kategori") val kategori: String = "Umum",
    @SerializedName("is_aktif") val isAktif: Boolean = true
)