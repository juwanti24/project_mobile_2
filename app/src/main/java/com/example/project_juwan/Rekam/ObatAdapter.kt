package com.example.project_juwan.Rekam

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.project_juwan.data.model.Obat
import com.example.project_juwan.databinding.ItemObatBinding

class ObatAdapter(
    private val onKonsumsi: (Obat) -> Unit
) : RecyclerView.Adapter<ObatAdapter.VH>() {

    private var list: List<Obat> = emptyList()

    class VH(val b: ItemObatBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemObatBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val o = list[position]
        holder.b.tvNama.text = o.namaObat
        holder.b.tvDosis.text = "Dosis: ${o.dosis}"
        holder.b.tvJadwal.text = o.aturanMinum
        holder.b.tvCatatan.text = "Durasi: ${o.durasi}"

        // P14: progres konsumsi hari ini
        val hariIni = Obat.hariIni()
        val target = o.target()
        val sudah = o.jumlahHariIni(hariIni)
        val aktif = o.masihAktif(hariIni)

        holder.b.tvKonsumsi.text = if (aktif) {
            "Dikonsumsi hari ini: $sudah/$target"
        } else {
            "Masa konsumsi selesai"
        }

        val bisaDitandai = aktif && sudah < target
        holder.b.btnKonsumsi.isEnabled = bisaDitandai
        holder.b.btnKonsumsi.alpha = if (bisaDitandai) 1f else 0.5f
        holder.b.btnKonsumsi.text = if (aktif && sudah >= target) "Target hari ini tercapai" else "Tandai Dikonsumsi"
        holder.b.btnKonsumsi.setOnClickListener { onKonsumsi(o) }
    }

    override fun getItemCount() = list.size

    fun updateData(newList: List<Obat>) {
        list = newList
        notifyDataSetChanged()
    }
}