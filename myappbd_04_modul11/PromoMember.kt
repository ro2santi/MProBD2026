package com.gawangtanubi.myappbd_04

import com.google.gson.annotations.SerializedName

data class PromoMember(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("kode_promo") val kodePromo: String,
    @SerializedName("judul_promo") val judulPromo: String,
    @SerializedName("deskripsi") val deskripsi: String? = "",
    @SerializedName("potongan_rupiah") val potonganRupiah: Int = 0,
    @SerializedName("min_belanja") val minBelanja: Int = 0,
    @SerializedName("is_aktif") val isAktif: Boolean = true
)