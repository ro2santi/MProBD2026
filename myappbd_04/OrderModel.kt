package com.gawangtanubi.myappbd_04

import com.google.gson.annotations.SerializedName

data class OrderModel(
    @SerializedName("id") val id: Long,
    @SerializedName("nama_pembeli") val namaPembeli: String,
    @SerializedName("alamat") val alamat: String,
    @SerializedName("total_bayar") val totalBayar: Int,
    @SerializedName("detail_pesanan") val detailPesanan: String,
    @SerializedName("status_pembayaran") val statusPembayaran: String = "PENDING",
    @SerializedName("tipe_pembeli") val tipePembeli: String = "UMUM",
    @SerializedName("status_order") val statusOrder: String = "DIPROSES"
)