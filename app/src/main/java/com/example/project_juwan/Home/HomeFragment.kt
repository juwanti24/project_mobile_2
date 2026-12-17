package com.example.project_juwan.Home

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.project_juwan.R
import com.example.project_juwan.Rekomendasi
import com.example.project_juwan.WebViewActivity
import com.example.project_juwan.data.api.RetrofitClient
import com.example.project_juwan.data.model.Booking
import com.example.project_juwan.data.model.Obat
import com.example.project_juwan.databinding.FragmentHomeBinding
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: BookingAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val prefs = requireActivity().getSharedPreferences("session", Context.MODE_PRIVATE)
        val bottomNav = requireActivity().findViewById<BottomNavigationView>(R.id.bottom_nav_view)

        val email = prefs.getString("email", "") ?: ""
        binding.tvNama.text = "Hallo, ${email.substringBefore("@")}"

        // Daftar semua booking
        adapter = BookingAdapter(emptyList()) { booking -> tampilDetail(booking) }
        binding.rvBooking.layoutManager = LinearLayoutManager(requireContext())
        binding.rvBooking.adapter = adapter

        binding.btnKonsultasi.setOnClickListener {
            bottomNav.selectedItemId = R.id.nav_konsultasi
        }
        binding.btnRekam.setOnClickListener {
            bottomNav.selectedItemId = R.id.nav_rekam
        }
        binding.btnProfil.setOnClickListener {
            bottomNav.selectedItemId = R.id.nav_profil
        }
        binding.btnArtikel.setOnClickListener {
            startActivity(Intent(requireContext(), WebViewActivity::class.java))
        }
    }

    // Dimuat ulang setiap kembali ke Home
    override fun onResume() {
        super.onResume()
        if (_binding != null) {
            muatBooking()
            muatPengingat()
        }
    }

    // P14: GET obat, tampilkan yang masih dalam masa konsumsi + progres hari ini
    private fun muatPengingat() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val semuaObat = RetrofitClient.service.getObat(RetrofitClient.API_KEY)
                val bind = _binding ?: return@launch

                val hariIni = Obat.hariIni()
                val aktif = semuaObat.filter { it.masihAktif(hariIni) }

                bind.tvPengingat.text = if (aktif.isEmpty()) {
                    "Tidak ada obat yang perlu dikonsumsi"
                } else {
                    val baris = aktif.take(3).map {
                        "${it.namaObat} (${it.jumlahHariIni(hariIni)}/${it.target()})"
                    }
                    val sisa = aktif.size - 3
                    if (sisa > 0) (baris + "+$sisa obat lainnya").joinToString("\n")
                    else baris.joinToString("\n")
                }
            } catch (e: Exception) {
                _binding?.tvPengingat?.text = "Gagal memuat pengingat obat"
            }
        }
    }

    private fun muatBooking() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                // GET booking yang berstatus Terjadwal, urut dari tanggal terdekat
                val semua = RetrofitClient.service.getBooking(
                    RetrofitClient.API_KEY,
                    statusFilter = "eq.Terjadwal",
                    order = "tanggal.asc,jam.asc"
                )
                val bind = _binding ?: return@launch

                adapter.updateData(semua)
                bind.tvBookingKosong.visibility = if (semua.isEmpty()) View.VISIBLE else View.GONE

                val terdekat = semua.firstOrNull()
                if (terdekat == null) {
                    bind.tvTanggalBadge.text = "-"
                    bind.tvDokterNext.text = "Belum ada booking"
                    bind.tvJamNext.text = "Pilih dokter di menu Konsultasi"
                    bind.cardKonsultasiNext.setOnClickListener(null)
                    bind.cardKonsultasiNext.isClickable = false
                    return@launch
                }

                val tanggal = runCatching {
                    SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(terdekat.tanggal ?: "")
                }.getOrNull()
                val localeId = Locale("id", "ID")
                if (tanggal != null) {
                    val bulan = SimpleDateFormat("MMM", localeId).format(tanggal).uppercase()
                    val tgl = SimpleDateFormat("dd", localeId).format(tanggal)
                    val hari = SimpleDateFormat("EEEE", localeId).format(tanggal)
                    bind.tvTanggalBadge.text = "$bulan\n$tgl"
                    bind.tvJamNext.text = "$hari, ${terdekat.jam}"
                }
                bind.tvDokterNext.text = terdekat.namaDokter

                // Klik kartu terdekat -> detail booking
                bind.cardKonsultasiNext.setOnClickListener { tampilDetail(terdekat) }
            } catch (e: Exception) {
                if (_binding != null) {
                    Toast.makeText(requireContext(), "Gagal memuat booking", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun tampilDetail(booking: Booking) {
        val pesan = "Spesialis: ${booking.spesialis ?: "-"}\n" +
                "Keluhan: ${booking.keluhan ?: "-"}\n" +
                "Tanggal: ${booking.tanggalLengkap()}\n" +
                "Jam: ${booking.jam ?: "-"}\n" +
                "Status: ${booking.status ?: "-"}"

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(booking.namaDokter ?: "Booking")
            .setMessage(pesan)
            .setPositiveButton("Selesai") { _, _ -> tandaiSelesai(booking) }
            .setNeutralButton("Batalkan Booking") { _, _ -> konfirmasiBatal(booking) }
            .setNegativeButton("Tutup", null)
            .show()
    }

    private fun konfirmasiBatal(booking: Booking) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Batalkan Booking")
            .setMessage("Yakin ingin membatalkan konsultasi dengan ${booking.namaDokter}?")
            .setPositiveButton("Ya") { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        // DELETE booking?id=eq.N
                        val res = RetrofitClient.service.deleteBooking(
                            RetrofitClient.API_KEY, "eq.${booking.id}"
                        )
                        if (res.isSuccessful) muatBooking()
                        else if (_binding != null) Toast.makeText(
                            requireContext(), "Gagal: ${res.code()}", Toast.LENGTH_SHORT
                        ).show()
                    } catch (e: Exception) {
                        if (_binding != null) Toast.makeText(
                            requireContext(), "Koneksi gagal", Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun tandaiSelesai(booking: Booking) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val keluhan = booking.keluhan ?: ""
                val api = RetrofitClient.service
                val key = RetrofitClient.API_KEY

                // PATCH: status jadi Selesai + diagnosa dan langkah pengobatan contoh
                val res = api.updateBooking(
                    key, "eq.${booking.id}",
                    mapOf(
                        "status" to "Selesai",
                        "diagnosa" to Rekomendasi.diagnosa(keluhan),
                        "langkah_pengobatan" to Rekomendasi.langkah(keluhan)
                    )
                )

                if (res.isSuccessful) {
                    // POST: obat yang harus dikonsumsi
                    for (o in Rekomendasi.obat(keluhan)) {
                        api.addObat(
                            key,
                            mapOf(
                                "booking_id" to booking.id.toString(),
                                "nama_obat" to o.nama,
                                "dosis" to o.dosis,
                                "aturan_minum" to o.aturan,
                                "durasi" to o.durasi
                            )
                        )
                    }
                    if (_binding != null) {
                        Toast.makeText(
                            requireContext(),
                            "Booking selesai dan masuk ke Rekam Medis",
                            Toast.LENGTH_SHORT
                        ).show()
                        muatBooking()
                        muatPengingat()
                    }
                } else if (_binding != null) {
                    Toast.makeText(requireContext(), "Gagal: ${res.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                if (_binding != null) {
                    Toast.makeText(requireContext(), "Koneksi gagal", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}