// BannerAdapter.kt
package com.example.lat2301010227.adapter // Sesuaikan dengan package Anda

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.lat2301010227.R // Sesuaikan dengan R class Anda
import com.example.lat2301010227.data.BannerItem // Sesuaikan dengan package BannerItem Anda

class BannerAdapter(private val bannerList: List<BannerItem>) :
    RecyclerView.Adapter<BannerAdapter.BannerViewHolder>() {

    inner class BannerViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageView: ImageView = itemView.findViewById(R.id.bannerImage)
        val titleView: TextView = itemView.findViewById(R.id.bannerTitle)
        val descriptionView: TextView = itemView.findViewById(R.id.bannerDescription)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BannerViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_banner, parent, false)
        return BannerViewHolder(view)
    }

    override fun onBindViewHolder(holder: BannerViewHolder, position: Int) {
        val banner = bannerList[position]
        holder.imageView.setImageResource(banner.imageResId)
        holder.titleView.text = banner.title
        holder.descriptionView.text = banner.description

        // Atur listener klik untuk setiap banner
        holder.itemView.setOnClickListener {
            banner.targetUrl?.let { url ->
                try {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    holder.itemView.context.startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(holder.itemView.context, "Tidak dapat membuka link: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            } ?: run {
                Toast.makeText(holder.itemView.context, "Banner: ${banner.title} diklik!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun getItemCount(): Int = bannerList.size
}