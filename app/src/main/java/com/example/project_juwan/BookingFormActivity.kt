package com.example.project_juwan.Konsultasi

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.project_juwan.data.api.RetrofitClient
import com.example.project_juwan.databinding.ActivityBookingFormBinding
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

class BookingFormActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_NAMA = "extra_nama"
        const val EXTRA_SPESIALIS = "extra_spesialis"
    }

    private lateinit var binding: ActivityBookingFormBinding
    private var tanggalDipilih = ""   // format yyyy-MM-dd
    private var jamDipilih = ""       // format HH:mm

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityBookingFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Form Booking"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val namaDokter = intent.getStringExtra(EXTRA_NAMA) ?: ""
        val spesialis = intent.getStringExtra(EXTRA_SPESIALIS) ?: ""
        binding.etDokter.setText("$namaDokter ($spesialis)")

        // Pilih tanggal
        binding.etTanggal.setOnClickListener {
            val c = Calendar.getInstance()
            val dialog = DatePickerDialog(this, { _, y, m, d ->
                tanggalDipilih = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)
                binding.etTanggal.setText(tanggalDipilih)
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH))
            dialog.datePicker.minDate = System.currentTimeMillis() - 1000
            dialog.show()
        }

        // Pilih jam
        binding.etJam.setOnClickListener {
            val c = Calendar.getInstance()
            TimePickerDialog(this, { _, h, min ->
                jamDipilih = String.format(Locale.US, "%02d:%02d", h, min)
                binding.etJam.setText(jamDipilih)
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show()
        }

        // Simpan -> POST ke Supabase
        binding.btnSimpanBooking.setOnClickListener {
            val keluhan = binding.etKeluhan.text.toString().trim()
            if (keluhan.isBlank() || tanggalDipilih.isBlank() || jamDipilih.isBlank()) {
                Toast.makeText(this, "Lengkapi keluhan, tanggal, dan jam", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val data = mapOf(
                "nama_dokter" to namaDokter,
                "spesialis" to spesialis,
                "keluhan" to keluhan,
                "tanggal" to tanggalDipilih,
                "jam" to jamDipilih,
                "status" to "Terjadwal"
            )

            binding.btnSimpanBooking.isEnabled = false
            lifecycleScope.launch {
                try {
                    val res = RetrofitClient.service.addBooking(RetrofitClient.API_KEY, data)
                    if (res.isSuccessful) {
                        Toast.makeText(this@BookingFormActivity, "Booking berhasil disimpan", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this@BookingFormActivity, "Gagal: ${res.code()}", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@BookingFormActivity, "Koneksi gagal", Toast.LENGTH_SHORT).show()
                }
                binding.btnSimpanBooking.isEnabled = true
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
