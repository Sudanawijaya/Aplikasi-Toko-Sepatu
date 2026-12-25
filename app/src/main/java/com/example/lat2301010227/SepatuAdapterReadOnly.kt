package com.example.lat2301010227.adapter

import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.lat2301010227.R
import com.example.lat2301010227.databinding.ItemSepatuBinding // Ini akan menggunakan btnAddToCart sebagai MaterialButton
import com.example.lat2301010227.ui.theme.CartItem
import com.example.lat2301010227.ui.theme.Sepatu
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.google.android.material.button.MaterialButton // Import MaterialButton jika diperlukan untuk casting

class SepatuAdapterReadOnly(
    private var listSepatu: List<Sepatu>
) : RecyclerView.Adapter<SepatuAdapterReadOnly.ViewHolder>() {

    private val BASE_URL_GAMBAR = "http://10.0.2.2/api_sepatu/images/"

    inner class ViewHolder(val binding: ItemSepatuBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(sepatu: Sepatu) {
            binding.txtnamasepatu.text = sepatu.nama_produk
            binding.txtdeskripsi.text = sepatu.deskripsi
            binding.txtharga.text = "Rp ${sepatu.harga}"

            val imageUrl = BASE_URL_GAMBAR + sepatu.gambar
            Log.d("GambarAdapter", "Memuat gambar dari URL: $imageUrl")

            Glide.with(binding.root.context)
                .load(imageUrl)
                .placeholder(R.drawable.image_foto)
                .error(R.drawable.placeholder_image)
                .into(binding.imgsepatu)

            // Tombol Lihat Detail
            binding.btnDetail.setOnClickListener {
                val intent = Intent(binding.root.context, com.example.lat2301010227.DetailSepatuActivity::class.java)
                intent.putExtra("sepatu", sepatu)
                binding.root.context.startActivity(intent)
            }

            // Tombol Tambah ke Keranjang
            // binding.btnAddToCart seharusnya sudah MaterialButton di binding class
            binding.btnAddToCart.setOnClickListener { // Ini harusnya sudah OK
                addItemToCart(binding.root.context, sepatu)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSepatuBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = listSepatu.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(listSepatu[position])
    }

    fun updateData(newList: List<Sepatu>) {
        listSepatu = newList
        notifyDataSetChanged()
    }

    private fun addItemToCart(context: Context, sepatu: Sepatu) {
        val prefs = context.getSharedPreferences("cart_prefs", Context.MODE_PRIVATE)
        val editor = prefs.edit()
        val gson = Gson()

        val existingCartJson = prefs.getString("cart_items", "[]")
        val type = object : TypeToken<MutableList<CartItem>>() {}.type
        val cartItems: MutableList<CartItem> = gson.fromJson(existingCartJson, type)

        val existingItem = cartItems.find { it.id_produk == sepatu.id_produk }

        if (existingItem != null) {
            existingItem.quantity++
            Toast.makeText(context, "Kuantitas ${sepatu.nama_produk} diperbarui di keranjang.", Toast.LENGTH_SHORT).show()
        } else {
            val newItem = CartItem(
                id_produk = sepatu.id_produk,
                nama_produk = sepatu.nama_produk,
                harga = sepatu.harga.toInt(),
                gambar = sepatu.gambar,
                quantity = 1
            )
            cartItems.add(newItem)
            Toast.makeText(context, "${sepatu.nama_produk} ditambahkan ke keranjang.", Toast.LENGTH_SHORT).show()
        }

        val updatedCartJson = gson.toJson(cartItems)
        editor.putString("cart_items", updatedCartJson)
        editor.apply()

        Log.d("CartManager", "Keranjang diperbarui: $updatedCartJson")
    }
}