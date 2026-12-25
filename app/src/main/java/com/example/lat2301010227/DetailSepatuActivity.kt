package com.example.lat2301010227 // <--- GANTI INI DENGAN PACKAGE APLIKASI ANDA YANG BENAR

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide // Import Glide

// Import kelas binding yang digenerate oleh View Binding
// Nama kelas binding akan otomatis digenerate dari nama layout XML Anda: activity_detail_sepatu.xml -> ActivityDetailSepatuBinding
import com.example.lat2301010227.databinding.ActivityDetailSepatuBinding

// Import kelas data Sepatu Anda. Sesuaikan path-nya jika berbeda.
import com.example.lat2301010227.ui.theme.Sepatu // Asumsi lokasi kelas Sepatu Anda

class DetailSepatuActivity : AppCompatActivity() {

    // Deklarasikan variabel binding
    private lateinit var binding: ActivityDetailSepatuBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Inisialisasi View Binding dengan meng-inflate layout
        binding = ActivityDetailSepatuBinding.inflate(layoutInflater)
        // Set root view dari binding sebagai content view Activity
        setContentView(binding.root) // Baris ini akan menjadi baris sekitar 53 di file Anda

        // Mengatur OnClickListener untuk tombol kembali (btnBackDetailProduk)
        // Akses langsung melalui objek 'binding'
        binding.btnBackDetailProduk.setOnClickListener {
            // Ketika tombol kembali diklik, Activity ini akan ditutup
            onBackPressedDispatcher.onBackPressed() // Cara modern dan direkomendasikan untuk menavigasi kembali
        }

        // Mendapatkan objek Sepatu yang dikirim melalui Intent
        // Menggunakan getSerializableExtra(). Pastikan kelas Sepatu mengimplementasikan Serializable.
        val dataSepatu = intent.getSerializableExtra("sepatu") as? Sepatu

        // Memeriksa apakah dataSepatu tidak null sebelum menggunakannya
        dataSepatu?.let { sepatu ->
            // Mengisi data ke View yang ada di layout menggunakan objek 'binding'
            binding.txtNama.text = sepatu.nama_produk
            binding.txtHarga.text = "Rp ${sepatu.harga}" // Memformat harga dengan "Rp"
            binding.txtDeskripsi.text = sepatu.deskripsi

            // Memuat gambar sepatu menggunakan Glide
            // Pastikan URL dasar API dan folder 'images' sudah benar
            val imageUrl = "http://10.0.2.2/api_sepatu/images/${sepatu.gambar}"
            Glide.with(this) // 'this' adalah Context dari Activity saat ini
                .load(imageUrl) // URL gambar yang akan dimuat
                .into(binding.imgDetail) // ImageView target untuk menampilkan gambar
        }
        // Blok 'else' opsional jika data sepatu tidak ditemukan (misalnya, jika intent kosong)

            // Contoh: Tampilkan pesan Toast dan tutup Activity
            // import android.widget.Toast
            // Toast.makeText(this, "Data sepatu tidak ditemukan.", Toast.LENGTH_LONG).show()
            // finish()
        }
    }
