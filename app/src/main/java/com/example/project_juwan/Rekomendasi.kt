package com.example.project_juwan

// Logika sederhana (if-else): saran makanan + data medis contoh saat booking ditandai Selesai.
// Dipakai untuk simulasi input dokter pada demo aplikasi.

data class ObatResep(
    val nama: String,
    val dosis: String,
    val aturan: String,
    val durasi: String
)

object Rekomendasi {

    // ===== FITUR UNIK: saran makanan berdasarkan keluhan =====
    fun makanan(keluhan: String): String {
        val k = keluhan.lowercase()
        val saran = mutableListOf<String>()

        if (k.contains("demam")) {
            saran.add("Demam: sup hangat, bubur, buah kaya vitamin C. Perbanyak air putih.")
        }
        if (k.contains("batuk") || k.contains("pilek") || k.contains("flu")) {
            saran.add("Batuk/pilek: teh jahe hangat, sup ayam, madu. Hindari gorengan dan minuman dingin.")
        }
        if (k.contains("maag") || k.contains("lambung")) {
            saran.add("Maag: bubur, pisang, oatmeal. Hindari makanan pedas, asam, dan kopi.")
        }
        if (k.contains("diare")) {
            saran.add("Diare: nasi putih, pisang, oralit. Hindari susu dan makanan berminyak.")
        }
        if (k.contains("sakit kepala") || k.contains("pusing")) {
            saran.add("Sakit kepala: cukupi air putih, makan teratur, pisang atau kacang almond.")
        }

        return if (saran.isEmpty()) {
            "Konsumsi makanan bergizi seimbang, perbanyak sayur dan buah, serta istirahat cukup."
        } else {
            saran.joinToString("\n\n")
        }
    }

    // ===== Data medis contoh saat booking Selesai =====
    fun diagnosa(keluhan: String): String {
        val k = keluhan.lowercase()
        return if (k.contains("demam")) "Demam akibat infeksi virus ringan"
        else if (k.contains("batuk") || k.contains("pilek") || k.contains("flu")) "Infeksi saluran pernapasan atas ringan"
        else if (k.contains("maag") || k.contains("lambung")) "Gastritis ringan"
        else if (k.contains("diare")) "Gastroenteritis ringan"
        else if (k.contains("sakit kepala") || k.contains("pusing")) "Sakit kepala tegang"
        else "Kondisi umum, perlu observasi lebih lanjut"
    }

    fun langkah(keluhan: String): String {
        val k = keluhan.lowercase()
        return if (k.contains("demam")) "1. Istirahat yang cukup\n2. Perbanyak minum air putih\n3. Kompres hangat\n4. Minum obat sesuai jadwal\n5. Kontrol jika demam lebih dari 3 hari"
        else if (k.contains("batuk") || k.contains("pilek") || k.contains("flu")) "1. Istirahat yang cukup\n2. Minum air hangat\n3. Hindari debu dan asap rokok\n4. Minum obat sesuai jadwal\n5. Kontrol jika tidak membaik dalam 5 hari"
        else if (k.contains("maag") || k.contains("lambung")) "1. Makan teratur dalam porsi kecil\n2. Hindari pedas, asam, dan kopi\n3. Jangan langsung berbaring setelah makan\n4. Minum obat sesuai jadwal\n5. Kontrol jika nyeri berlanjut"
        else "1. Istirahat yang cukup\n2. Makan makanan bergizi\n3. Minum air putih minimal 2 liter per hari\n4. Minum obat sesuai jadwal\n5. Kontrol kembali jika keluhan belum membaik"
    }

    fun obat(keluhan: String): List<ObatResep> {
        val k = keluhan.lowercase()
        val daftar = mutableListOf<ObatResep>()

        if (k.contains("demam") || k.contains("sakit kepala") || k.contains("pusing")) {
            daftar.add(ObatResep("Paracetamol 500 mg", "1 tablet", "3x sehari, jika demam/nyeri", "3 hari"))
        }
        if (k.contains("batuk") || k.contains("pilek") || k.contains("flu")) {
            daftar.add(ObatResep("Obat batuk sirup", "1 sendok makan", "3x sehari sesudah makan", "5 hari"))
        }
        if (k.contains("maag") || k.contains("lambung")) {
            daftar.add(ObatResep("Antasida", "1 tablet kunyah", "3x sehari sesudah makan", "5 hari"))
        }
        if (k.contains("diare")) {
            daftar.add(ObatResep("Oralit", "1 sachet", "Diminum setiap selesai diare", "3 hari"))
        }
        daftar.add(ObatResep("Vitamin C", "1 tablet", "1x sehari, pagi hari", "7 hari"))
        return daftar
    }
}
