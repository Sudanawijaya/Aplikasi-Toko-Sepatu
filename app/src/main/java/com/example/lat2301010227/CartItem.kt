package com.example.lat2301010227.ui.theme // Atau di folder model jika Anda membuatnya

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import com.google.gson.Gson

@Parcelize
data class CartItem(
    val id_produk: String,
    val nama_produk: String,
    val harga: Int,
    val gambar: String,
    var quantity: Int // Ini adalah jumlah item yang dipilih di keranjang
) : Parcelable {
    // Fungsi helper untuk mengonversi CartItem ke JSON string
    fun toJson(): String {
        return Gson().toJson(this)
    }

    companion object {
        // Fungsi helper untuk mengonversi JSON string kembali ke CartItem
        fun fromJson(jsonString: String): CartItem {
            return Gson().fromJson(jsonString, CartItem::class.java)
        }
    }
}