package com.example.project_juwan.Profil

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.project_juwan.LoginActivity
import com.example.project_juwan.databinding.DialogDataDiriBinding
import com.example.project_juwan.databinding.DialogKontakDaruratBinding
import com.example.project_juwan.databinding.FragmentProfilBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ProfilFragment : Fragment() {
    private var _binding: FragmentProfilBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentProfilBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val prefs = requireActivity().getSharedPreferences("session", Context.MODE_PRIVATE)
        binding.tvEmail.text = prefs.getString("email", "")

        binding.menuDataDiri.setOnClickListener { bukaDataDiri() }
        binding.menuKontak.setOnClickListener { bukaKontakDarurat() }

        binding.btnLogout.setOnClickListener {
            MaterialAlertDialogBuilder(requireActivity())
                .setTitle("Konfirmasi")
                .setMessage("Logout?")
                .setPositiveButton("Ya") { _, _ ->
                    prefs.edit().clear().apply()
                    val intent = Intent(requireContext(), LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    // Popup data diri (isi statis dari dialog_data_diri.xml)
    private fun bukaDataDiri() {
        val d = DialogDataDiriBinding.inflate(layoutInflater)
        MaterialAlertDialogBuilder(requireActivity())
            .setTitle("Data Diri")
            .setView(d.root)
            .setPositiveButton("Tutup", null)
            .show()
    }

    // Popup kontak darurat (isi statis dari dialog_kontak_darurat.xml)
    private fun bukaKontakDarurat() {
        val d = DialogKontakDaruratBinding.inflate(layoutInflater)
        MaterialAlertDialogBuilder(requireActivity())
            .setTitle("Kontak Darurat")
            .setView(d.root)
            .setPositiveButton("Tutup", null)
            .setNeutralButton("Telepon 119") { _, _ -> telepon("119") }
            .show()
    }

    // Membuka aplikasi telepon dengan nomor terisi (tidak langsung menelepon,
    // jadi tidak perlu izin CALL_PHONE)
    private fun telepon(nomor: String) {
        try {
            startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$nomor")))
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Aplikasi telepon tidak ditemukan", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
