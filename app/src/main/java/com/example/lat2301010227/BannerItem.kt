// BannerItem.kt
package com.example.lat2301010227.data // Sesuaikan dengan package Anda

data class BannerItem(
    val imageResId: Int, // Resource ID dari gambar banner (e.g., R.drawable.gambar_promo)
    val title: String,
    val description: String,
    val targetUrl: String? = null // URL opsional jika banner bisa diklik ke suatu link
)