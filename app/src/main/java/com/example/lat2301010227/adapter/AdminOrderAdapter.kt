package com.example.lat2301010227.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.lat2301010227.R
import com.example.lat2301010227.ui.theme.AdminOrder
import com.example.lat2301010227.ui.theme.AdminOrderItem
import java.text.NumberFormat
import java.util.Locale
import android.util.TypedValue
import android.util.Log // Pastikan ini diimport

class AdminOrderAdapter(
    private var orderList: MutableList<AdminOrder>,
    private val onItemClick: (AdminOrder) -> Unit
) : RecyclerView.Adapter<AdminOrderAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvOrderId: TextView = itemView.findViewById(R.id.tvOrderId)
        val tvOrderDate: TextView = itemView.findViewById(R.id.tvOrderDate)
        val tvOrderUser: TextView = itemView.findViewById(R.id.tvOrderUser)
        val tvOrderStatus: TextView = itemView.findViewById(R.id.tvOrderStatus)
        val llOrderItemsContainer: LinearLayout = itemView.findViewById(R.id.llOrderItemsContainer)
        val tvOrderTotal: TextView = itemView.findViewById(R.id.tvOrderTotal)

        fun bind(order: AdminOrder) {
            // --- LOG DEBUG UNTUK MEMASTIKAN BINDING TERJADI ---
            Log.d("AdminOrderBind", "Binding order: #${order.idOrder} by ${order.username}. Total items: ${order.items.size}")
            // --- AKHIR LOG DEBUG ---

            tvOrderId.text = "Order #${order.idOrder}"
            tvOrderDate.text = order.tanggalPesan // Tanggal dan waktu pesanan
            tvOrderUser.text = "Pelanggan: ${order.username}"
            tvOrderStatus.text = "Status: ${order.statusPesanan} | Pembayaran: ${order.statusPembayaran}"

            val formatRupiah = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
            tvOrderTotal.text = "Total: ${formatRupiah.format(order.totalHarga)}"

            // Kosongkan container item sebelumnya
            llOrderItemsContainer.removeAllViews()

            // Tambahkan setiap item order ke dalam container secara dinamis
            order.items.forEach { item ->
                val itemTextView = TextView(itemView.context).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    text = "${item.quantity}x ${item.namaProduk} @ ${formatRupiah.format(item.hargaSaatPesan)}"

                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f) // Mengatur ukuran teks dalam SP

                    // Pastikan warna ini ada dan kontras (misal: R.color.black atau #000000)
                    setTextColor(itemView.context.resources.getColor(R.color.dark_gray_text))
                    setPadding(0, 2, 0, 2) // Padding vertikal kecil
                }
                llOrderItemsContainer.addView(itemTextView)
                Log.d("AdminOrderBind", "  Added item: ${item.namaProduk} x${item.quantity}") // Log untuk setiap item
            }

            itemView.setOnClickListener {
                onItemClick(order)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_admin_order, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = orderList.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(orderList[position])
    }

    // Metode untuk memperbarui data di adapter
    fun updateData(newList: MutableList<AdminOrder>) {
        orderList.clear()
        orderList.addAll(newList)
        notifyDataSetChanged()
    }
}