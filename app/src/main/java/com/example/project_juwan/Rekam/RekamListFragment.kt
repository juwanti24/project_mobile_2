package com.example.project_juwan.Rekam

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.project_juwan.DetailActivity
import com.example.project_juwan.data.api.RetrofitClient
import com.example.project_juwan.data.model.Booking
import com.example.project_juwan.databinding.FragmentRiwayatBinding
import kotlinx.coroutines.launch

class RekamListFragment : Fragment() {
    private var _binding: FragmentRiwayatBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: RekamAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRiwayatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = RekamAdapter(emptyList()) { booking -> bukaDetail(booking) }
        binding.rvRiwayat.layoutManager = LinearLayoutManager(requireContext())
        binding.rvRiwayat.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) muatRiwayat()
    }

    // GET booking?status=eq.Selesai
    private fun muatRiwayat() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val hasil = RetrofitClient.service.getBooking(
                    RetrofitClient.API_KEY,
                    statusFilter = "eq.Selesai",
                    order = "tanggal.desc,jam.desc"
                )
                val bind = _binding ?: return@launch
                adapter.updateData(hasil)
                bind.tvKosong.visibility = if (hasil.isEmpty()) View.VISIBLE else View.GONE
            } catch (e: Exception) {
                if (_binding != null) {
                    Toast.makeText(requireContext(), "Gagal memuat rekam medis", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // DetailActivity cukup menerima id, datanya diambil sendiri dari Supabase
    private fun bukaDetail(booking: Booking) {
        val intent = Intent(requireContext(), DetailActivity::class.java)
        intent.putExtra("id", booking.id)
        startActivity(intent)
    }

    override fun onDestroyView() {
        binding.rvRiwayat.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
