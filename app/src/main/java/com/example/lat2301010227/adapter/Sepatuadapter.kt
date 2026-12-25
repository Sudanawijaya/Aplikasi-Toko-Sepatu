package com.example.lat2301010227.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.lat2301010227.databinding.Latihan10Binding
import com.example.lat2301010227.ui.theme.Sepatu
import android.content.Intent
import com.example.lat2301010227.EditSepatuActivity


class SepatuAdapter(private var listSepatu: List<Sepatu>) :
    RecyclerView.Adapter<SepatuAdapter.SepatuViewHolder>() {

    private var filteredList = listSepatu.toMutableList()

    inner class SepatuViewHolder(val binding: Latihan10Binding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(sepatu: Sepatu) {
            binding.txtnamasepatu.text = sepatu.nama_produk
            binding.txtharga.text = "Rp${sepatu.harga}"
            binding.txtdeskripsi.text = sepatu.deskripsi

            val imageUrl = "http://10.0.2.2/api_sepatu/images/${sepatu.gambar}"
            Glide.with(binding.root.context)
                .load(imageUrl)
                .placeholder(android.R.drawable.ic_menu_report_image)
                .into(binding.imgsepatu)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SepatuViewHolder {
        val binding = Latihan10Binding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SepatuViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SepatuViewHolder, position: Int) {
        val sepatu = filteredList[position]
        holder.bind(filteredList[position])
        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, EditSepatuActivity::class.java)
            intent.putExtra("data_sepatu", sepatu)
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = filteredList.size

    fun filter(query: String) {
        filteredList = if (query.isEmpty()) {
            listSepatu.toMutableList()
        } else {
            listSepatu.filter {
                it.nama_produk.contains(query, ignoreCase = true)
            }.toMutableList()
        }
        notifyDataSetChanged()
    }
}

