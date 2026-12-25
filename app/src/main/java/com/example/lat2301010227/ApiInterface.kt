package com.example.lat2301010227

import com.example.lat2301010227.ui.theme.OrderRequest
import com.example.lat2301010227.ui.theme.OrderResponse
import com.example.lat2301010227.ui.theme.Sepatu
import com.example.lat2301010227.ui.theme.AdminOrdersResponse // Digunakan juga untuk respons pesanan user, asumsi struktur sama
import com.example.lat2301010227.ui.theme.LoginResponse // Import LoginResponse
import com.example.lat2301010227.ui.theme.User // Import User

import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.*


interface ApiInterface {

    @POST("create_order.php")
    fun createOrder(@Body order: OrderRequest): Call<OrderResponse>

    @FormUrlEncoded
    @POST("login.php")
    fun loginUser(
        @Field("username") username: String,
        @Field("password") password: String
    ): Call<LoginResponse> // Mengembalikan LoginResponse

    @GET("get_sepatu.php")
    fun getSepatu(): Call<List<Sepatu>>

    @FormUrlEncoded
    @POST("insert_sepatu.php")
    fun insertSepatu(
        @Field("id_produk") id: String,
        @Field("nama_produk") nama: String,
        @Field("kategori") kategori: String,
        @Field("deskripsi") deskripsi: String,
        @Field("gambar") gambar: String,
        @Field("stok") stok: Int,
        @Field("harga") harga: Long
    ): Call<ResponseBody>

    @FormUrlEncoded
    @POST("update_sepatu.php")
    fun updateSepatu(
        @Field("id_produk") id: String,
        @Field("nama_produk") nama: String,
        @Field("kategori") kategori: String,
        @Field("harga") harga: Long,
        @Field("gambar") gambar: String,
        @Field("deskripsi") deskripsi: String,
        @Field("stok") stok: Int
    ): Call<ResponseBody>

    @FormUrlEncoded
    @POST("delete_sepatu.php")
    fun deleteSepatu(
        @Field("id_produk") id: String
    ): Call<ResponseBody>

    @Multipart
    @POST("upload_image.php")
    fun uploadImage(@Part image: MultipartBody.Part): Call<ResponseBody>

    // Metode untuk mengambil semua order (untuk admin)
    @GET("get_all_orders.php")
    fun getAllOrders(): Call<AdminOrdersResponse>

    // --- METODE UNTUK MENGAMBIL ORDER SPESIFIK UNTUK USER ---
    // Membutuhkan user_id dan token autentikasi di header
    @GET("get_user_orders.php") // <-- PASTIKAN ENDPOINT INI BENAR UNTUK API ANDA
    fun getUserOrders(
        @Query("user_id") userId: String,
        @Header("Authorization") authToken: String // Token autentikasi (misal: "Bearer YOUR_TOKEN")
    ): Call<AdminOrdersResponse> // Asumsi responsnya sama dengan AdminOrdersResponse

    // Metode untuk update profil pengguna
    @FormUrlEncoded
    @POST("update_user_profile.php")
    fun updateUserProfile(
        @Field("user_id") userId: Int,
        @Field("username") username: String
    ): Call<ResponseBody>

    // Metode untuk mengubah password
    @FormUrlEncoded
    @POST("change_password.php")
    fun changePassword(
        @Field("user_id") userId: Int,
        @Field("old_password") oldPassword: String,
        @Field("new_password") newPassword: String
    ): Call<ResponseBody>
}