package com.example.project_juwan.Rekam

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.project_juwan.data.api.RetrofitClient
import com.example.project_juwan.data.model.Obat
import com.example.project_juwan.databinding.FragmentDaftarBinding
import kotlinx.coroutines.launch

class ObatFragment : Fragment() {
    private var _binding: FragmentDaftarBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: ObatAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDaftarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = ObatAdapter { obat -> tandaiKonsumsi(obat) }
        binding.rvList.layoutManager = LinearLayoutManager(requireContext())
        binding.rvList.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) muatObat()
    }

    // GET obat
    private fun muatObat() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val hasil = RetrofitClient.service.getObat(RetrofitClient.API_KEY)
                if (_binding == null) return@launch
                adapter.updateData(hasil)
            } catch (e: Exception) {
                if (_binding != null) {
                    Toast.makeText(requireContext(), "Gagal memuat obat", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // P14: PATCH obat?id=eq.N -> status_konsumsi + 1, tanggal_konsumsi = hari ini
    private fun tandaiKonsumsi(obat: Obat) {
        val hariIni = Obat.hariIni()
        val jumlahBaru = obat.jumlahHariIni(hariIni) + 1

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val res = RetrofitClient.service.updateObat(
                    RetrofitClient.API_KEY,
                    "eq.${obat.id}",
                    mapOf(
                        "status_konsumsi" to jumlahBaru.toString(),
                        "tanggal_konsumsi" to hariIni
                    )
                )
                if (_binding == null) return@launch

                if (res.isSuccessful) {
                    Toast.makeText(
                        requireContext(),
                        "${obat.namaObat} dicatat ($jumlahBaru/${obat.target()})",
                        Toast.LENGTH_SHORT
                    ).show()
                    muatObat()
                } else {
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
        binding.rvList.adapter = null
        _binding = null
        super.onDestroyView()
    }
}