package com.example.lat2301010227

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.lat2301010227.network.ApiClient
import com.example.lat2301010227.ui.theme.LoginResponse // Import LoginResponse
import com.example.lat2301010227.ui.theme.User // Import User

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginActivity : AppCompatActivity() {
    private lateinit var edtUsername: EditText
    private lateinit var edtPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var txtResult: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("myPrefs", Context.MODE_PRIVATE)
        // Periksa apakah pengguna sudah login
        if (prefs.getBoolean("isLogin", false)) {
            val storedRole = prefs.getString("role", "")
            val intent = if (storedRole == "admin") {
                Intent(this, MainActivity::class.java)
            } else {
                Intent(this, UserActivity::class.java)
            }
            startActivity(intent)
            finish() // Selesai aktivitas login agar tidak bisa kembali ke sini
            return // Hentikan eksekusi lebih lanjut
        }

        setContentView(R.layout.activity_login)
        edtUsername = findViewById(R.id.edtUsername)
        edtPassword = findViewById(R.id.edtPassword)
        btnLogin = findViewById(R.id.btnLogin)
        txtResult = findViewById(R.id.txtResult)

        btnLogin.setOnClickListener {
            val username = edtUsername.text.toString().trim()
            val password = edtPassword.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Username dan Password tidak boleh kosong", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val api = ApiClient.getService()
            api.loginUser(username, password).enqueue(object : Callback<LoginResponse> {
                override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {
                    val res = response.body() // Dapatkan objek respons dari body
                    if (response.isSuccessful && res?.success == true) { // Periksa sukses HTTP dan sukses API
                        val user = res.user // Dapatkan objek user dari respons

                        if (user != null) {
                            val editor = prefs.edit()
                            editor.putBoolean("isLogin", true)
                            editor.putString("username", user.username)
                            editor.putString("role", user.role)
                            // Simpan user ID sebagai String, dengan kunci "user_id"
                            editor.putString("user_id", user.id.toString())
                            // Simpan token autentikasi. Properti 'authToken' harus ada di kelas User.kt
                            editor.putString("auth_token", user.authToken) // Mengambil authToken dari objek user

                            editor.apply() // Terapkan perubahan ke SharedPreferences

                            // Logging untuk debugging setelah menyimpan
                            Log.d("LOGIN_SAVE_DEBUG", "Login Berhasil. Data tersimpan di SharedPreferences:")
                            Log.d("LOGIN_SAVE_DEBUG", "isLogin: ${prefs.getBoolean("isLogin", false)}")
                            Log.d("LOGIN_SAVE_DEBUG", "username: ${prefs.getString("username", "N/A")}")
                            Log.d("LOGIN_SAVE_DEBUG", "role: ${prefs.getString("role", "N/A")}")
                            Log.d("LOGIN_SAVE_DEBUG", "user_id: ${prefs.getString("user_id", "N/A_ID")}")
                            Log.d("LOGIN_SAVE_DEBUG", "auth_token: ${prefs.getString("auth_token", "N/A_TOKEN")}")


                            txtResult.text = "Login success. Selamat datang ${user.username} sebagai ${user.role}"
                            Toast.makeText(this@LoginActivity, "Login Berhasil!", Toast.LENGTH_SHORT).show()

                            // Navigasi ke Activity yang sesuai berdasarkan role
                            val intent = if (user.role == "admin") {
                                Intent(this@LoginActivity, MainActivity::class.java)
                            } else {
                                Intent(this@LoginActivity, UserActivity::class.java)
                            }
                            startActivity(intent)
                            finish() // Selesai aktivitas login
                        } else {
                            // Jika respons sukses tapi objek user null (tidak diharapkan)
                            txtResult.text = "Login berhasil, tapi data user tidak lengkap."
                            Toast.makeText(this@LoginActivity, "Login berhasil, tapi data user tidak lengkap.", Toast.LENGTH_SHORT).show()
                            Log.e("LoginActivity", "Login successful but user object is null in response.")
                        }

                    } else {
                        // Login gagal berdasarkan respons API (success = false atau kode HTTP non-2xx)
                        val errorMessage = res?.message ?: "Login gagal! Username atau password salah."
                        txtResult.text = errorMessage
                        Toast.makeText(this@LoginActivity, errorMessage, Toast.LENGTH_SHORT).show()
                        Log.e("LoginActivity", "Login failed: ${response.code()} - ${res?.message}")
                    }
                }

                override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                    // Kesalahan koneksi atau lainnya
                    txtResult.text = "Error: ${t.message}"
                    Toast.makeText(this@LoginActivity, "Error koneksi: ${t.message}", Toast.LENGTH_SHORT).show()
                    Log.e("LoginActivity", "Login API Error: ${t.message}", t)
                }
            })
        }
    }
}