package com.example.project_juwan.data.model

import com.google.gson.annotations.SerializedName

data class SaranMakanan(
    val id: Long?,
    val penyakit: String?,
    @SerializedName("nama_makanan") val namaMakanan: String?,
    val kategori: String?,      // "Dianjurkan" atau "Hindari"
    val keterangan: String?
)