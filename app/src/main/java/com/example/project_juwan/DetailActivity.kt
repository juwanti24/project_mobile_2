package com.example.project_juwan

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.project_juwan.data.api.RetrofitClient
import com.example.project_juwan.databinding.ActivityDetailBinding
import kotlinx.coroutines.launch

class DetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Wajib login
        val prefs = getSharedPreferences("session", MODE_PRIVATE)
        if (!prefs.getBoolean("isLogin", false)) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        enableEdgeToEdge()
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Detail Rekam Medis"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Dari daftar Rekam Medis cukup kirim id booking: intent.putExtra("id", booking.id)
        val id = intent.getLongExtra("id", 0)
        muatDetail(id)

        binding.BtnKembali.setOnClickListener { finish() }
    }

    private fun muatDetail(id: Long) {
        lifecycleScope.launch {
            try {
                val api = RetrofitClient.service
                val key = RetrofitClient.API_KEY

                // GET booking?id=eq.N
                val booking = api.getBooking(key, idFilter = "eq.$id").firstOrNull()
                if (booking == null) {
                    Toast.makeText(this@DetailActivity, "Data tidak ditemukan", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                val keluhan = booking.keluhan ?: ""
                binding.tvJudul.text = "Konsultasi ${booking.spesialis ?: ""}".trim()
                binding.tvTanggal.text = booking.tanggalLengkap()
                binding.tvDokter.text = booking.namaDokter ?: "-"
                binding.tvDiagnosa.text = booking.diagnosa ?: "-"
                binding.tvCatatan.text = keluhan.ifBlank { "-" }
                binding.tvLangkah.text = booking.langkahPengobatan ?: "-"

                // Fitur unik: saran makanan berdasarkan keluhan (if-else)
                binding.tvSaranMakanan.text = Rekomendasi.makanan(keluhan)

                // GET obat?booking_id=eq.N
                val obat = api.getObat(key, "eq.$id")
                binding.tvObat.text = if (obat.isEmpty()) {
                    "Tidak ada obat"
                } else {
                    obat.joinToString("\n\n") {
                        "${it.namaObat}\n${it.dosis}, ${it.aturanMinum} (${it.durasi})"
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(this@DetailActivity, "Gagal memuat detail", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
