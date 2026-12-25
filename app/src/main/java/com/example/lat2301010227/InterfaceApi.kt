package com.example.lat2301010227

import retrofit2.Call
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST
import com.example.lat2301010227.ui.theme.LoginResponse // <-- TAMBAHKAN BARIS INI

interface InterfaceApi{
    @FormUrlEncoded
    @POST("login.php")
    fun loginUser(
        @Field("username") username: String,
        @Field("password") password: String
    ): Call<LoginResponse>
}