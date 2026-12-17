package com.example.project_juwan.Rekam

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.project_juwan.data.model.Booking
import com.example.project_juwan.databinding.ItemRekamBinding

class RekamAdapter(
    private var list: List<Booking> = emptyList(),
    private val onClick: (Booking) -> Unit
) : RecyclerView.Adapter<RekamAdapter.VH>() {

    class VH(val b: ItemRekamBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemRekamBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val r = list[position]
        holder.b.tvTanggal.text = r.tanggalLengkap()
        holder.b.tvJudul.text = "Konsultasi ${r.spesialis ?: ""}".trim()
        holder.b.tvDokter.text = r.namaDokter
        holder.b.root.setOnClickListener { onClick(r) }
    }

    override fun getItemCount() = list.size

    fun updateData(newList: List<Booking>) {
        list = newList
        notifyDataSetChanged()
    }
}
