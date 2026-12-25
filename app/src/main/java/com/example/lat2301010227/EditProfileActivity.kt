package com.example.lat2301010227

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.lat2301010227.databinding.ActivityEditProfileBinding
import com.example.lat2301010227.network.ApiClient
import okhttp3.ResponseBody
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EditProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditProfileBinding
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sharedPreferences = getSharedPreferences("myPrefs", Context.MODE_PRIVATE)

        // --- Tombol Kembali di Header ---
        binding.btnBackEditProfile.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        // --- Tampilkan Informasi Profil Saat Ini ---
        loadProfileData()

        // --- Listener untuk Tombol Simpan Perubahan ---
        binding.btnSaveProfile.setOnClickListener {
            saveProfileChanges()
        }

        // --- Listener untuk Ubah Password (opsional, arahkan ke Activity terpisah) ---
        // BARIS INI DIHAPUS KARENA LLCHANGEPASSWORD SUDAH DIHAPUS DARI XML INI
        // binding.llChangePassword.setOnClickListener {
        //     Toast.makeText(this, "Fitur Ubah Password akan datang!", Toast.LENGTH_SHORT).show()
        // }
    }

    private fun loadProfileData() {
        val username = sharedPreferences.getString("username", "")
        binding.edtEditUsername.setText(username)
    }

    private fun saveProfileChanges() {
        val newUsername = binding.edtEditUsername.text.toString().trim()

        if (newUsername.isEmpty()) {
            Toast.makeText(this, "Nama Pengguna tidak boleh kosong.", Toast.LENGTH_SHORT).show()
            return
        }

        val userId = sharedPreferences.getInt("id_user", -1)

        if (userId == -1) {
            Toast.makeText(this, "ID pengguna tidak ditemukan, silakan login ulang.", Toast.LENGTH_LONG).show()
            performLogout()
            return
        }

        ApiClient.getService().updateUserProfile(userId, newUsername)
            .enqueue(object : Callback<ResponseBody> {
                override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                    if (response.isSuccessful) {
                        val responseBody = response.body()?.string()
                        Log.d("EditProfileAPI", "Response: $responseBody")

                        try {
                            val jsonResponse = JSONObject(responseBody)
                            val success = jsonResponse.optBoolean("success", false)
                            val message = jsonResponse.optString("message", "Operasi tidak diketahui.")

                            if (success) {
                                Toast.makeText(this@EditProfileActivity, message, Toast.LENGTH_SHORT).show()
                                sharedPreferences.edit().putString("username", newUsername).apply()
                                setResult(RESULT_OK)
                                finish()
                            } else {
                                Toast.makeText(this@EditProfileActivity, "Gagal update: $message", Toast.LENGTH_LONG).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(this@EditProfileActivity, "Gagal memproses respons server. Cek Logcat.", Toast.LENGTH_LONG).show()
                            Log.e("EditProfileAPI", "Error parsing JSON: ${e.message}", e)
                        }
                    } else {
                        val errorBody = response.errorBody()?.string()
                        val errorMessage = "Error ${response.code()}: ${errorBody ?: response.message()}"
                        Toast.makeText(this@EditProfileActivity, "Gagal memperbarui profil: $errorMessage", Toast.LENGTH_LONG).show()
                        Log.e("EditProfileAPI", "API Error: $errorMessage")
                    }
                }

                override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                    Toast.makeText(this@EditProfileActivity, "Koneksi gagal: ${t.message}", Toast.LENGTH_LONG).show()
                    Log.e("EditProfileAPI", "API Failure: ${t.message}", t)
                }
            })
    }

    private fun performLogout() {
        sharedPreferences.edit().clear().apply()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}