package com.example.lat2301010227

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lat2301010227.adapter.UserOrderAdapter // Pastikan Anda menggunakan UserOrderAdapter
import com.example.lat2301010227.databinding.ActivityUserOrdersBinding
import com.example.lat2301010227.ui.theme.AdminOrder // Tetap gunakan AdminOrder jika struktur data sama
import com.example.lat2301010227.ui.theme.AdminOrdersResponse // Tetap gunakan AdminOrdersResponse jika struktur respons sama
import com.example.lat2301010227.RetrofitClient // Pastikan import yang benar untuk RetrofitClient Anda
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class UserOrdersActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUserOrdersBinding
    private lateinit var userOrderAdapter: UserOrderAdapter // Menggunakan UserOrderAdapter
    private var userOrderList: MutableList<AdminOrder> = mutableListOf() // Menggunakan AdminOrder

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserOrdersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inisialisasi adapter dengan daftar kosong
        userOrderAdapter = UserOrderAdapter(mutableListOf()) { order ->
            Toast.makeText(this@UserOrdersActivity, "Pesanan ID ${order.idOrder} diklik!", Toast.LENGTH_SHORT).show()
        }

        // Hubungkan LayoutManager dan Adapter ke RecyclerView
        binding.rvUserOrders.layoutManager = LinearLayoutManager(this)
        binding.rvUserOrders.adapter = userOrderAdapter

        binding.btnBackUserOrders.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        getUserOrders() // Panggil API untuk memuat data pesanan user
    }

    override fun onResume() {
        super.onResume()
        // Panggil kembali getUserOrders untuk refresh data saat kembali ke Activity
        getUserOrders()
    }

    private fun getUserOrders() {
        Log.d("UserOrdersDebug", "Memulai panggilan API getUserOrders...")

        val prefs = getSharedPreferences("myPrefs", Context.MODE_PRIVATE)
        val userId = prefs.getString("user_id", null) // Mengambil user_id
        val userToken = prefs.getString("auth_token", null) // Mengambil auth_token

        // --- Logging untuk debugging SharedPreferences ---
        Log.d("USER_ORDER_GET_DEBUG", "Pengambilan data dari SharedPreferences di UserOrdersActivity:")
        Log.d("USER_ORDER_GET_DEBUG", "Retrieved userId: $userId")
        Log.d("USER_ORDER_GET_DEBUG", "Retrieved userToken: $userToken")


        // --- Periksa apakah ID Pengguna atau Token ditemukan ---
        if (userId == null || userToken == null) {
            Toast.makeText(this, "ID Pengguna atau Token tidak ditemukan. Harap login ulang.", Toast.LENGTH_LONG).show()
            binding.tvNoUserOrders.visibility = View.VISIBLE
            binding.tvNoUserOrders.text = "Gagal memuat pesanan: Sesi tidak valid. Harap login ulang." // Pesan lebih jelas
            binding.rvUserOrders.visibility = View.GONE
            Log.e("UserOrders", "User ID or Token is null, cannot fetch orders.")
            return // Hentikan panggilan API jika data tidak ada
        }

        // --- Panggilan API untuk pesanan user ---
        // Header "Authorization: Bearer [token]" akan ditambahkan oleh Retrofit
        RetrofitClient.instance.getUserOrders(userId, "Bearer $userToken").enqueue(object : Callback<AdminOrdersResponse> {
            override fun onResponse(call: Call<AdminOrdersResponse>, response: Response<AdminOrdersResponse>) {
                Log.d("UserOrdersDebug", "onResponse dipanggil. HTTP Code: ${response.code()}")
                Log.d("UserOrdersDebug", "Raw Response Body: ${response.errorBody()?.string() ?: response.body().toString()}") // Log respons mentah

                if (response.isSuccessful) { // Periksa kode HTTP 2xx
                    val userResponse = response.body()

                    if (userResponse != null && userResponse.success) { // Periksa sukses dari API response body
                        userOrderList.clear()
                        userOrderList.addAll(userResponse.orders)

                        if (userOrderList.isEmpty()) {
                            binding.tvNoUserOrders.visibility = View.VISIBLE
                            binding.tvNoUserOrders.text = "Anda belum memiliki pesanan." // Teks jika tidak ada pesanan
                            binding.rvUserOrders.visibility = View.GONE
                            Log.d("UserOrdersDebug", "userOrderList is empty. Showing tvNoUserOrders.")
                        } else {
                            binding.tvNoUserOrders.visibility = View.GONE
                            binding.rvUserOrders.visibility = View.VISIBLE
                            Log.d("UserOrdersDebug", "Orders found. Updating RecyclerView.")
                        }

                        userOrderAdapter.updateData(userOrderList) // Perbarui data adapter

                    } else {
                        // Respon sukses HTTP (2xx) tapi API mengindikasikan kegagalan (success: false)
                        val errorMessage = userResponse?.message ?: "Gagal mengambil riwayat pesanan (respon sukses tapi data kosong/gagal)."
                        Toast.makeText(this@UserOrdersActivity, errorMessage, Toast.LENGTH_LONG).show()
                        Log.e("UserOrders", "API Gagal (success:false): $errorMessage")
                        binding.tvNoUserOrders.visibility = View.VISIBLE
                        binding.tvNoUserOrders.text = errorMessage
                        binding.rvUserOrders.visibility = View.GONE
                    }
                } else {
                    // Respon HTTP gagal (misal 401 Unauthorized, 404 Not Found, 500 Internal Server Error)
                    val errorBody = response.errorBody()?.string()
                    val errorMessage = "Gagal mengambil riwayat pesanan: ${response.code()} - ${errorBody ?: "Respon kosong"}"
                    Toast.makeText(this@UserOrdersActivity, errorMessage, Toast.LENGTH_LONG).show()
                    Log.e("UserOrders", "HTTP Error: $errorMessage")
                    binding.tvNoUserOrders.visibility = View.VISIBLE
                    binding.tvNoUserOrders.text = errorMessage
                    binding.rvUserOrders.visibility = View.GONE
                }
            }

            override fun onFailure(call: Call<AdminOrdersResponse>, t: Throwable) {
                // Kesalahan jaringan (tidak ada koneksi, timeout, dll)
                Log.e("UserOrders", "Network Error: ${t.message}", t)
                Toast.makeText(this@UserOrdersActivity, "Error koneksi: ${t.message}", Toast.LENGTH_LONG).show()

                binding.tvNoUserOrders.visibility = View.VISIBLE
                binding.tvNoUserOrders.text = "Gagal memuat pesanan: ${t.message}"
                binding.rvUserOrders.visibility = View.GONE
            }
        })
    }
}