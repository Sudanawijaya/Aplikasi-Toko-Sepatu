package com.example.lat2301010227

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.lat2301010227.databinding.ActivityProfileBinding
import android.view.View
import androidx.appcompat.app.AlertDialog // <--- Import ini untuk AlertDialog

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sharedPreferences = getSharedPreferences("myPrefs", Context.MODE_PRIVATE)

        binding.btnBackProfile.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        displayUserProfile()

        binding.llEditProfile.setOnClickListener {
            val intent = Intent(this, EditProfileActivity::class.java)
            startActivityForResult(intent, REQUEST_CODE_EDIT_PROFILE)
        }

        binding.llOrderHistory.setOnClickListener {
            Toast.makeText(this, "Melihat Riwayat Pesanan", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, AdminOrdersActivity::class.java)
            startActivity(intent)
        }

        binding.llChangePassword.setOnClickListener {
            val intent = Intent(this, ChangePasswordActivity::class.java)
            startActivityForResult(intent, REQUEST_CODE_CHANGE_PASSWORD)
        }

        binding.llSettings.setOnClickListener {
            val intent = Intent(this, SettingsActivity::class.java)
            startActivity(intent)
        }

        // --- Perbaikan di sini: Listener untuk tombol Logout dengan konfirmasi ---
        binding.llLogout.setOnClickListener { // Menggunakan ID yang benar dari XML
            showLogoutConfirmationDialog() // Panggil fungsi dialog konfirmasi
        }
    }

    private fun displayUserProfile() {
        val username = sharedPreferences.getString("username", "Pengguna")
        binding.tvProfileUsername.text = username
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CODE_EDIT_PROFILE && resultCode == RESULT_OK) {
            displayUserProfile()
            Toast.makeText(this, "Profil berhasil diperbarui!", Toast.LENGTH_SHORT).show()
        } else if (requestCode == REQUEST_CODE_CHANGE_PASSWORD && resultCode == RESULT_OK) {
            Toast.makeText(this, "Password berhasil diubah!", Toast.LENGTH_SHORT).show()
        }
    }

    // --- Fungsi Baru untuk Menampilkan Dialog Konfirmasi Logout ---
    private fun showLogoutConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("Konfirmasi Logout") // Judul dialog
            .setMessage("Apakah Anda yakin ingin keluar dari akun?") // Pesan konfirmasi
            .setPositiveButton("Ya") { dialog, which ->
                // Jika pengguna menekan "Ya", lakukan proses logout
                performLogout()
            }
            .setNegativeButton("Tidak") { dialog, which ->
                // Jika pengguna menekan "Tidak", tutup dialog saja
                dialog.dismiss()
            }
            .show() // Tampilkan dialog
    }

    // --- Fungsi untuk Melakukan Proses Logout (sama seperti sebelumnya) ---
    private fun performLogout() {
        // Hapus data sesi pengguna dari SharedPreferences
        sharedPreferences.edit().clear().apply()
        Toast.makeText(this, "Anda telah berhasil logout.", Toast.LENGTH_SHORT).show()

        // Arahkan pengguna kembali ke halaman Login dan hapus semua Activity sebelumnya
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish() // Tutup ProfileActivity
    }

    companion object {
        const val REQUEST_CODE_EDIT_PROFILE = 1001
        const val REQUEST_CODE_CHANGE_PASSWORD = 1002
    }
}