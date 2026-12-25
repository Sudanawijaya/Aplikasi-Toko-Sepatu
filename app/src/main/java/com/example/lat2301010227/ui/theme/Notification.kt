package com.example.lat2301010227.ui.theme

data class Notification(
    val id: String,
    val title: String,
    val message: String,
    val type: String, // Contoh: "order_update", "promotion", "account"
    val timestamp: Long, // Waktu dalam milidetik
    var isRead: Boolean = false, // Status dibaca/belum dibaca
    val relatedId: String? = null // ID terkait (misal: id_order untuk notifikasi order)
)