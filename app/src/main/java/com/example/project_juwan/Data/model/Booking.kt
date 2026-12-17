package com.example.project_juwan.data.model

import com.google.gson.annotations.SerializedName
import java.text.SimpleDateFormat
import java.util.Locale

// Pengganti BookingEntity (Room). Nama properti dibuat sama supaya BookingAdapter tinggal ganti tipe.
data class Booking(
    val id: Long,
    @SerializedName("nama_dokter") val namaDokter: String?,
    val spesialis: String?,
    val keluhan: String?,
    val tanggal: String?,          // format yyyy-MM-dd
    val jam: String?,              // format HH:mm
    val status: String?,           // "Terjadwal" atau "Selesai"
    val diagnosa: String?,
    @SerializedName("langkah_pengobatan") val langkahPengobatan: String?
) {
    fun tanggalLengkap(): String {
        return try {
            val d = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(tanggal ?: "")
            if (d != null) SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("id", "ID")).format(d)
            else tanggal ?: "-"
        } catch (e: Exception) {
            tanggal ?: "-"
        }
    }
}
