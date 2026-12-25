package com.example.lat2301010227

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.GridLayoutManager
import androidx.viewpager2.widget.ViewPager2
import com.example.lat2301010227.adapter.SepatuAdapterReadOnly
import com.example.lat2301010227.databinding.ActivityUserBinding
import com.example.lat2301010227.ui.theme.Sepatu
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import com.example.lat2301010227.network.ApiClient
import com.example.lat2301010227.ProfileActivity
import com.example.lat2301010227.NotificationsActivity
import com.example.lat2301010227.data.BannerItem
import com.example.lat2301010227.adapter.BannerAdapter
import com.example.lat2301010227.CartActivity // Pastikan import ini ada dan kelasnya benar
import com.example.lat2301010227.UserOrdersActivity // Import UserOrdersActivity

class UserActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUserBinding
    private lateinit var sepatuAdapter: SepatuAdapterReadOnly
    private var originalSepatuList: List<Sepatu> = emptyList()
    private var currentActiveCategoryTv: TextView? = null // Akan menyimpan TextView kategori yang sedang aktif

    // Variabel untuk Banner Otomatis
    private lateinit var viewPagerBanner: ViewPager2
    private lateinit var bannerAdapter: BannerAdapter
    private val bannerItems = mutableListOf<BannerItem>()
    private val handler = Handler(Looper.getMainLooper())
    private val SCROLL_DELAY: Long = 5000 // 5 detik

    private val scrollRunnable = object : Runnable {
        override fun run() {
            if (bannerItems.isNotEmpty()) {
                val currentItem = viewPagerBanner.currentItem
                val nextItem = if (currentItem == bannerItems.size - 1) 0 else currentItem + 1
                viewPagerBanner.setCurrentItem(nextItem, true) // Gulir dengan animasi
            }
            handler.postDelayed(this, SCROLL_DELAY)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // --- Cek login dan role (penting untuk alur aplikasi) ---
        val prefs = getSharedPreferences("myPrefs", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("isLogin", false)) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return // Hentikan eksekusi lebih lanjut jika belum login
        }

        if (prefs.getString("role", "") != "user") {
            Toast.makeText(this, "Akses ditolak", Toast.LENGTH_SHORT).show()
            finish()
            return // Hentikan eksekusi lebih lanjut jika bukan role user
        }
        // --- Akhir Cek login dan role ---

        binding = ActivityUserBinding.inflate(layoutInflater)
        setContentView(binding.root)

        updateWelcomeMessage()

        // Penting: rvUserSepatu.layoutManager harus diatur sebelum adapter
        binding.rvUserSepatu.layoutManager = GridLayoutManager(this, 2)

        // --- Inisialisasi Banner Otomatis ---
        viewPagerBanner = binding.viewPagerBanner
        setupBanner()
        // --- Akhir Inisialisasi Banner Otomatis ---

        // --- Listener untuk Tombol Notifikasi Pesanan di Header ---
        binding.btnNotificationOrder.setOnClickListener {
            val intent = Intent(this, NotificationsActivity::class.java)
            startActivity(intent)
        }

        // --- Listener untuk Filter Kategori ---
        // Inisialisasi kategori aktif awal ke "Semua Kategori"
        currentActiveCategoryTv = binding.tvCategoryAll
        updateCategoryUI("Semua Kategori") // Panggil ini untuk mengatur UI kategori awal

        binding.tvCategoryAll.setOnClickListener {
            applyCategoryFilter("Semua Kategori")
        }
        binding.tvCategoryNikeAir.setOnClickListener {
            applyCategoryFilter("Nike Air")
        }
        binding.tvCategoryNikeDunk.setOnClickListener {
            applyCategoryFilter("Nike Dunk")
        }
        binding.tvCategoryNikeZoom.setOnClickListener {
            applyCategoryFilter("Nike Zoom")
        }
        binding.tvCategoryNikeRun.setOnClickListener {
            applyCategoryFilter("Nike Run")
        }
        // --- Akhir Listener Filter Kategori ---

        // --- Listener untuk Navigasi Bawah ---
        binding.bottomNavigation.findViewById<LinearLayout>(R.id.nav_home_item).setOnClickListener {
            Toast.makeText(this, "Anda sudah di Halaman Utama", Toast.LENGTH_SHORT).show()
        }

        binding.bottomNavigation.findViewById<LinearLayout>(R.id.nav_order_item).setOnClickListener {
            // Mengarahkan ke UserOrdersActivity
            val intent = Intent(this, UserOrdersActivity::class.java) // <--- PERBAIKAN DI SINI
            startActivity(intent)
        }

        binding.bottomNavigation.findViewById<LinearLayout>(R.id.nav_mycart_item).setOnClickListener {
            val intent = Intent(this, CartActivity::class.java)
            startActivity(intent)
        }

        binding.bottomNavigation.findViewById<LinearLayout>(R.id.nav_profil_item).setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
        }
        // --- Akhir Listener Navigasi Bawah ---

        getDataSepatu() // Panggil untuk memuat data sepatu saat Activity dibuat
        setupSearchListener() // Siapkan listener pencarian
    }

    private fun setupBanner() {
        // Contoh data banner. Ganti dengan gambar dan info promosi Anda!
        // Pastikan resource ID (R.drawable.banner_1, dll) sudah ada di folder res/drawable Anda.
        bannerItems.add(BannerItem(R.drawable.banner_1, "Diskon Spesial Nike Air!", "Dapatkan potongan harga hingga 30% untuk koleksi Nike Air terbaru.", "https://www.nike.com/air"))
        bannerItems.add(BannerItem(R.drawable.banner_2, "Koleksi Nike Dunk Terbaru!", "Jangan lewatkan edisi terbatas Nike Dunk yang baru tiba!", "https://www.nike.com/dunk"))
        bannerItems.add(BannerItem(R.drawable.banner_3, "Flash Sale Sepatu Pilihan!", "Diskon hingga 50% untuk sepatu pilihan selama 24 jam saja!", "https://www.nike.com/sale"))
        // Tambahkan lebih banyak banner sesuai kebutuhan Anda.

        bannerAdapter = BannerAdapter(bannerItems)
        viewPagerBanner.adapter = bannerAdapter

        // Tambahkan Page Change Callback jika Anda ingin memperbarui indikator halaman (dots)
        // viewPagerBanner.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
        //     override fun onPageSelected(position: Int) {
        //         // Logika untuk memperbarui indikator halaman di sini
        //     }
        // })
    }

    private fun updateWelcomeMessage() {
        val prefs = getSharedPreferences("myPrefs", Context.MODE_PRIVATE)
        val username = prefs.getString("username", "User")
        binding.txtWelcome.text = "Selamat datang, $username!"
    }

    override fun onResume() {
        super.onResume()
        updateWelcomeMessage()
        getDataSepatu() // Panggil lagi untuk refresh data jika perlu
        // Mulai pergeseran otomatis saat activity aktif
        handler.postDelayed(scrollRunnable, SCROLL_DELAY)
    }

    override fun onPause() {
        super.onPause()
        // Hentikan pergeseran otomatis saat activity di-pause untuk mencegah kebocoran memori
        handler.removeCallbacks(scrollRunnable)
    }

    override fun onDestroy() {
        super.onDestroy()
        // Pastikan semua callback dihapus saat activity dihancurkan
        handler.removeCallbacks(scrollRunnable)
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_user, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_logout -> {
                val prefs = getSharedPreferences("myPrefs", Context.MODE_PRIVATE)
                prefs.edit().clear().apply()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun getDataSepatu() {
        ApiClient.getService().getSepatu().enqueue(object : Callback<List<Sepatu>> {
            override fun onResponse(call: Call<List<Sepatu>>, response: Response<List<Sepatu>>) {
                if (response.isSuccessful) {
                    originalSepatuList = response.body() ?: emptyList()
                    // Pastikan filter kategori diterapkan setelah data dimuat
                    applyCategoryFilter(currentActiveCategoryTv?.text?.toString() ?: "Semua Kategori")
                } else {
                    val errorBody = response.errorBody()?.string()
                    val errorMessage = if (errorBody.isNullOrBlank()) "Gagal memuat data sepatu (respons tidak sukses)" else "Gagal memuat data sepatu: $errorBody"
                    Toast.makeText(this@UserActivity, errorMessage, Toast.LENGTH_SHORT).show()
                    Log.e("UserActivity", "Error response: ${response.code()}, body: $errorBody")
                }
            }

            override fun onFailure(call: Call<List<Sepatu>>, t: Throwable) {
                Toast.makeText(this@UserActivity, "Gagal koneksi: ${t.message}", Toast.LENGTH_SHORT).show()
                Log.e("UserActivity", "Gagal koneksi: ${t.message}", t)
            }
        })
    }

    private fun setupSearchListener() {
        binding.edtSearchUser.addTextChangedListener { editable ->
            val query = editable.toString().trim()
            val filteredByCategoryList: List<Sepatu> = if (currentActiveCategoryTv?.text?.toString() == "Semua Kategori" || currentActiveCategoryTv == null) {
                originalSepatuList
            } else {
                originalSepatuList.filter {
                    it.kategori.equals(currentActiveCategoryTv?.text?.toString(), ignoreCase = true)
                }
            }

            val searchFilteredList = filteredByCategoryList.filter {
                it.nama_produk.contains(query, ignoreCase = true) ||
                        it.kategori.contains(query, ignoreCase = true)
            }.toMutableList()

            // Jika adapter belum diinisialisasi, inisialisasi di sini
            if (!::sepatuAdapter.isInitialized) {
                sepatuAdapter = SepatuAdapterReadOnly(searchFilteredList)
                binding.rvUserSepatu.adapter = sepatuAdapter
            } else {
                sepatuAdapter.updateData(searchFilteredList)
            }
        }
    }

    private fun applyCategoryFilter(category: String) {
        val filteredList: List<Sepatu>

        if (category == "Semua Kategori") {
            filteredList = originalSepatuList
        } else {
            filteredList = originalSepatuList.filter {
                it.kategori.equals(category, ignoreCase = true)
            }
        }

        // Jika adapter belum diinisialisasi, inisialisasi di sini
        if (!::sepatuAdapter.isInitialized) {
            sepatuAdapter = SepatuAdapterReadOnly(filteredList.toMutableList())
            binding.rvUserSepatu.adapter = sepatuAdapter
        } else {
            sepatuAdapter.updateData(filteredList.toMutableList())
        }

        // Panggil updateCategoryUI setelah filter diterapkan
        updateCategoryUI(category)
        binding.edtSearchUser.setText("") // Reset text pencarian saat kategori berubah
    }

    private fun updateCategoryUI(activeCategoryText: String) {
        resetCategoryUIs() // Reset semua kategori ke tampilan inactive

        when (activeCategoryText) {
            "Semua Kategori" -> setActiveCategoryUI(binding.tvCategoryAll)
            "Nike Air" -> setActiveCategoryUI(binding.tvCategoryNikeAir)
            "Nike Dunk" -> setActiveCategoryUI(binding.tvCategoryNikeDunk)
            "Nike Zoom" -> setActiveCategoryUI(binding.tvCategoryNikeZoom)
            "Nike Run" -> setActiveCategoryUI(binding.tvCategoryNikeRun)
        }
    }

    private fun resetCategoryUIs() {
        val allCategoryTextViews = listOf(
            binding.tvCategoryAll,
            binding.tvCategoryNikeAir,
            binding.tvCategoryNikeDunk,
            binding.tvCategoryNikeZoom,
            binding.tvCategoryNikeRun
        )
        for (tv in allCategoryTextViews) {
            tv.setBackgroundResource(R.drawable.bg_category_inactive)
            // Menggunakan warna dari resource custom yang sudah tema-aware
            tv.setTextColor(ContextCompat.getColor(this, R.color.color_category_inactive_text))
        }
    }

    // FUNGSI INI ADALAH FUNGSI KUNCI YANG DIPERBAIKI UNTUK WARNA TEKS KATEGORI AKTIF
    private fun setActiveCategoryUI(tv: TextView) {
        tv.setBackgroundResource(R.drawable.bg_category_active)
        // Menggunakan warna dari resource custom yang sudah tema-aware
        tv.setTextColor(ContextCompat.getColor(this, R.color.color_category_active_text))
        currentActiveCategoryTv = tv
    }
}