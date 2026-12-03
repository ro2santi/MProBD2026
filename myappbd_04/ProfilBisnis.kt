package com.gawangtanubi.myappbd_04

import com.google.gson.annotations.SerializedName

data class ProfilBisnis(
    @SerializedName("id") val id: Int,
    @SerializedName("nama_toko") val namaToko: String,
    @SerializedName("deskripsi") val deskripsi: String,
    @SerializedName("alamat_toko") val alamatToko: String,
    @SerializedName("no_whatsapp") val noWhatsapp: String,
    @SerializedName("jam_operasional") val jamOperasional: String
)