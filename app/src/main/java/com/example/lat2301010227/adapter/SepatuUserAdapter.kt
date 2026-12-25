package com.example.lat2301010227.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide // Jika menggunakan Glide
import com.example.lat2301010227.R // Pastikan ini benar
import com.example.lat2301010227.ui.theme.Sepatu // Pastikan ini benar

class SepatuUserAdapter(
    private var sepatuList: MutableList<Sepatu>,
    private val onItemClick: (Sepatu) -> Unit // Untuk menangani klik item
) : RecyclerView.Adapter<SepatuUserAdapter.SepatuViewHolder>() {

    class SepatuViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNamaProduk: TextView = itemView.findViewById(R.id.txtnamasepatu) // Ganti ID sesuai layout item Anda
        val tvHarga: TextView = itemView.findViewById(R.id.txtharga)           // Ganti ID sesuai layout item Anda
        val ivGambar: ImageView = itemView.findViewById(R.id.imgsepatu)       // Ganti ID sesuai layout item Anda
        // Tambahkan view lain sesuai layout item sepatu Anda
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SepatuViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_sepatu, parent, false) // Ganti item_sepatu_user
        return SepatuViewHolder(view)
    }

    override fun onBindViewHolder(holder: SepatuViewHolder, position: Int) {
        val sepatu = sepatuList[position]
        holder.tvNamaProduk.text = sepatu.nama_produk
        holder.tvHarga.text = "Rp ${sepatu.harga}" // Format harga
        // TODO: Pastikan URL gambar Anda benar
        // Asumsi: "http://localhost/api_sepatu/images/" adalah base URL untuk gambar Anda
        val imageUrl = "http://localhost/api_sepatu/images/${sepatu.gambar}"
        Glide.with(holder.itemView.context)
            .load(imageUrl)
            .placeholder(R.drawable.image_foto) // Ganti dengan placeholder Anda
            .error(R.drawable.placeholder_image) // Ganti dengan error image Anda
            .into(holder.ivGambar)

        holder.itemView.setOnClickListener {
            onItemClick(sepatu)
        }
    }

    override fun getItemCount(): Int = sepatuList.size

    fun updateData(newList: MutableList<Sepatu>) {
        sepatuList.clear()
        sepatuList.addAll(newList)
        notifyDataSetChanged()
    }
}