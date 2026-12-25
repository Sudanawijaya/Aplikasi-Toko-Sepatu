package com.example.lat2301010227

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.example.lat2301010227.ApiInterface

object RetrofitClient {
    private const val BASE_URL = "http://10.0.2.2/api_sepatu/"


    val instance: ApiInterface by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        retrofit.create(ApiInterface ::class.java)
    }
}
