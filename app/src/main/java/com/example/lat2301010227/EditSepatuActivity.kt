package com.example.lat2301010227

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.lat2301010227.databinding.ActivityEditSepatuBinding
import com.example.lat2301010227.network.ApiClient
import com.example.lat2301010227.ui.theme.Sepatu
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EditSepatuActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditSepatuBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditSepatuBinding.inflate(layoutInflater)
        setContentView(binding.root) // ⬅️ WAJIB pakai ini, bukan setContentView(R.layout...)

        val sepatu = intent.getSerializableExtra("sepatu") as? Sepatu
        if (sepatu != null) {
            binding.edtNamaEdit.setText(sepatu.nama_produk)
            binding.edtKategoriEdit.setText(sepatu.kategori)
            binding.edtDeskripsiEdit.setText(sepatu.deskripsi)
            binding.edtGambarEdit.setText(sepatu.gambar)
            binding.edtStokEdit.setText(sepatu.stok.toString())
            binding.edtHargaEdit.setText(sepatu.harga.toString())

            binding.btnUpdate.setOnClickListener {
                val nama = binding.edtNamaEdit.text.toString()
                val kategori = binding.edtKategoriEdit.text.toString()
                val deskripsi = binding.edtDeskripsiEdit.text.toString()
                val gambar = binding.edtGambarEdit.text.toString()
                val stok = binding.edtStokEdit.text.toString().toIntOrNull() ?: 0
                val harga = binding.edtHargaEdit.text.toString().toLongOrNull() ?: 0L

                ApiClient.getService().updateSepatu(
                    id = sepatu.id_produk,
                    nama = nama,
                    kategori = kategori,
                    deskripsi = deskripsi,
                    gambar = gambar,
                    stok = stok,
                    harga = harga
                ).enqueue(object : Callback<ResponseBody> {
                    override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                        if (response.isSuccessful) {
                            Toast.makeText(this@EditSepatuActivity, "Berhasil update", Toast.LENGTH_SHORT).show()
                            finish()
                        } else {
                            Toast.makeText(this@EditSepatuActivity, "Gagal update", Toast.LENGTH_SHORT).show()
                        }
                    }

                    override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                        Toast.makeText(this@EditSepatuActivity, t.localizedMessage, Toast.LENGTH_SHORT).show()
                    }
                })
            }
        } else {
            Toast.makeText(this, "Data tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}


