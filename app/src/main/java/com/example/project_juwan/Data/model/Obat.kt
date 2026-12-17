package com.example.project_juwan.data.model

import com.google.gson.annotations.SerializedName
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class Obat(
    val id: Long,
    @SerializedName("create_at") val createAt: String?,
    @SerializedName("booking_id") val bookingId: Long?,
    @SerializedName("nama_obat") val namaObat: String?,
    val dosis: String?,
    @SerializedName("aturan_minum") val aturanMinum: String?,
    val durasi: String?,
    @SerializedName("status_konsumsi") val statusKonsumsi: String?,     // jumlah konsumsi hari ini, contoh "1"
    @SerializedName("tanggal_konsumsi") val tanggalKonsumsi: String?    // format yyyy-MM-dd
) {
    // Target per hari dari aturan_minum: "3x sehari" -> 3. Tidak ada angka -> 1
    fun target(): Int {
        val angka = Regex("(\\d+)\\s*x", RegexOption.IGNORE_CASE).find(aturanMinum ?: "")
        return angka?.groupValues?.get(1)?.toIntOrNull() ?: 1
    }

    // Kalau tanggal_konsumsi bukan hari ini, hitungan dianggap 0 (reset harian otomatis)
    fun jumlahHariIni(hariIni: String): Int {
        return if (tanggalKonsumsi == hariIni) statusKonsumsi?.toIntOrNull() ?: 0 else 0
    }

    // Obat aktif = tanggal dibuat + durasi (contoh "3 hari") belum lewat
    fun masihAktif(hariIni: String): Boolean {
        val mulai = createAt?.take(10) ?: return false
        val lamaHari = Regex("\\d+").find(durasi ?: "")?.value?.toIntOrNull() ?: 1
        return try {
            val format = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val tMulai = format.parse(mulai) ?: return false
            val tHariIni = format.parse(hariIni) ?: return false
            val selisihHari = (tHariIni.time - tMulai.time) / (24 * 60 * 60 * 1000)
            selisihHari in 0 until lamaHari
        } catch (e: Exception) {
            false
        }
    }

    companion object {
        fun hariIni(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
}