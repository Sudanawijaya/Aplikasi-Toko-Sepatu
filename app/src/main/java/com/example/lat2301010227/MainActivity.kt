package com.example.lat2301010227

import android.content.Context // Pastikan Context diimport
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.LinearLayout // Import LinearLayout untuk findViewById
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lat2301010227.adapter.SepatuAdapterCRUD
import com.example.lat2301010227.databinding.ActivityMainBinding
import com.example.lat2301010227.ui.theme.Sepatu
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Locale

class MainActivity : AppCompatActivity() { // Ini adalah Admin Activity Anda

    private lateinit var binding: ActivityMainBinding
    private lateinit var sepatuAdapter: SepatuAdapterCRUD
    private var originalSepatuList: List<Sepatu> = emptyList()

    private val LOW_STOCK_THRESHOLD = 10

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 🔐 Cek login
        val prefs = getSharedPreferences("myPrefs", Context.MODE_PRIVATE) // Gunakan Context.MODE_PRIVATE
        if (!prefs.getBoolean("isLogin", false)) {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
            return
        }
        if (prefs.getString("role", "") != "admin") {
            Toast.makeText(this, "Akses ditolak", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogout.setOnClickListener {
            val editor = prefs.edit()
            editor.clear()
            editor.apply()

            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }

        binding.rvsepatu.layoutManager = LinearLayoutManager(this)

        binding.btnTambah.setOnClickListener {
            val intent = Intent(this, TambahSepatuActivity::class.java)
            startActivity(intent)
        }

        // Listener untuk filter kategori
        binding.tvAllProducts.setOnClickListener {
            applyFilter(FilterType.ALL_PRODUCTS)
        }

        binding.tvLowStock.setOnClickListener {
            applyFilter(FilterType.LOW_STOCK)
        }

        // Listener untuk filter Terbaru
        binding.tvLatest.setOnClickListener {
            applyFilter(FilterType.LATEST)
        }

        // --- Listener untuk Navigasi Bawah Admin ---
        // Item "PRODUK" (Home Admin)
        binding.bottomAdminNavigation.findViewById<LinearLayout>(R.id.nav_admin_product_item).setOnClickListener {
            // Sudah berada di MainActivity, jadi tidak perlu navigasi
            // Anda bisa tambahkan logic untuk memastikan ini adalah tampilan "Produk"
            Toast.makeText(this, "Anda di halaman PRODUK (Admin)", Toast.LENGTH_SHORT).show()
        }

        // Item "ORDER" (Daftar Pesanan Admin)
        binding.bottomAdminNavigation.findViewById<LinearLayout>(R.id.nav_admin_order_item).setOnClickListener {
            val intent = Intent(this, AdminOrdersActivity::class.java)
            startActivity(intent)
            // Anda bisa tambahkan finish() jika tidak ingin kembali ke halaman produk admin
        }

        // Item "SETTINGS"
        binding.bottomAdminNavigation.findViewById<LinearLayout>(R.id.nav_admin_settings_item).setOnClickListener {
            Toast.makeText(this, "Halaman SETTINGS (Admin)", Toast.LENGTH_SHORT).show()
            // TODO: Tambahkan Intent ke AdminSettingsActivity jika sudah ada
        }
        // --- Akhir Listener Navigasi Bawah Admin ---

        getDataSepatu() // Muat data sepatu saat Activity dibuat
    }

    override fun onResume() {
        super.onResume()
        getDataSepatu() // Muat ulang data sepatu setiap kali Activity kembali aktif
    }

    private fun getDataSepatu() {
        RetrofitClient.instance.getSepatu().enqueue(object : Callback<List<Sepatu>> {
            override fun onResponse(call: Call<List<Sepatu>>, response: Response<List<Sepatu>>) {
                if (response.isSuccessful) {
                    originalSepatuList = response.body() ?: emptyList()
                    // Pastikan filter kategori awal diterapkan
                    applyFilter(FilterType.ALL_PRODUCTS) // Atau filter yang terakhir aktif jika disimpan
                } else {
                    val errorBody = response.errorBody()?.string()
                    val errorMessage = if (errorBody.isNullOrBlank()) "Gagal memuat data sepatu (respons tidak sukses)" else "Gagal memuat data sepatu: $errorBody"
                    Toast.makeText(this@MainActivity, errorMessage, Toast.LENGTH_SHORT).show()
                    Log.e("MainActivity", "Error response: ${response.code()}, body: $errorBody")
                }
            }

            override fun onFailure(call: Call<List<Sepatu>>, t: Throwable) {
                Log.e("MainActivity", "Gagal koneksi: ${t.message}")
                Toast.makeText(this@MainActivity, "Gagal koneksi: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    // Enum untuk tipe filter
    private enum class FilterType {
        ALL_PRODUCTS,
        LOW_STOCK,
        LATEST
    }

    private fun applyFilter(filterType: FilterType) {
        val filteredList: List<Sepatu>
        when (filterType) {
            FilterType.ALL_PRODUCTS -> {
                filteredList = originalSepatuList
                updateCategoryUI(binding.tvAllProducts)
            }
            FilterType.LOW_STOCK -> {
                filteredList = originalSepatuList.filter {
                    it.stok < LOW_STOCK_THRESHOLD
                }
                updateCategoryUI(binding.tvLowStock)
            }
            FilterType.LATEST -> {
                filteredList = originalSepatuList
                    .filter { it.tanggal_stok_diperbarui != null && it.tanggal_stok_diperbarui!!.isNotBlank() } // Pastikan non-nullable sebelum .isNotBlank()
                    .sortedByDescending { sepatu ->
                        val dateString = sepatu.tanggal_stok_diperbarui
                        try {
                            SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).parse(dateString)
                        } catch (e: Exception) {
                            Log.e("MainActivity", "Error parsing stock update date '$dateString': ${e.message}")
                            java.util.Date(0)
                        }
                    }
                updateCategoryUI(binding.tvLatest)
            }
        }

        if (!::sepatuAdapter.isInitialized) {
            sepatuAdapter = SepatuAdapterCRUD(
                filteredList.toMutableList(),
                object : SepatuAdapterCRUD.OnItemActionListener {
                    override fun onEdit(sepatu: Sepatu) {
                        val intent = Intent(this@MainActivity, TambahSepatuActivity::class.java)
                        intent.putExtra("data", sepatu)
                        startActivity(intent)
                    }

                    override fun onDelete(sepatu: Sepatu) {
                        if (sepatu.id_produk.isBlank()) {
                            Toast.makeText(this@MainActivity, "ID kosong, tidak bisa hapus", Toast.LENGTH_SHORT).show()
                            return
                        }

                        Log.d("DELETE", "ID dikirim: ${sepatu.id_produk}")

                        RetrofitClient.instance.deleteSepatu(sepatu.id_produk)
                            .enqueue(object : Callback<ResponseBody> {
                                override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                                    Log.d("DELETE", "Response code: ${response.code()}, isSuccessful: ${response.isSuccessful}")

                                    if (response.isSuccessful) {
                                        Toast.makeText(
                                            this@MainActivity,
                                            "Berhasil menghapus: ${sepatu.nama_produk}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        getDataSepatu()
                                    } else {
                                        val errorBody = response.errorBody()?.string()
                                        val errorMessage = if (errorBody.isNullOrBlank()) "Gagal hapus data (respons tidak sukses)" else "Gagal hapus data: $errorBody"
                                        Toast.makeText(
                                            this@MainActivity,
                                            errorMessage,
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        Log.e("DELETE", "Error dari server: $errorBody")
                                    }
                                }

                                override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                                    Toast.makeText(this@MainActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                                    Log.e("DELETE", "onFailure: ${t.message}")
                                }
                            })
                    }
                })
            binding.rvsepatu.adapter = sepatuAdapter
        } else {
            sepatuAdapter.updateData(filteredList.toMutableList())
        }

        binding.edtSearch.removeTextChangedListener(null)
        binding.edtSearch.addTextChangedListener { editable ->
            val query = editable.toString()
            sepatuAdapter.updateData(filteredList.filter {
                it.nama_produk.contains(query, ignoreCase = true)
            })
        }
    }

    private fun updateCategoryUI(activeTv: TextView) {
        // Reset semua kategori ke inactive
        binding.tvAllProducts.setBackgroundResource(R.drawable.bg_category_inactive)
        binding.tvAllProducts.setTextColor(ContextCompat.getColor(this, R.color.dark_gray_text))

        binding.tvLowStock.setBackgroundResource(R.drawable.bg_category_inactive)
        binding.tvLowStock.setTextColor(ContextCompat.getColor(this, R.color.dark_gray_text))

        binding.tvLatest.setBackgroundResource(R.drawable.bg_category_inactive)
        binding.tvLatest.setTextColor(ContextCompat.getColor(this, R.color.dark_gray_text))

        // Set kategori yang aktif
        activeTv.setBackgroundResource(R.drawable.bg_category_active)
        activeTv.setTextColor(ContextCompat.getColor(this, android.R.color.white))
    }
}