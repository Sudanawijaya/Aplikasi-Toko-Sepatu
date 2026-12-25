package com.example.lat2301010227.ui.theme

import com.google.gson.annotations.SerializedName
import android.os.Parcelable
import kotlinx.parcelize.Parcelize // Tambahkan import ini jika Anda menggunakan @Parcelize

@Parcelize // Tambahkan anotasi ini jika Anda ingin objek ini bisa dilewatkan antar Activity
data class User(
    @SerializedName("id")
    val id: Int,

    @SerializedName("username")
    val username: String,

    @SerializedName("role")
    val role: String,

    // --- BARIS PENTING YANG DITAMBAHKAN ---
    // Properti ini harus ada di JSON respons API login Anda
    // Sesuaikan "auth_token" jika kunci JSON-nya berbeda (misal "token" atau "api_token")
    @SerializedName("auth_token")
    val authToken: String? // Token autentikasi, bisa null jika tidak ada
) : Parcelable // Tambahkan ini jika Anda menggunakan @Parcelize