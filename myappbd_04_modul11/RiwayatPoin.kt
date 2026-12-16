package com.gawangtanubi.myappbd_04

import com.google.gson.annotations.SerializedName

data class RiwayatPoin(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("email_member") val emailMember: String,
    @SerializedName("tipe") val tipe: String, // "MASUK" atau "KELUAR"
    @SerializedName("jumlah_poin") val jumlahPoin: Int,
    @SerializedName("keterangan") val keterangan: String
)