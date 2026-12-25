package com.example.lat2301010227

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lat2301010227.adapter.AdminOrderAdapter
import com.example.lat2301010227.databinding.ActivityAdminOrdersBinding
import com.example.lat2301010227.ui.theme.AdminOrder
import com.example.lat2301010227.ui.theme.AdminOrdersResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AdminOrdersActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminOrdersBinding
    private lateinit var adminOrderAdapter: AdminOrderAdapter // Deklarasi sebagai lateinit
    private var orderList: MutableList<AdminOrder> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminOrdersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // --- PERBAIKAN DI SINI ---
        // 1. Inisialisasi adapter sejak awal (dengan daftar kosong)
        adminOrderAdapter = AdminOrderAdapter(mutableListOf()) { order ->
            // TODO: Aksi ketika pesanan di admin diklik
            Toast.makeText(this@AdminOrdersActivity, "Order dari ${order.username} diklik!", Toast.LENGTH_SHORT).show()
        }

        // 2. Hubungkan LayoutManager dan Adapter ke RecyclerView
        binding.rvAdminOrders.layoutManager = LinearLayoutManager(this)
        binding.rvAdminOrders.adapter = adminOrderAdapter // <--- MOVED THIS LINE HERE

        Log.d("AdminOrdersDebug", "RecyclerView dan Adapter diinisialisasi di onCreate.")
        // --- AKHIR PERBAIKAN ---

        binding.btnBackAdminOrders.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        getAllOrders() // Panggilan API untuk memuat data (adapter sudah terhubung)
    }

    override fun onResume() {
        super.onResume()
        getAllOrders()
    }

    private fun getAllOrders() {
        Log.d("AdminOrdersDebug", "Memulai panggilan API getAllOrders...")
        RetrofitClient.instance.getAllOrders().enqueue(object : Callback<AdminOrdersResponse> {
            override fun onResponse(call: Call<AdminOrdersResponse>, response: Response<AdminOrdersResponse>) {
                Log.d("AdminOrdersDebug", "onResponse dipanggil.")
                Log.d("AdminOrdersDebug", "HTTP Response Code: ${response.code()}")
                Log.d("AdminOrdersDebug", "Response isSuccessful: ${response.isSuccessful}")

                if (response.isSuccessful) {
                    val adminResponse = response.body()
                    Log.d("AdminOrdersDebug", "Raw Response Body: $adminResponse")

                    Log.d("AdminOrdersDebug", "API Response Success: ${adminResponse?.success}")
                    Log.d("AdminOrdersDebug", "API Response Message: ${adminResponse?.message}")
                    Log.d("AdminOrdersDebug", "Orders count received (from response body): ${adminResponse?.orders?.size ?: 0}")

                    if (adminResponse != null && adminResponse.success) {
                        orderList.clear()
                        orderList.addAll(adminResponse.orders) // Menambahkan pesanan dari respons API

                        Log.d("AdminOrdersDebug", "Total orders in orderList after addAll: ${orderList.size}")

                        if (orderList.isEmpty()) {
                            binding.tvNoOrders.visibility = View.VISIBLE
                            binding.rvAdminOrders.visibility = View.GONE
                            Log.d("AdminOrdersDebug", "orderList is empty. Showing tvNoOrders.")
                        } else {
                            binding.tvNoOrders.visibility = View.GONE
                            binding.rvAdminOrders.visibility = View.VISIBLE
                            Log.d("AdminOrdersDebug", "Orders found. Updating RecyclerView.")
                        }

                        // --- PERBAIKAN DI SINI ---
                        // Tidak perlu lagi `if (!::adminOrderAdapter.isInitialized)`
                        // Karena adapter sudah diinisialisasi dan di-set di onCreate
                        adminOrderAdapter.updateData(orderList) // Cukup update datanya
                        Log.d("AdminOrdersDebug", "Adapter updated with new data.")
                        // --- AKHIR PERBAIKAN ---

                    } else {
                        val errorMessage = adminResponse?.message ?: "Gagal mengambil daftar pesanan (respon sukses tapi data kosong)."
                        Toast.makeText(this@AdminOrdersActivity, errorMessage, Toast.LENGTH_LONG).show()
                        Log.e("AdminOrders", "Gagal mengambil pesanan: $errorMessage")
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    val errorMessage = "Gagal mengambil daftar pesanan: ${response.code()} - ${errorBody ?: "Respon kosong"}"
                    Toast.makeText(this@AdminOrdersActivity, errorMessage, Toast.LENGTH_LONG).show()
                    Log.e("AdminOrders", "API Error: $errorMessage")
                }
            }

            override fun onFailure(call: Call<AdminOrdersResponse>, t: Throwable) {
                Log.e("AdminOrders", "Network Error: ${t.message}", t)
                Toast.makeText(this@AdminOrdersActivity, "Error koneksi: ${t.message}", Toast.LENGTH_LONG).show()

                binding.tvNoOrders.visibility = View.VISIBLE
                binding.tvNoOrders.text = "Gagal memuat pesanan: ${t.message}"
                binding.rvAdminOrders.visibility = View.GONE
                Log.d("AdminOrdersDebug", "onFailure triggered. Showing tvNoOrders due to network error.")
            }
        })
    }
}