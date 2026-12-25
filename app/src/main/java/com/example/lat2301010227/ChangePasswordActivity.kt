package com.example.lat2301010227

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.lat2301010227.databinding.ActivityChangePasswordBinding
import com.example.lat2301010227.network.ApiClient
import okhttp3.ResponseBody
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ChangePasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChangePasswordBinding
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChangePasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sharedPreferences = getSharedPreferences("myPrefs", Context.MODE_PRIVATE)

        // --- Tombol Kembali di Header ---
        binding.btnBackChangePassword.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        // --- Listener untuk Tombol Simpan Password Baru ---
        binding.btnSaveNewPassword.setOnClickListener {
            saveNewPassword()
        }
    }

    private fun saveNewPassword() {
        val oldPassword = binding.edtOldPassword.text.toString().trim()
        val newPassword = binding.edtNewPassword.text.toString().trim()
        val confirmNewPassword = binding.edtConfirmNewPassword.text.toString().trim()

        // --- Validasi Input ---
        if (oldPassword.isEmpty() || newPassword.isEmpty() || confirmNewPassword.isEmpty()) {
            Toast.makeText(this, "Semua kolom password harus diisi.", Toast.LENGTH_SHORT).show()
            return
        }

        if (newPassword != confirmNewPassword) {
            Toast.makeText(this, "Password baru dan konfirmasi tidak cocok.", Toast.LENGTH_SHORT).show()
            return
        }

        if (newPassword.length < 6) { // Contoh: password minimal 6 karakter
            Toast.makeText(this, "Password baru minimal 6 karakter.", Toast.LENGTH_SHORT).show()
            return
        }

        val userId = sharedPreferences.getInt("id_user", -1) // Pastikan kunci "id_user" konsisten

        if (userId == -1) {
            Toast.makeText(this, "ID pengguna tidak ditemukan, silakan login ulang.", Toast.LENGTH_LONG).show()
            performLogout()
            return
        }

        // --- Panggil API untuk Mengubah Password ---
        ApiClient.getService().changePassword(userId, oldPassword, newPassword)
            .enqueue(object : Callback<ResponseBody> {
                override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                    if (response.isSuccessful) {
                        val responseBody = response.body()?.string()
                        Log.d("ChangePasswordAPI", "Response: $responseBody")

                        try {
                            val jsonResponse = JSONObject(responseBody)
                            val success = jsonResponse.optBoolean("success", false)
                            val message = jsonResponse.optString("message", "Operasi tidak diketahui.")

                            if (success) {
                                Toast.makeText(this@ChangePasswordActivity, message, Toast.LENGTH_SHORT).show()
                                // Password berhasil diubah. Untuk keamanan, bisa dipaksa user login ulang
                                // agar token lama tidak valid, meskipun tidak selalu wajib tergantung sistem otentikasi.
                                // performLogout() // Uncomment jika ingin force logout
                                setResult(RESULT_OK) // Beri tahu ProfileActivity bahwa password berhasil diubah
                                finish() // Kembali ke ProfileActivity
                            } else {
                                Toast.makeText(this@ChangePasswordActivity, "Gagal: $message", Toast.LENGTH_LONG).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(this@ChangePasswordActivity, "Gagal memproses respons server. Cek Logcat.", Toast.LENGTH_LONG).show()
                            Log.e("ChangePasswordAPI", "Error parsing JSON: ${e.message}", e)
                        }
                    } else {
                        val errorBody = response.errorBody()?.string()
                        val errorMessage = "Error ${response.code()}: ${errorBody ?: response.message()}"
                        Toast.makeText(this@ChangePasswordActivity, "Gagal mengubah password: $errorMessage", Toast.LENGTH_LONG).show()
                        Log.e("ChangePasswordAPI", "API Error: $errorMessage")
                    }
                }

                override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                    Toast.makeText(this@ChangePasswordActivity, "Koneksi gagal: ${t.message}", Toast.LENGTH_LONG).show()
                    Log.e("ChangePasswordAPI", "API Failure: ${t.message}", t)
                }
            })
    }

    // Fungsi performLogout (diulang di sini jika diperlukan, atau bisa dipindahkan ke utilitas)
    private fun performLogout() {
        sharedPreferences.edit().clear().apply()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}