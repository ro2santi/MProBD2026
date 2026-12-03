package com.gawangtanubi.myappbd_04

data class CartItem(
    val id: Int,
    val namaProduk: String,
    val harga: Int,
    var jumlah: Int
)