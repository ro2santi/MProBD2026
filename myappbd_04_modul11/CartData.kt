package com.gawangtanubi.myappbd_04

object CartData {
    // List global untuk menampung item keranjang
    val listCartItem = mutableListOf<CartItem>()

    fun tambahKeKeranjang(produk: Produk) {
        // Cek apakah produk sudah ada di keranjang
        val itemAda = listCartItem.find { it.id == produk.id }
        if (itemAda != null) {
            itemAda.jumlah += 1 // Jika sudah ada, tambahkan jumlahnya
        } else {
            // Jika belum ada, masukkan sebagai item baru
            listCartItem.add(CartItem(produk.id, produk.nama, produk.harga, 1))
        }
    }
}