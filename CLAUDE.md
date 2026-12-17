# SehatKu

Aplikasi Android untuk booking konsultasi dokter, rekam medis pribadi, pengingat obat, dan saran makanan per penyakit. Projek kuliah Android Development, Politeknik Caltex Riau.

## Aturan kerja
- Jawab dalam bahasa Indonesia.
- Kode harus simpel dan mudah dijelaskan saat presentasi.
- Jangan menambah library atau arsitektur baru (ViewModel, Hilt, Room, Compose, dll.) kecuali diminta.
- Ubah hanya file yang berkaitan dengan permintaan. Jangan merapikan file lain tanpa diminta.
- Baca file aslinya dulu. Jangan menebak id view, nama field, atau nama kolom.
- Sebelum mengubah kode, sebutkan file yang akan diubah dan risiko error-nya.
- Jangan commit, push, atau menghapus file tanpa diminta.

## Stack
- Kotlin, XML, View Binding
- Retrofit + Gson, Glide
- Supabase (PostgreSQL + REST API)
- Package `com.example.project_juwan`, minSdk 27, compileSdk/targetSdk 37

## Alur aplikasi
Splash -> Tutorial (3 halaman) -> Login -> BaseActivity dengan 5 menu bawah: Home, Konsultasi, Rekam Medis, Makanan, Profil.

Hal yang memang disengaja, bukan bug:
- Splash selalu ke Tutorial lalu Login, walaupun user sudah login. Ini permintaan dosen.
- Login masih lokal, sesi disimpan di SharedPreferences `session` (`isLogin`, `email`).
- Tombol "Selesai" di dialog booking Home adalah simulasi dokter menyelesaikan konsultasi: PATCH booking, lalu POST obat contoh dari `Rekomendasi.kt`.
- Data dokter masih dummy.

## Struktur kode (`java/com/example/project_juwan/`)
- `Data/api`: ApiService, RetrofitClient
- `Data/model`: Booking, Obat, SaranMakanan
- `Home`: HomeFragment, BookingAdapter
- `Konsultasi`: KonsultasiFragment, DokterAdapter, Dokter
- `Rekam`: RekamFragment, RekamTabsAdapter, RekamListFragment, ObatFragment, RekamAdapter, ObatAdapter
- `Saran`: SaranMakananFragment, SaranAdapter
- `Profil`: ProfilFragment
- `Tutorial`: TutorialActivity, Tutorial1-3Fragment, TutorialFragmentAdapter (package root)
- Root: BaseActivity, SplashActivity, LoginActivity, DetailActivity, WebViewActivity, Rekomendasi.kt, BookingFormActivity (file di root, package Konsultasi)

Nama layout yang mudah tertukar:
- `fragment_riwayat` dipakai RekamListFragment
- `fragment_daftar` dipakai ObatFragment

Sisa lama yang tidak dipakai: AppDatabase, `Data/dao`, `Data/entity`, RiwayatAdapter, DaftarFragment, RiwayatFragment. Jangan dipakai untuk fitur baru, dan jangan dihapus tanpa diminta.

## Database Supabase (schema `mobile`)
- `booking`: id, create_at, nama_dokter, spesialis, keluhan, tanggal (yyyy-MM-dd), jam (HH:mm), status (Terjadwal/Selesai), diagnosa, langkah_pengobatan
- `obat`: id, create_at, booking_id, nama_obat, dosis, aturan_minum, durasi, status_konsumsi (text, jumlah konsumsi hari ini), tanggal_konsumsi (yyyy-MM-dd)
- `saran_makanan`: id, create_at, penyakit, nama_makanan, kategori (Dianjurkan/Hindari), keterangan

Nama kolom waktunya `create_at`, bukan `created_at`.

## Konvensi kode
- Fragment memakai `_binding` nullable dan mengosongkannya di `onDestroyView`. Cek `_binding` lagi setelah request selesai.
- Panggil Retrofit di `lifecycleScope.launch` dengan try/catch.
- Pesan error: Toast `Gagal: ${code}` untuk respons gagal, `Koneksi gagal` untuk exception.
- Header `Accept-Profile: mobile` untuk GET, `Content-Profile: mobile` untuk POST/PATCH/DELETE.
- Filter Supabase memakai `@Query` dengan nilai `eq.N`.
- Body request berupa `Map<String, String>`. Model memakai `@SerializedName` dan field nullable.
- BASE_URL diakhiri `/rest/v1/`. Hanya pakai publishable key, jangan pernah service role key.

## Desain
- Warna dari `colors.xml`: deep_teal (teks utama), soft_teal (teks sekunder), coral (aksen/tombol), warm_white (latar), white (kartu).
- Font Inter, kartu MaterialCardView dengan sudut 14-16dp.
- Menu bawah sudah 5 item (batas maksimum), jangan ditambah.
