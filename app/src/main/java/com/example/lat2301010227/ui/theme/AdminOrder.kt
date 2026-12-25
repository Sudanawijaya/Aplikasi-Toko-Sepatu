package com.example.lat2301010227.ui.theme

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

// Kelas untuk setiap item dalam sebuah pesanan
@Parcelize
data class AdminOrderItem(
    @SerializedName("id_order_item") val idOrderItem: Int,
    @SerializedName("id_produk") val idProduk: String,
    @SerializedName("nama_produk") val namaProduk: String,
    @SerializedName("harga_saat_pesan") val hargaSaatPesan: Double,
    @SerializedName("quantity") val quantity: Int
) : Parcelable

// Kelas untuk sebuah pesanan utama (Order)
@Parcelize
data class AdminOrder(
    @SerializedName("id_order") val idOrder: Int,
    @SerializedName("id") val idUser: Int, // id user dari tabel users (kolom 'id')
    @SerializedName("username") val username: String, // username dari tabel users
    @SerializedName("total_harga") val totalHarga: Double,
    @SerializedName("status_pembayaran") val statusPembayaran: String,
    @SerializedName("status_pesanan") val statusPesanan: String,
    @SerializedName("tanggal_pesan") val tanggalPesan: String,
    @SerializedName("items") val items: List<AdminOrderItem> // Daftar item dalam pesanan ini
) : Parcelable

// Kelas untuk respons keseluruhan dari get_all_orders.php
data class AdminOrdersResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("orders") val orders: List<AdminOrder>
)