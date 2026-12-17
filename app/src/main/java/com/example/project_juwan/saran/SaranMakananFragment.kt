package com.example.project_juwan.Saran

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.project_juwan.R
import com.example.project_juwan.data.api.RetrofitClient
import com.example.project_juwan.databinding.FragmentSaranMakananBinding
import kotlinx.coroutines.launch

class SaranMakananFragment : Fragment() {
    private var _binding: FragmentSaranMakananBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: SaranAdapter
    private var penyakitAktif = "Semua"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSaranMakananBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = SaranAdapter()
        binding.rvSaran.layoutManager = LinearLayoutManager(requireContext())
        binding.rvSaran.adapter = adapter

        // Ganti chip -> GET ulang dengan filter penyakit
        binding.chipGroupPenyakit.setOnCheckedStateChangeListener { _, checkedIds ->
            penyakitAktif = when (checkedIds.firstOrNull()) {
                R.id.chipDemam -> "Demam"
                R.id.chipBatuk -> "Batuk/Pilek"
                R.id.chipMaag -> "Maag"
                R.id.chipDiare -> "Diare"
                R.id.chipSakitKepala -> "Sakit Kepala"
                else -> "Semua"
            }
            muatSaran()
        }
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) muatSaran()
    }

    // GET saran_makanan (semua) atau saran_makanan?penyakit=eq.X
    private fun muatSaran() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val filter = if (penyakitAktif == "Semua") null else "eq.$penyakitAktif"
                val hasil = RetrofitClient.service.getSaranMakanan(
                    RetrofitClient.API_KEY,
                    penyakitFilter = filter
                )
                val bind = _binding ?: return@launch
                adapter.updateData(hasil)
                bind.tvKosong.visibility = if (hasil.isEmpty()) View.VISIBLE else View.GONE
            } catch (e: Exception) {
                if (_binding != null) {
                    Toast.makeText(requireContext(), "Gagal memuat saran makanan", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        binding.rvSaran.adapter = null
        _binding = null
        super.onDestroyView()
    }
}