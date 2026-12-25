package com.example.lat2301010227.ui.theme

import java.io.Serializable

data class Sepatu(
    val id_produk: String,
    val nama_produk: String,
    val kategori: String,
    val harga: Long,
    val gambar: String,
    val deskripsi: String,
    val stok: Int,
    val tanggal_ditambahkan: String,
    val tanggal_stok_diperbarui: String?

) : Serializable
