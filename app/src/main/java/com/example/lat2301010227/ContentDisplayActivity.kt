package com.example.lat2301010227 // Sesuaikan dengan package Anda

import android.os.Bundle
import android.webkit.WebViewClient // Penting untuk WebView
import androidx.appcompat.app.AppCompatActivity
import com.example.lat2301010227.databinding.ActivityContentDisplayBinding // Otomatis digenerate

class ContentDisplayActivity : AppCompatActivity() {

    private lateinit var binding: ActivityContentDisplayBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityContentDisplayBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // --- Tombol Kembali di Header ---
        binding.btnBackContent.setOnClickListener {
            onBackPressedDispatcher.onBackPressed() // Kembali ke activity sebelumnya
        }

        // --- Ambil data dari Intent ---
        val contentType = intent.getStringExtra(EXTRA_CONTENT_TYPE)
        val contentUrl = intent.getStringExtra(EXTRA_CONTENT_URL) // Opsi jika memuat dari URL web

        // Atur judul halaman
        binding.tvContentTitle.text = when (contentType) {
            "privacy_policy" -> "Kebijakan Privasi"
            "terms_and_conditions" -> "Syarat & Ketentuan"
            else -> "Informasi"
        }

        // Konfigurasi WebView
        binding.webViewContent.settings.javaScriptEnabled = true // Aktifkan JavaScript jika konten membutuhkannya
        binding.webViewContent.webViewClient = WebViewClient() // Penting: agar link dibuka di WebView, bukan di browser eksternal

        // Muat konten
        if (contentUrl != null && contentUrl.startsWith("http")) {
            // Opsi 1: Muat dari URL web
            binding.webViewContent.loadUrl(contentUrl)
        } else {
            // Opsi 2: Muat dari file HTML lokal di folder assets
            val fileName = when (contentType) {
                "privacy_policy" -> "privacy_policy.html"
                "terms_and_conditions" -> "terms_and_conditions.html"
                else -> "index.html" // File default jika tidak ada tipe yang cocok
            }
            binding.webViewContent.loadUrl("file:///android_asset/$fileName")
        }
    }

    // Gunakan companion object untuk mendefinisikan kunci Intent Extra
    companion object {
        const val EXTRA_CONTENT_TYPE = "content_type"
        const val EXTRA_CONTENT_URL = "content_url" // Untuk opsi URL web
    }
}