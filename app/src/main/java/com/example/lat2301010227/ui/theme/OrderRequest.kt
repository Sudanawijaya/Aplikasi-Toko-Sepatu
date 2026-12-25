package com.example.lat2301010227.ui.theme

import com.google.gson.annotations.SerializedName

data class OrderRequest(
    @SerializedName("id") val id_user: Int, // Kunci di JSON akan menjadi "id", tapi di Kotlin kita bisa sebut id_user
    @SerializedName("total_harga") val totalHarga: Double, // Kunci di JSON "total_harga"
    @SerializedName("cart_items") val cartItems: List<CartItem> // Kunci di JSON "cart_items"
)