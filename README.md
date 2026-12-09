# TernakCatat

Aplikasi Android untuk pencatatan peternakan (UMKM): data ternak, pakan, produksi, dan penjualan, dengan login untuk peran Admin dan User. Dibangun dengan Kotlin, Jetpack Compose, dan Room Database.

## Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek TernakCatat berdasarkan riwayat git commit:

### 📅 Minggu 1 (5 Desember 2026)

- **Inisialisasi & Setup Proyek** (`9164f98`): Inisialisasi proyek Android TernakCatat, konfigurasi Gradle (Kotlin DSL, version catalog `libs.versions.toml`), compile/min SDK, dan `.gitignore`.
- **Fondasi Aplikasi** (`4e2986b`): `AndroidManifest.xml`, kelas Application `AplikasiTernak` sebagai container dependensi, `MainActivity`, tema dasar, serta aturan backup data.
- **Ikon & Logo Aplikasi** (`002159f`): Ikon launcher adaptif (logo Android bawaan) beserta versi lama untuk API < 26, dan logo sapi `logo_ternakcatat` yang dipakai di dalam aplikasi.
- **Tema & Desain UI** (`fbbd504`): Palet warna, tipografi, dan tema Material 3 untuk Jetpack Compose.
- **Sistem Navigasi** (`9775a14`): Peta navigasi antar halaman (`PetaNavigasi`, `DestinasiNavigasi`) dan rute untuk halaman tambah, detail, dan edit ternak.
- **Sistem Autentikasi** (`c143bf4`): Halaman Welcome (logo dan tombol berada tepat di tengah layar), Login dengan pilihan peran Admin/User, dan Daftar akun baru.
- **ViewModel** (`f4cc600`): ViewModel untuk beranda, tambah, detail, dan edit ternak, serta pakan, produksi, dan penjualan, dengan `PenyediaViewModel` sebagai factory.
- **Manajemen Data Ternak** (`0d330b4`): Halaman beranda dengan ringkasan dan daftar ternak real-time dari Room DB, serta halaman tambah, detail, dan edit data ternak (CRUD).
- **Pakan, Produksi, Penjualan & Akun** (`c88eb18`): Halaman pencatatan pakan, produksi, dan penjualan, halaman akun untuk ubah nama profil dan nama peternakan, serta unit test `TanggalUtilTest`.

### 📅 Minggu 2 (9 Desember 2026)

- **Edit Data Pakan, Produksi & Penjualan** (`30ec0b9`): Ketuk kartu di halaman pakan, produksi, atau penjualan untuk membuka form edit yang sudah terisi data lama. Tombol Hapus kini berada di dalam form tersebut (tetap dengan konfirmasi). Ditambahkan fungsi `update` pada DAO, repositori, dan ViewModel (`ubahPakan`, `ubahProduksi`, `ubahPenjualan`).
- **Laporan Keuangan Bulanan** (`305981c`): Halaman baru `HalamanLaporan` (khusus Admin, dibuka dari tombol "Lihat Laporan Keuangan" di Beranda) berisi total pemasukan, pengeluaran pembelian pakan, dan laba/rugi per bulan. Bulan bisa dipilih dengan tombol ‹ ›. Halaman ini juga menampilkan grafik tren 6 bulan terakhir serta rincian penjualan per item, pembelian pakan per jenis, dan hasil produksi per jenis.
- **Logika & ViewModel Laporan** (`00d4c5a`): `LaporanKeuangan.kt` (`BulanUtil`, `HitungLaporan`) dan `LaporanViewModel`, beserta rute `DestinasiLaporan` di peta navigasi.
- **Unit Test Laporan** (`00d4c5a`): `LaporanKeuanganTest` menguji pergeseran bulan, total, laba/rugi, pengelompokan rincian, dan tren 6 bulan.
