package com.example.project_juwan.Saran

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.project_juwan.R
import com.example.project_juwan.data.model.SaranMakanan
import com.example.project_juwan.databinding.ItemSaranMakananBinding
class SaranAdapter : RecyclerView.Adapter<SaranAdapter.VH>() {

    private var list: List<SaranMakanan> = emptyList()

    class VH(val b: ItemSaranMakananBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemSaranMakananBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val s = list[position]
        val context = holder.itemView.context

        holder.b.tvNama.text = s.namaMakanan
        holder.b.tvPenyakit.text = s.penyakit
        holder.b.tvKeterangan.text = s.keterangan
        holder.b.tvKategori.text = s.kategori

        // Dianjurkan = teal, Hindari = coral
        if (s.kategori == "Dianjurkan") {
            holder.b.cardKategori.setCardBackgroundColor(ContextCompat.getColor(context, R.color.mint_teal))
            holder.b.tvKategori.setTextColor(ContextCompat.getColor(context, R.color.deep_teal))
        } else {
            holder.b.cardKategori.setCardBackgroundColor(ContextCompat.getColor(context, R.color.coral_light))
            holder.b.tvKategori.setTextColor(ContextCompat.getColor(context, R.color.coral))
        }
    }

    override fun getItemCount() = list.size

    fun updateData(newList: List<SaranMakanan>) {
        list = newList
        notifyDataSetChanged()
    }
}