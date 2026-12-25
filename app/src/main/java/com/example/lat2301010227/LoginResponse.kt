package com.example.lat2301010227.ui.theme

import com.google.gson.annotations.SerializedName

// Ini adalah model respons JSON keseluruhan dari endpoint login Anda
data class LoginResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    // Objek 'user' yang berisi detail user dan token
    // Pastikan nama JSON-nya "user" jika objek user Anda bersarang di bawah kunci ini
    @SerializedName("user")
    val user: User? // Bisa null jika login gagal atau data user tidak ada
)