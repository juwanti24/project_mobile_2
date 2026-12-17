package com.example.project_juwan.Rekam

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.project_juwan.R
import com.example.project_juwan.data.api.RetrofitClient
import com.example.project_juwan.databinding.FragmentRekamBinding
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.launch

class RekamFragment : Fragment() {
    private var _binding: FragmentRekamBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentRekamBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.viewPager.adapter = RekamTabsAdapter(this)

        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            when (position) {
                0 -> {
                    tab.text = "Rekam Medis"
                    tab.icon = ContextCompat.getDrawable(requireContext(), R.drawable.ic_description)
                }
                1 -> {
                    tab.text = "Obat"
                    tab.icon = ContextCompat.getDrawable(requireContext(), R.drawable.ic_medication)
                }
            }
        }.attach()
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) muatJumlah()
    }

    // Jumlah catatan medis (booking Selesai) dan badge jumlah obat, dari Supabase
    private fun muatJumlah() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val api = RetrofitClient.service
                val key = RetrofitClient.API_KEY

                val riwayat = api.getBooking(key, statusFilter = "eq.Selesai")
                val obat = api.getObat(key)

                val bind = _binding ?: return@launch
                bind.tvJumlah.text = "${riwayat.size} catatan medis"

                val badge = bind.tabLayout.getTabAt(1)?.getOrCreateBadge()
                badge?.isVisible = obat.isNotEmpty()
                badge?.number = obat.size
            } catch (e: Exception) {
                _binding?.tvJumlah?.text = "Gagal memuat data"
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
