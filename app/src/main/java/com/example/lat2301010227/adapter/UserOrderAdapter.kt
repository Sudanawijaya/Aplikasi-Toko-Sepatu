package com.example.lat2301010227.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.lat2301010227.R // Pastikan ini import yang benar ke R Anda
import com.example.lat2301010227.databinding.ItemUserOrderBinding // Import binding untuk item_user_order.xml
import com.example.lat2301010227.ui.theme.AdminOrder // Model data pesanan user
import com.example.lat2301010227.ui.theme.AdminOrderItem // Model data item pesanan user
import java.text.SimpleDateFormat
import java.util.Locale

class UserOrderAdapter(
    private var orderList: MutableList<AdminOrder>, // Data yang akan ditampilkan
    private val onItemClick: (AdminOrder) -> Unit // Listener untuk klik item utama
) : RecyclerView.Adapter<UserOrderAdapter.UserOrderViewHolder>() {

    // ViewHolder untuk setiap item pesanan di RecyclerView
    class UserOrderViewHolder(private val binding: ItemUserOrderBinding) : RecyclerView.ViewHolder(binding.root) {
        // Metode untuk mengikat data ke tampilan item
        fun bind(order: AdminOrder) {
            binding.tvOrderId.text = "Order #${order.idOrder}" // Gunakan idOrder
            binding.tvOrderUser.text = "Pelanggan: ${order.username}" // Ini akan disembunyikan di layout user, tapi bisa diisi
            binding.tvOrderStatus.text = "Status: ${order.statusPesanan} | Pembayaran: ${order.statusPembayaran}"
            binding.tvOrderTotal.text = "Total: Rp ${String.format("%,.0f", order.totalHarga).replace(',', '.')}" // Format mata uang

            // Format tanggal jika diperlukan
            try {
                val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                val outputFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
                val date = inputFormat.parse(order.tanggalPesan)
                binding.tvOrderDate.text = date?.let { outputFormat.format(it) } ?: order.tanggalPesan
            } catch (e: Exception) {
                binding.tvOrderDate.text = order.tanggalPesan // Fallback jika format gagal
            }

            // Inflate item-item produk secara dinamis ke dalam llOrderItemsContainer
            binding.llOrderItemsContainer.removeAllViews() // Bersihkan view sebelumnya
            for (item in order.items) {
                val itemProductView = LayoutInflater.from(binding.root.context).inflate(R.layout.item_order_product_sub_layout, binding.llOrderItemsContainer, false)
                val tvProductName = itemProductView.findViewById<TextView>(R.id.tvOrderItemProductName)
                val tvProductQuantity = itemProductView.findViewById<TextView>(R.id.tvOrderItemProductQuantity)

                tvProductName.text = item.namaProduk
                tvProductQuantity.text = "${item.quantity}x @ Rp ${String.format("%,.0f", item.hargaSaatPesan).replace(',', '.')}"

                binding.llOrderItemsContainer.addView(itemProductView)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserOrderViewHolder {
        // Inflate layout item_user_order.xml
        val binding = ItemUserOrderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return UserOrderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UserOrderViewHolder, position: Int) {
        val order = orderList[position]
        holder.bind(order)
        holder.itemView.setOnClickListener { onItemClick(order) } // Set listener klik untuk item utama
    }

    override fun getItemCount(): Int = orderList.size

    // Metode untuk memperbarui data di adapter
    fun updateData(newOrderList: List<AdminOrder>) {
        orderList.clear()
        orderList.addAll(newOrderList)
        notifyDataSetChanged() // Beri tahu RecyclerView bahwa data telah berubah
    }
}