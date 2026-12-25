package com.example.lat2301010227

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.preference.PreferenceManager
import com.example.lat2301010227.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var sharedPreferences: SharedPreferences

    // Metode statis untuk menerapkan tema yang disimpan
    // Panggil ini di onCreate setiap Activity yang ingin mengikuti tema
    companion object {
        const val KEY_THEME_MODE = "theme_mode" // Kunci untuk menyimpan mode tema

        fun applySavedTheme(context: Context) {
            val sharedPrefs = PreferenceManager.getDefaultSharedPreferences(context)
            val themeMode = sharedPrefs.getInt(KEY_THEME_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
            AppCompatDelegate.setDefaultNightMode(themeMode)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // PENTING: Panggil applySavedTheme sebelum super.onCreate()
        applySavedTheme(this)

        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this)

        // --- Tombol Kembali di Header ---
        binding.btnBackSettings.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        // --- Tampilkan Versi Aplikasi ---
        displayAppVersion()

        // --- Listener untuk Bersihkan Cache ---
        binding.llClearCache.setOnClickListener {
            clearAppCache()
        }

        // --- Listener untuk Kebijakan Privasi ---
        binding.llPrivacyPolicy.setOnClickListener {
            val intent = Intent(this, ContentDisplayActivity::class.java).apply {
                putExtra(ContentDisplayActivity.EXTRA_CONTENT_TYPE, "privacy_policy")
            }
            startActivity(intent)
        }

        // --- Listener untuk Syarat & Ketentuan ---
        binding.llTermsAndConditions.setOnClickListener {
            val intent = Intent(this, ContentDisplayActivity::class.java).apply {
                putExtra(ContentDisplayActivity.EXTRA_CONTENT_TYPE, "terms_and_conditions")
            }
            startActivity(intent)
        }

        // --- Inisialisasi dan Logika Mode Gelap ---
        setupDarkModeSwitch()
    }

    private fun displayAppVersion() {
        try {
            val packageName = packageName
            val packageInfo = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                packageManager.getPackageInfo(packageName, 0)
            }
            // Mengatur teks untuk TextView yang baru dibuat untuk menampilkan versi
            binding.tvAppVersionDisplay.text = packageInfo.versionName
        } catch (e: PackageManager.NameNotFoundException) {
            binding.tvAppVersionDisplay.text = "Tidak diketahui"
            e.printStackTrace()
        }
    }

    private fun clearAppCache() {
        val cacheDir = applicationContext.cacheDir
        if (cacheDir.isDirectory) {
            val deleted = cacheDir.deleteRecursively()
            if (deleted) {
                Toast.makeText(this, "Cache berhasil dibersihkan!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Gagal membersihkan cache.", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "Tidak ada cache untuk dibersihkan.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupDarkModeSwitch() {
        // 1. Dapatkan status mode malam yang tersimpan
        val currentNightMode = sharedPreferences.getInt(KEY_THEME_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)

        // Set status switch sesuai dengan mode yang aktif saat ini
        binding.switchDarkMode.isChecked = (currentNightMode == AppCompatDelegate.MODE_NIGHT_YES)

        // 2. Tambahkan listener untuk perubahan status switch
        binding.switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            val newThemeMode = if (isChecked) {
                AppCompatDelegate.MODE_NIGHT_YES // Pengguna memilih mode gelap
            } else {
                AppCompatDelegate.MODE_NIGHT_NO  // Pengguna memilih mode terang
            }

            // Simpan pilihan tema baru ke SharedPreferences
            sharedPreferences.edit().putInt(KEY_THEME_MODE, newThemeMode).apply()

            // Terapkan mode tema baru ke seluruh aplikasi
            // Ini akan memicu Android untuk memuat ulang sumber daya (termasuk ikon dan warna)
            AppCompatDelegate.setDefaultNightMode(newThemeMode)

            // Penting: Rekreasi activity agar perubahan tema terlihat langsung
            // Ini akan memuat ulang layout dan secara otomatis memilih ikon/warna yang sesuai
            recreate()
        }
    }
}