package com.example.lat2301010227

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lat2301010227.adapter.NotificationAdapter
import com.example.lat2301010227.databinding.ActivityNotificationsBinding
import com.example.lat2301010227.ui.theme.Notification // Import kelas data Notifikasi

// Import ApiClient jika Anda akan memuat notifikasi dari API
// import com.example.lat2301010227.network.ApiClient

class NotificationsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNotificationsBinding
    private lateinit var notificationAdapter: NotificationAdapter
    private val notificationList = mutableListOf<Notification>() // Data list notifikasi

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNotificationsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Tombol Kembali
        binding.btnBackNotifications.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        // Setup RecyclerView
        binding.rvNotifications.layoutManager = LinearLayoutManager(this)
        notificationAdapter = NotificationAdapter(notificationList) { notification ->
            // Handle ketika item notifikasi diklik
            Toast.makeText(this, "Notifikasi '${notification.title}' diklik.", Toast.LENGTH_SHORT).show()
            // Di sini Anda bisa menambahkan logika lebih lanjut:
            // - Navigasi ke DetailOrderActivity jika notification.type == "order_update"
            // - Tampilkan dialog promo jika notification.type == "promotion"
            // - dll.
        }
        binding.rvNotifications.adapter = notificationAdapter

        // Panggil fungsi untuk memuat notifikasi
        loadNotifications()
    }

    private fun loadNotifications() {
        // Ini adalah tempat di mana Anda akan memuat data notifikasi.
        // Untuk demo, saya akan menggunakan data dummy.
        // Di aplikasi nyata, ini akan menjadi panggilan API ke backend Anda.

        // Contoh Data Dummy:
        val dummyNotifications = mutableListOf(
            Notification("1", "Pesanan Dikonfirmasi!", "Pesanan Anda #ORD001 telah berhasil dikonfirmasi.", "order_update", System.currentTimeMillis() - 3600000, isRead = false),
            Notification("2", "Promo Spesial Ramadhan!", "Dapatkan diskon 15% untuk semua sepatu Nike! Kode: RAMADHAN15.", "promotion", System.currentTimeMillis() - 7200000, isRead = false),
            Notification("3", "Pesanan Dikirim!", "Pesanan Anda #ORD002 sedang dalam perjalanan. Lacak pengiriman Anda sekarang!", "order_update", System.currentTimeMillis() - 10800000, isRead = true),
            Notification("4", "Verifikasi Akun", "Terima kasih telah mendaftar! Email Anda berhasil diverifikasi.", "account", System.currentTimeMillis() - 86400000, isRead = true)
        )

        notificationAdapter.updateData(dummyNotifications)

        // Tampilkan atau sembunyikan pesan "Tidak ada pemberitahuan"
        if (dummyNotifications.isEmpty()) {
            binding.rvNotifications.visibility = View.GONE
            binding.tvNoNotifications.visibility = View.VISIBLE
        } else {
            binding.rvNotifications.visibility = View.VISIBLE
            binding.tvNoNotifications.visibility = View.GONE
        }

        // --- Contoh Panggilan API (komentar, Anda perlu mengaktifkannya) ---
        /*
        val userId = // Dapatkan ID user dari SharedPreferences atau AuthManager
        ApiClient.getService().getNotifications(userId).enqueue(object : Callback<List<Notification>> {
            override fun onResponse(call: Call<List<Notification>>, response: Response<List<Notification>>) {
                if (response.isSuccessful) {
                    val notifications = response.body() ?: emptyList()
                    notificationAdapter.updateData(notifications.toMutableList())
                    if (notifications.isEmpty()) {
                        binding.rvNotifications.visibility = View.GONE
                        binding.tvNoNotifications.visibility = View.VISIBLE
                    } else {
                        binding.rvNotifications.visibility = View.VISIBLE
                        binding.tvNoNotifications.visibility = View.GONE
                    }
                } else {
                    Toast.makeText(this@NotificationsActivity, "Gagal memuat notifikasi", Toast.LENGTH_SHORT).show()
                    binding.rvNotifications.visibility = View.GONE
                    binding.tvNoNotifications.visibility = View.VISIBLE // Tampilkan pesan kosong jika gagal
                    Log.e("NotificationsActivity", "Error loading notifications: ${response.code()} - ${response.errorBody()?.string()}")
                }
            }

            override fun onFailure(call: Call<List<Notification>>, t: Throwable) {
                Toast.makeText(this@NotificationsActivity, "Koneksi gagal: ${t.message}", Toast.LENGTH_SHORT).show()
                binding.rvNotifications.visibility = View.GONE
                binding.tvNoNotifications.visibility = View.VISIBLE // Tampilkan pesan kosong jika gagal
                Log.e("NotificationsActivity", "Failure loading notifications: ${t.message}", t)
            }
        })
        */
    }
}