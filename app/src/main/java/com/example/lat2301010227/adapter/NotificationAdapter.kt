package com.example.lat2301010227.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.lat2301010227.R // Pastikan R diimport untuk mengakses resources
import com.example.lat2301010227.ui.theme.Notification
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.content.Context
import androidx.core.content.ContextCompat

class NotificationAdapter(
    private var notificationList: MutableList<Notification>,
    private val onItemClick: (Notification) -> Unit
) : RecyclerView.Adapter<NotificationAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgNotificationIcon: ImageView = itemView.findViewById(R.id.imgNotificationIcon)
        val tvNotificationTitle: TextView = itemView.findViewById(R.id.tvNotificationTitle)
        val tvNotificationMessage: TextView = itemView.findViewById(R.id.tvNotificationMessage)
        val tvNotificationTime: TextView = itemView.findViewById(R.id.tvNotificationTime)
        val viewUnreadIndicator: View = itemView.findViewById(R.id.viewUnreadIndicator)

        fun bind(notification: Notification, context: Context) {
            tvNotificationTitle.text = notification.title
            tvNotificationMessage.text = notification.message

            // Format timestamp menjadi waktu yang mudah dibaca
            val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
            tvNotificationTime.text = dateFormat.format(Date(notification.timestamp))

            // Atur ikon berdasarkan tipe notifikasi
            when (notification.type) {
                "order_update" -> imgNotificationIcon.setImageResource(R.drawable.file) // Menggunakan ikon history/tas, atau bisa ic_file_icon jika ada
                "promotion" -> imgNotificationIcon.setImageResource(R.drawable.discount) // Menggunakan ic_discount
                "account" -> imgNotificationIcon.setImageResource(R.drawable.settings) // Menggunakan ic_settings
                else -> imgNotificationIcon.setImageResource(R.drawable.white_notification_bell_icon_transparent_background_removebg_preview) // Ganti dengan nama drawable ikon bel default Anda
            }
            imgNotificationIcon.setColorFilter(ContextCompat.getColor(context, R.color.primary))

            // Tampilkan/sembunyikan indikator "belum dibaca"
            viewUnreadIndicator.visibility = if (notification.isRead) View.GONE else View.VISIBLE

            itemView.setOnClickListener {
                // Tandai notifikasi sebagai sudah dibaca saat diklik
                notification.isRead = true
                viewUnreadIndicator.visibility = View.GONE
                onItemClick(notification)
                notifyItemChanged(adapterPosition) // <--- PERBAIKAN DI SINI: Kembali menggunakan adapterPosition
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_notification, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = notificationList.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(notificationList[position], holder.itemView.context)
    }

    fun updateData(newList: List<Notification>) {
        notificationList.clear()
        notificationList.addAll(newList)
        notifyDataSetChanged()
    }
}