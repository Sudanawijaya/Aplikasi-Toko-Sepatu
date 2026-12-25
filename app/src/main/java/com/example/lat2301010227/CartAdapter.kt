package com.example.lat2301010227.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.lat2301010227.R
import com.example.lat2301010227.databinding.ItemCartBinding // Nama binding untuk item_cart.xml
import com.example.lat2301010227.ui.theme.CartItem
import java.text.NumberFormat
import java.util.Locale

class CartAdapter(
    private var cartItems: MutableList<CartItem>,
    private val onQuantityChange: (CartItem, Int) -> Unit, // Callback untuk perubahan kuantitas
    private val onRemoveItem: (CartItem) -> Unit // Callback untuk penghapusan item
) : RecyclerView.Adapter<CartAdapter.ViewHolder>() {

    private val BASE_URL_GAMBAR = "http://10.0.2.2/api_sepatu/images/" // Sesuaikan dengan BASE_URL_GAMBAR Anda

    inner class ViewHolder(val binding: ItemCartBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(cartItem: CartItem) {
            binding.tvCartItemName.text = cartItem.nama_produk
            binding.tvQuantity.text = cartItem.quantity.toString()

            val formatRupiah = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
            binding.tvCartItemPrice.text = formatRupiah.format(cartItem.harga)

            val imageUrl = BASE_URL_GAMBAR + cartItem.gambar
            Glide.with(binding.ivCartItemImage.context)
                .load(imageUrl)
                .placeholder(R.drawable.image_foto)
                .error(R.drawable.placeholder_image)
                .into(binding.ivCartItemImage)

            // Listener untuk tombol tambah kuantitas
            binding.btnIncreaseQuantity.setOnClickListener {
                onQuantityChange(cartItem, cartItem.quantity + 1)
            }

            // Listener untuk tombol kurang kuantitas
            binding.btnDecreaseQuantity.setOnClickListener {
                onQuantityChange(cartItem, cartItem.quantity - 1)
            }

            // Listener untuk tombol hapus item
            binding.btnRemoveItem.setOnClickListener {
                onRemoveItem(cartItem)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCartBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = cartItems.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(cartItems[position])
    }

    fun updateData(newList: MutableList<CartItem>) {
        cartItems.clear()
        cartItems.addAll(newList)
        notifyDataSetChanged()
    }
}