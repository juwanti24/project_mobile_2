package com.example.project_juwan.data.api

import com.example.project_juwan.data.model.Booking
import com.example.project_juwan.data.model.Obat
import com.example.project_juwan.data.model.SaranMakanan
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {

    // ===== BOOKING =====
    @Headers("Accept-Profile: mobile")
    @GET("booking")
    suspend fun getBooking(
        @Header("apikey") apiKey: String,
        @Query("status") statusFilter: String? = null,   // contoh: "eq.Terjadwal"
        @Query("id") idFilter: String? = null,           // contoh: "eq.3"
        @Query("select") columns: String = "*",
        @Query("order") order: String = "id.desc"
    ): List<Booking>

    @Headers("Content-Profile: mobile")
    @POST("booking")
    suspend fun addBooking(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @PATCH("booking")
    suspend fun updateBooking(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @DELETE("booking")
    suspend fun deleteBooking(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String
    ): Response<Unit>

    // ===== OBAT =====
    @Headers("Accept-Profile: mobile")
    @GET("obat")
    suspend fun getObat(
        @Header("apikey") apiKey: String,
        @Query("booking_id") bookingFilter: String? = null,  // contoh: "eq.2"
        @Query("select") columns: String = "*",
        @Query("order") order: String = "id.asc"
    ): List<Obat>

    @Headers("Content-Profile: mobile")
    @POST("obat")
    suspend fun addObat(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    // P14: catat konsumsi obat (status_konsumsi, tanggal_konsumsi)
    @Headers("Content-Profile: mobile")
    @PATCH("obat")
    suspend fun updateObat(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,                       // contoh: "eq.5"
        @Body body: Map<String, String>
    ): Response<Unit>

    // ===== SARAN MAKANAN (P14) =====
    @Headers("Accept-Profile: mobile")
    @GET("saran_makanan")
    suspend fun getSaranMakanan(
        @Header("apikey") apiKey: String,
        @Query("penyakit") penyakitFilter: String? = null,   // contoh: "eq.Demam"
        @Query("select") columns: String = "*",
        @Query("order") order: String = "penyakit.asc,kategori.asc,id.asc"
    ): List<SaranMakanan>
}