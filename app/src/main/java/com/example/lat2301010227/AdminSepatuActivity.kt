package com.example.lat2301010227

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
// import androidx.recyclerview.widget.LinearLayoutManager // Hapus atau jadikan komentar baris ini
import androidx.recyclerview.widget.GridLayoutManager // <--- TAMBAHKAN IMPORT INI
import com.example.lat2301010227.adapter.SepatuAdapterCRUD
import com.example.lat2301010227.databinding.ActivityAdminSepatuBinding
import com.example.lat2301010227.ui.theme.Sepatu
import com.example.lat2301010227.network.ApiClient
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import android.util.Log


class AdminSepatuActivity : AppCompatActivity(), SepatuAdapterCRUD.OnItemActionListener {

    private lateinit var binding: ActivityAdminSepatuBinding
    private lateinit var sepatuAdapter: SepatuAdapterCRUD

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminSepatuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sepatuAdapter = SepatuAdapterCRUD(mutableListOf(), this)

        // --- PERUBAHAN DI SINI UNTUK MENGATUR LAYOUT GRID ---
        binding.rvSepatu.layoutManager = GridLayoutManager(this, 3) // Mengatur 2 kolom grid
        // -----------------------------------------------------

        binding.rvSepatu.adapter = sepatuAdapter

        binding.btnTambah.setOnClickListener {
            startActivity(Intent(this, TambahSepatuActivity::class.java))
        }

        getData()
    }

    private fun getData() {
        ApiClient.getService().getSepatu().enqueue(object : Callback<List<Sepatu>> {
            override fun onResponse(call: Call<List<Sepatu>>, response: Response<List<Sepatu>>) {
                if (response.isSuccessful) {
                    sepatuAdapter.updateData(response.body() ?: emptyList())
                }
            }

            override fun onFailure(call: Call<List<Sepatu>>, t: Throwable) {
                Toast.makeText(this@AdminSepatuActivity, "Gagal: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    override fun onEdit(sepatu: Sepatu) {
        val intent = Intent(this, EditSepatuActivity::class.java)
        intent.putExtra("sepatu", sepatu)
        startActivity(intent)
    }

    override fun onDelete(sepatu: Sepatu) {
        Log.d("DELETE_CEK", "ID Produk: ${sepatu.id_produk}")

        ApiClient.getService().deleteSepatu(sepatu.id_produk).enqueue(object : Callback<ResponseBody> {
            override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@AdminSepatuActivity, "Berhasil dihapus", Toast.LENGTH_SHORT).show()
                    getData()
                } else {
                    Toast.makeText(this@AdminSepatuActivity, "Gagal hapus", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                Toast.makeText(this@AdminSepatuActivity, "Gagal: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }


    override fun onResume() {
        super.onResume()
        getData()
    }
}