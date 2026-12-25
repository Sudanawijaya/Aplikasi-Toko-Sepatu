package com.example.lat2301010227

import android.content.Context
import android.content.Intent // Tambahkan import ini jika Anda ingin mengarahkan ke LoginActivity
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lat2301010227.adapter.CartAdapter
import com.example.lat2301010227.databinding.ActivityCartBinding
import com.example.lat2301010227.ui.theme.CartItem
import com.example.lat2301010227.ui.theme.OrderRequest
import com.example.lat2301010227.ui.theme.OrderResponse
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.example.lat2301010227.RetrofitClient // Pastikan import ini benar
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.NumberFormat
import java.util.Locale

class CartActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCartBinding
    private lateinit var cartAdapter: CartAdapter
    private var cartItems: MutableList<CartItem> = mutableListOf()
    // Ubah dari Int menjadi String?, karena ID user disimpan sebagai String di SharedPreferences
    private var currentUserIdString: String? = null
    private var currentUserToken: String? = null // Menambahkan properti untuk token

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Ambil ID user dan Token dari SharedPreferences
        val prefs = getSharedPreferences("myPrefs", Context.MODE_PRIVATE)
        currentUserIdString = prefs.getString("user_id", null) // Ambil sebagai String dengan kunci "user_id"
        currentUserToken = prefs.getString("auth_token", null) // Ambil token autentikasi

        // Log untuk debugging: Cek apakah ID user dan token terambil
        Log.d("CART_DEBUG", "Retrieved userId in CartActivity: $currentUserIdString")
        Log.d("CART_DEBUG", "Retrieved userToken in CartActivity: $currentUserToken")


        // --- Periksa apakah ID Pengguna atau Token ditemukan ---
        if (currentUserIdString == null || currentUserToken == null) {
            Toast.makeText(this, "ID Pengguna atau Token tidak ditemukan. Silakan login ulang.", Toast.LENGTH_LONG).show()
            // Opsional: Redirect ke LoginActivity jika ID/Token tidak valid
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK // Bersihkan back stack
            startActivity(intent)
            finish() // Selesai aktivitas keranjang
            return // Hentikan eksekusi lebih lanjut
        }

        binding.rvCartItems.layoutManager = LinearLayoutManager(this)

        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.btnCheckout.setOnClickListener {
            if (cartItems.isEmpty()) {
                Toast.makeText(this, "Keranjang Anda kosong! Tidak bisa checkout.", Toast.LENGTH_SHORT).show()
            } else {
                createOrder()
            }
        }

        loadCartItems() // Muat item keranjang setelah user ID/token divalidasi
    }

    override fun onResume() {
        super.onResume()
        // Muat item keranjang setiap kali Activity di-resume,
        // Tapi pastikan validasi user ID/token dilakukan di onCreate untuk menghindari duplikasi Toast
        // atau jika perlu validasi ulang, lakukan dengan hati-hati.
        loadCartItems()
    }

    private fun loadCartItems() {
        val prefs = getSharedPreferences("cart_prefs", Context.MODE_PRIVATE)
        val gson = Gson()
        val existingCartJson = prefs.getString("cart_items", "[]")
        val type = object : TypeToken<MutableList<CartItem>>() {}.type
        cartItems = gson.fromJson(existingCartJson, type)

        if (!::cartAdapter.isInitialized) {
            cartAdapter = CartAdapter(cartItems,
                onQuantityChange = { updatedCartItem, newQuantity ->
                    updateItemQuantity(updatedCartItem, newQuantity)
                },
                onRemoveItem = { removedCartItem ->
                    removeItemFromCart(removedCartItem)
                }
            )
            binding.rvCartItems.adapter = cartAdapter
        } else {
            cartAdapter.updateData(cartItems)
        }

        updateTotalPrice()
    }

    private fun updateItemQuantity(cartItem: CartItem, newQuantity: Int) {
        if (newQuantity <= 0) {
            removeItemFromCart(cartItem)
            return
        }
        val index = cartItems.indexOfFirst { it.id_produk == cartItem.id_produk }
        if (index != -1) {
            cartItems[index].quantity = newQuantity
            saveCartItems()
            updateTotalPrice()
            cartAdapter.notifyItemChanged(index)
            Toast.makeText(this, "Kuantitas ${cartItem.nama_produk} diubah menjadi $newQuantity", Toast.LENGTH_SHORT).show()
        }
    }

    private fun removeItemFromCart(cartItem: CartItem) {
        val originalSize = cartItems.size
        cartItems.removeIf { it.id_produk == cartItem.id_produk }
        if (cartItems.size < originalSize) {
            saveCartItems()
            updateTotalPrice()
            cartAdapter.updateData(cartItems)
            Toast.makeText(this, "${cartItem.nama_produk} dihapus dari keranjang.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveCartItems() {
        val prefs = getSharedPreferences("cart_prefs", Context.MODE_PRIVATE)
        val editor = prefs.edit()
        val gson = Gson()
        val updatedCartJson = gson.toJson(cartItems)
        editor.putString("cart_items", updatedCartJson)
        editor.apply()
        Log.d("CartManager", "Keranjang disimpan: $updatedCartJson")
    }

    private fun updateTotalPrice() {
        var total = 0.0
        for (item in cartItems) {
            total += (item.harga * item.quantity).toDouble()
        }
        val formatRupiah = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
        binding.tvTotalPrice.text = formatRupiah.format(total)
    }

    private fun createOrder() {
        val totalAmount = cartItems.sumOf { (it.harga * it.quantity).toDouble() }

        // Pastikan ID user valid (konversi dari String ke Int untuk OrderRequest)
        val userIdInt = currentUserIdString?.toIntOrNull() // Konversi ke Int
        if (userIdInt == null || userIdInt == -1) { // Periksa jika konversi gagal atau ID -1
            Toast.makeText(this, "ID Pengguna tidak valid. Tidak bisa membuat order.", Toast.LENGTH_LONG).show()
            Log.e("OrderProcess", "Checkout aborted: currentUserIdString is null or not valid Int.")
            // Opsional: Redirect ke LoginActivity jika ID tidak valid
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
            return
        }
        // Pastikan keranjang tidak kosong
        if (cartItems.isEmpty()) {
            Toast.makeText(this, "Keranjang kosong. Tidak bisa membuat order.", Toast.LENGTH_LONG).show()
            Log.e("OrderProcess", "Checkout aborted: cartItems is empty.")
            return
        }

        // Buat objek OrderRequest
        val orderRequest = OrderRequest(
            id_user = userIdInt, // Gunakan ID user yang sudah dikonversi ke Int
            totalHarga = totalAmount,
            cartItems = cartItems.toList()
        )

        // --- PENTING: LOGGING UNTUK DEBUGGING JSON YANG DIKIRIM ---
        val jsonToSend = Gson().toJson(orderRequest)
        Log.d("OrderProcess", "Mengirim order JSON: $jsonToSend")
        // --- AKHIR LOGGING ---

        // Panggil API createOrder
        RetrofitClient.instance.createOrder(orderRequest).enqueue(object : Callback<OrderResponse> {
            override fun onResponse(call: Call<OrderResponse>, response: Response<OrderResponse>) {
                if (response.isSuccessful) {
                    val orderResponse = response.body()
                    if (orderResponse != null && orderResponse.success) {
                        Toast.makeText(this@CartActivity, orderResponse.message, Toast.LENGTH_LONG).show()
                        clearCart()
                        // TODO: Navigasi ke layar sukses order atau riwayat order
                        // Contoh: startActivity(Intent(this@CartActivity, UserOrdersActivity::class.java))
                    } else {
                        val errorMessage = orderResponse?.message ?: "Gagal membuat order (respon kosong)."
                        Toast.makeText(this@CartActivity, errorMessage, Toast.LENGTH_LONG).show()
                        Log.e("OrderProcess", "Gagal membuat order: $errorMessage")
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    val errorMessage = "Gagal membuat order: ${response.code()} - ${errorBody ?: "Respon kosong"}"
                    Toast.makeText(this@CartActivity, errorMessage, Toast.LENGTH_LONG).show()
                    Log.e("OrderProcess", "API Error: $errorMessage")
                }
            }

            override fun onFailure(call: Call<OrderResponse>, t: Throwable) {
                Toast.makeText(this@CartActivity, "Error koneksi: ${t.message}", Toast.LENGTH_LONG).show()
                Log.e("OrderProcess", "Network Error: ${t.message}")
            }
        })
    }

    private fun clearCart() {
        val prefs = getSharedPreferences("cart_prefs", Context.MODE_PRIVATE)
        val editor = prefs.edit()
        editor.putString("cart_items", "[]")
        editor.apply()
        cartItems.clear()
        cartAdapter.updateData(cartItems)
        updateTotalPrice()
        Log.d("CartManager", "Keranjang dikosongkan.")
    }
}