package com.example.lat2301010227.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.lat2301010227.R
import com.example.lat2301010227.databinding.Latihan10Binding
import com.example.lat2301010227.ui.theme.Sepatu

class SepatuAdapterCRUD(
    private var listSepatu: MutableList<Sepatu>,
    private val listener: OnItemActionListener
) : RecyclerView.Adapter<SepatuAdapterCRUD.SepatuViewHolder>() {

    interface OnItemActionListener {
        fun onEdit(sepatu: Sepatu)
        fun onDelete(sepatu: Sepatu)
    }

    inner class SepatuViewHolder(val binding: Latihan10Binding) :
        RecyclerView.ViewHolder(binding.root), View.OnLongClickListener {

        init {
            binding.root.setOnLongClickListener(this)
        }

        fun bind(item: Sepatu) {
            binding.txtnamasepatu.text = item.nama_produk
            binding.txtharga.text = "Rp ${item.harga}"
            binding.txtdeskripsi.text = item.deskripsi

            val imageUrl = "http://10.0.2.2/api_sepatu/images/${item.gambar}"
            Glide.with(binding.root.context)
                .load(imageUrl)
                .placeholder(android.R.drawable.ic_menu_report_image)
                .into(binding.imgsepatu)

            // Pasang listener ke btnMenu
            binding.btnMenu.setOnClickListener {
                showPopup(it, item) // gunakan item, bukan sepatu (yang tidak dideklarasikan)
            }
        }

        override fun onLongClick(v: View?): Boolean {
            val position = adapterPosition
            if (position != RecyclerView.NO_POSITION) {
                showPopup(v, listSepatu[position])
            }
            return true
        }

        private fun showPopup(view: View?, sepatu: Sepatu) {
            val popup = PopupMenu(view?.context, view)
            popup.menuInflater.inflate(R.menu.menu_sepatu_crud, popup.menu)
            popup.setOnMenuItemClickListener {
                when (it.itemId) {
                    R.id.menu_edit -> {
                        listener.onEdit(sepatu)
                        true
                    }
                    R.id.menu_delete -> {
                        listener.onDelete(sepatu)
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SepatuViewHolder {
        val binding = Latihan10Binding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SepatuViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SepatuViewHolder, position: Int) {
        holder.bind(listSepatu[position])
        // Tidak perlu lagi showPopup di sini, sudah ditangani di dalam bind()
    }

    override fun getItemCount(): Int = listSepatu.size

    fun updateData(newList: List<Sepatu>) {
        listSepatu.clear()
        listSepatu.addAll(newList)
        notifyDataSetChanged()
    }
}
