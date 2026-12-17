# SoundVault (Mobile Android)

Repositori aplikasi mobile **SoundVault** berbasis Android Jetpack Compose (MVVM + Retrofit).

- **Repositori Backend API:** [0220_API_SoundVault](https://github.com/Dioscuri222/0220_API_SoundVault)
- **Navigasi:** [SRS Revision History](#-srs-revision-history) | [Progress Mingguan (Weekly Progress)](#progress-mingguan-weekly-progress)

---

## 📄 SRS Revision History

Riwayat revisi dokumen **System Requirement Specification (SRS)** proyek SoundVault:

| Date | Version | Description | Author(s) |
|---|---|---|---|
| 13/11/2026 | 0.1 | Draft Version Inisialisasi Dokumen SRS | Fasya Tri Nugroho |
| 14/11/2026 | 0.2 | Penambahan Bab 2 (Overall Description), Entity Relationship Diagram (ERD), dan Relasi Antar Tabel (RAT) | Fasya Tri Nugroho |
| 15/11/2026 | 0.3 | Penambahan Use Case Diagram, tabel deskripsi Use Case, dan Flow Diagram untuk setiap modul fitur utama pada Bab 3 | Fasya Tri Nugroho |
| 16/11/2026 | 0.4 | Penyesuaian urutan penomoran Bab 3 serta penambahan spesifikasi lengkap Subbab 3.2 (Autentikasi & Manajemen Sesi), Flow Diagram, dan 4 Activity Diagram 3 Swimlane | Fasya Tri Nugroho |
| 17/11/2026 | 0.5 | Penambahan spesifikasi lengkap Subbab 3.3 (Manajemen Katalog Merek Audio / AudioBrand), Flow Diagram, dan 4 Activity Diagram 3 Swimlane | Fasya Tri Nugroho |
| 18/11/2026 | 0.6 | Penambahan spesifikasi lengkap Subbab 3.4 (Manajemen Listing Audio & Pencarian Multi-Filter / ListingItem), Flow Diagram, dan 4 Activity Diagram 3 Swimlane | Fasya Tri Nugroho |
| 19/11/2026 | 0.7 | Penambahan spesifikasi lengkap Subbab 3.5 (Sistem Penawaran & Negosiasi Harga / TransactionOffer), Flow Diagram, dan 4 Activity Diagram 3 Swimlane | Fasya Tri Nugroho |
| 20/11/2026 | 0.8 | Penambahan spesifikasi lengkap Subbab 3.6 (Manajemen Wishlist & Ekspor Kwitansi Lokal), Flow Diagram, dan 4 Activity Diagram 3 Swimlane | Fasya Tri Nugroho |
| 21/11/2026 | 0.9 | Penambahan spesifikasi lengkap Bab 4 (External Interface Requirements: User, Hardware, Software, dan Communications Interfaces) | Fasya Tri Nugroho |
| 22/11/2026 | 1.0 | Penambahan Bab 5 (Other Nonfunctional Requirements), Bab 6 (Other Requirements), dan Appendix A–B (Glossary & Traceability Matrix) - Draft Lengkap SRS | Fasya Tri Nugroho |

---

## Progress Mingguan (Weekly Progress)

### Minggu 14 (15–17 Desember 2026)
- **Penyimpanan Lokal Kwitansi PDF (`ReceiptFileManager`)** ( `8bd7216` ): Menambahkan `ReceiptFileManager` untuk mengekspor detail transaksi ke berkas PDF lokal (`PdfDocument`), membaca daftar berkas tersimpan, merender pratinjau halaman (`PdfRenderer`), dan menghapus berkas.
- **Antarmuka Riwayat Kwitansi & Integrasi Ekspor** ( `6b6f888` ): Menambahkan `ReceiptHistoryScreen` (daftar, pratinjau PDF, hapus berkas), menghubungkan tombol Cetak Kwitansi PDF di `MyOffersScreen` dengan pembaruan status `COMPLETED` (`completeOffer`), serta menambahkan pintasan di `ProfileScreen` dan rute `ReceiptHistory` di `NavGraph`.
- **Guard Tawaran `PENDING` & Verifikasi QA** ( `9220400` ): Menonaktifkan tombol `Tawar Harga` dan `Beli Langsung` pada `ItemDetailScreen` saat pembeli sudah memiliki tawaran `PENDING` pada produk tersebut (`REQ-24`), serta verifikasi E2E endpoint backend (19/19 lolos) dan perakitan APK `assembleDebug`.
- **Penyempurnaan Label & Area Sentuh Wishlist** ( `ac9b48a` ): Mengganti label tombol menjadi **Cetak Struk Transaksi** di `MyOffersScreen` serta memperbesar area sentuh ikon wishlist (`36.dp`) pada `HomeKatalogScreen`.
- **Perbaikan UI QA Perangkat Fisik & Tema Gelap** ( `f135c03` ): Menetapkan warna eksplisit `OutlinedTextField` di `LoginScreen`, `RegisterScreen`, dan `OfferBottomSheet`; menghapus `.navigationBarsPadding()` ganda di `FloatingNotchBottomBar`; menambahkan scroll + penyesuaian tombol `"Kirim Penawaran Sekarang"`, meratakan tengah dan memperbesar nominal `Beli Langsung` di `OfferBottomSheet`; serta memperbaiki warna teks tombol `"Tutup"` pada pratinjau kwitansi di `ReceiptHistoryScreen`.

### Minggu 13 (8 Desember 2026)
- **Lapisan Data & ViewModel Modul Wishlist** ( `63f4a2d` ): Menambahkan model `WishlistItem` beserta DTO, 4 endpoint `/api/wishlists` di `ApiService`, `WishlistRepository`, dan `WishlistViewModel` (daftar, pencarian debounce 300 ms, toggle simpan/hapus, dan ubah catatan).
- **Antarmuka Wishlist & Integrasi Tombol Simpan** ( `e87192c` ): Mengganti placeholder dengan `WishlistScreen` (daftar, pencarian, edit catatan, hapus), menghubungkan tombol hati di `HomeCatalogScreen` dan `ItemDetailScreen`, serta mendaftarkan `WishlistViewModel` di `NavGraph`.

### Minggu 12 (1–3 Desember 2026)
- **Pemisahan Repositori Backend API** ( `1e5a943` ): Memindahkan folder `soundvault-api` ke repositori terpisah [0220_API_SoundVault](https://github.com/Dioscuri222/0220_API_SoundVault) melalui commit bersih tanpa mengubah riwayat commit Android sebelumnya.
- **Lapisan Data & ViewModel Modul Penawaran (`TransactionOffer`)** ( `18dc5e8` ): Menambahkan model respons JOIN `TransactionOffer` beserta DTO `NEGO` & `DIRECT_BUY`, 5 endpoint `/api/offers` pada `ApiService`, `OfferRepository` dengan parsing error JSON server, serta `OfferViewModel` (`StateFlow` tab `outgoing`/`incoming`, debounce pencarian 300 ms, filter status, dan aksi penawaran).
- **Antarmuka UI Penawaran & Integrasi Navigasi (`UI-07` & `UI-08`)** ( `87eae0a` ): Menambahkan `OfferBottomSheet` (`NEGO` & `DIRECT_BUY`), `MyOffersScreen` (tab Penawaran Keluar & Masuk, filter status, dialog konfirmasi Batalkan/Terima/Tolak, serta tombol placeholder Cetak Kwitansi Week 14), tombol penawaran pada `ItemDetailScreen`, ikon akses cepat di `HomeCatalogScreen`, dan registrasi rute `my_offers` di `NavGraph`.
- **Sistem Desain V2 Classic Blue & Komponen Navigasi Floating Notch** ( `21649ec`, `475a15c` ): Memigrasi tema aplikasi ke palet **Pantone 19-4052 TCX Classic Blue** (`#0F4C81`, `dynamicColor = false`) pada `Color.kt` & `Theme.kt`, serta menambahkan `FloatingNotchBottomBar` berbasis `Canvas` + animasi `spring` 4 tab (`Katalog`, `Penawaran`, `Wishlist`, `Profil`) dan komponen bersama `AudioVisualComponents` (`ClassicBlueHeroHeader`, `ModernConfirmDialog`, `categoryIcon`).
- **Migrasi Antarmuka V2 Autentikasi, Katalog, Detail & Penawaran** ( `587cb6d`, `e94138d`, `74fb323`, `ef26307` ): Memperbarui tampilan `LoginScreen`, `RegisterScreen`, `HomeKatalogScreen` (hero header Classic Blue, search pill gelap, category strip, grid 2 kolom, `MultiFilterBottomSheet` V2 dengan filter Kondisi Barang terpisah), `ItemDetailScreen`, `OfferBottomSheet` (segmented switcher), dan `MyOffersScreen` (tab pill, kartu ber-strip status warna & perbandingan harga).
- **Migrasi Katalog Brand, Form Listing, Profil Ringan & Integrasi Logout** ( `f5cdc43`, `4225bb5` ): Memperbarui `BrandCatalogScreen` (kartu monogram & dialog V2) dan `CreateEditListingScreen`, menambahkan `ProfilePlaceholderScreen` (placeholder Wishlist Week 13 + layar Profil ringan berbasis sesi dengan tombol Logout), serta menghubungkan seluruh 4 tab `FloatingNotchBottomBar`, `BrandCatalog`, dan aksi `authViewModel.logout()` pada `NavGraph`.
- **Perbaikan Simetri UI, Muat Ulang Katalog & Pemisah Ribuan Rupiah** ( `4969855`, `f9b0421` ): Meratakan empty state dan strip kategori serta menjaga simetri kurva `FloatingNotchBottomBar` di semua tab, memuat ulang katalog & merek saat login berhasil, serta menambahkan `RupiahThousandVisualTransformation` pada input nominal `OfferBottomSheet` dan `CreateEditListingScreen` sesuai batas `DECIMAL(12, 2)` SRS (`REQ-23`).

### Minggu 11 (23–26 November 2026)
- **Finalisasi Revisi SRS & Dokumentasi** ( `8d353cf`, `7171022`, `227ca60` ): Memperbarui tabel riwayat revisi SRS hingga versi `1.0` dan merapikan catatan progres mingguan pada `README.md`.
- **Backend Modul Listing Audio & Multi-Filter** ( `7bda50d`, `396f379`, `0f682b1`, `977aec2`, `b311219`, `d421d6e`, `7016b02`, `0518614`, `ac77f07` ): Membangun `listingController.js` (validasi kategori, kondisi, status, query SQL `JOIN`, pencarian multi-filter, CRUD dengan kontrol kepemilikan), `listingRoutes.js`, integrasi `server.js`, data awal `schema.sql`, serta perapihan ke folder `src/` *(kini dikelola di repo [0220_API_SoundVault](https://github.com/Dioscuri222/0220_API_SoundVault))*.
- **Model & Endpoint API ListingItem Android** ( `3faed46`, `0d29895`, `682ddda`, `7eaa9c7` ): Menambahkan data model `ListingItem`, fungsi helper format, `ListingRequest`, `ListingFilter`, `ListingConstants`, dan endpoint REST API pada `ApiService`.
- **Repository, ViewModel, UI & Navigasi Listing Android** ( `19a88f7`, `eb7f2a0`, `c3a4462`, `037b703`, `bee92ca` ): Mengimplementasikan `ListingRepository`, `ListingViewModel`, layar `HomeKatalogScreen`, `ItemDetailScreen`, `CreateEditListingScreen`, serta pembaruan rute navigasi dan `currentUserId` (`session.idUser`) pada `NavGraph`.

### Minggu 10 (17–19 November 2026)
- **Inisialisasi Backend REST API & Autentikasi** ( `abcba31`, `7eedc11`, `d2a2ce4`, `272ae51`, `20d4446`, `1b68557`, `fff977d`, `00efb31` ): Menyiapkan proyek `soundvault-api`, koneksi PostgreSQL dengan `dotenv`, middleware `verifyToken` dan `requireAdmin`, fungsi `generateTokens`, serta logika register, login, refresh token, dan logout *(kini dikelola di repo [0220_API_SoundVault](https://github.com/Dioscuri222/0220_API_SoundVault))*.
- **API CRUD Merek Audio & Seed Database** ( `f2cca6c`, `9aefafa`, `7479c97` ): Mengimplementasikan controller CRUD `AudioBrand`, rute dasar autentikasi dan merek, serta skema SQL dan skrip `seed.js` untuk data awal pengguna dan merek audio.
- **Infrastruktur Autentikasi & Sesi Android** ( `86f8aff`, `3fe7934`, `0ccefdd`, `b239e2d`, `37b2c19` ): Menambahkan izin Internet dan cleartext traffic di `AndroidManifest`, `AuthModels`, `SessionManager` & `UserSession`, `AuthInterceptor` & `TokenAuthenticator` di `RetrofitClient`, serta `AuthRepository` dan `AuthViewModel`.
- **UI Autentikasi, Navigasi & Integrasi Katalog Brand** ( `1c215d9`, `3c4692a`, `7119ec1`, `be2aacc` ): Membuat `LoginScreen`, `RegisterScreen`, `SoundVaultNavGraph`, menghubungkan `BrandCatalogScreen` ke API backend (pencarian, pembaruan data, dialog konfirmasi), serta memperbarui `README.md` dengan tabel SRS Revision History.

### Minggu 9 (9 November 2026)
- **Inisialisasi Proyek Android & Konfigurasi Gradle** ( `5955072`, `aa1198e`, `d23ed2f` ): Inisialisasi proyek Android Studio Jetpack Compose, penambahan dependensi Navigation dan Retrofit serta file navigasi awal, dan pembaruan `compileSdk` ke versi 37.
- **Arsitektur MVVM & UI Katalog Brand Awal** ( `dc60236`, `d6a06cc`, `b835b12`, `4bf59a6`, `d22c856`, `9e55eff`, `e27ad99` ): Pembuatan model `AudioBrand`, `MockSessionManager`, interface `ApiService`, `RetrofitClient`, `BrandRepository`, `BrandViewModel`, `BrandCatalogScreen` pada `MainActivity`, serta dokumentasi awal `README.md`.
