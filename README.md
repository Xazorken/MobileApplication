# BuildCraft AR — Toko Bangunan Pintar & Smart Material Visualizer
**Final Project — Mata Kuliah Mobile Application Programming**

Aplikasi Android native modern berbasis **Kotlin + Jetpack Compose (Material 3)**, menerapkan arsitektur bersih **Clean Architecture (MVVM + Repository Pattern + StateFlow)**, **Room Database (Offline-First & Pre-population)**, **CameraX + Canvas AR Overlay**, serta **Google ML Kit (Barcode/QR & Text Recognition OCR)**.

---

## 🏗️ 1. Fokus & Arsitektur Utama

### A. AR & Visual Preview Keramik dan Cat
- **CameraX Live Stream**: Menampilkan kamera real-time dengan aspect ratio yang adaptif.
- **Hardware-Accelerated AR Overlay Canvas**:
  - **Simulasi Cat Tembok**: Menerapkan masking area dinding dengan palet warna asli produk menggunakan PorterDuff `BlendMode.Multiply`, sehingga mempertahankan bayangan dan tekstur dinding asli secara fotorealistis.
  - **Simulasi Keramik Lantai**: Merender grid keping keramik berdimensi proporsional ($30\times30$, $40\times40$, $60\times60$, $15\times60\text{ cm}$) lengkap dengan garis nat semen (*grout joint lines* $\approx 2.5\text{ mm}$), sudut perspektif proyeksi (*vanishing point*), dan serat urat marmer (*marble veining*).
- **AR Virtual Ruler**: Fitur pengukur jarak meter virtual di mana pengguna dapat menyentuh 2 titik acuan pada layar untuk langsung mengukur estimasi panjang/lebar ruangan dan memindahkannya ke kalkulator material.

### B. Smart Material Estimator
- Menghitung kebutuhan dus keramik secara presisi:
  $$\text{Luas Bersih} = \text{Panjang} \times \text{Lebar}$$
  $$\text{Luas Kotor} = \text{Luas Bersih} \times (1 + \text{Waste Factor } [5\%, 10\%, 15\%])$$
  $$\text{Jumlah Dus} = \left\lceil \frac{\text{Luas Kotor}}{\text{Daya Sebar per Dus}} \right\rceil$$
- Menghitung semen pengisi nat (*grout*) dan kebutuhan cat tembok interior/eksterior untuk 1–3 lapis pengecatan, dikurangi bidang kosong jendela/pintu.
- Menampilkan rincian transparansi biaya secara lengkap (harga material utama, biaya semen nat / primer, dan total estimasi).

### C. ML Kit Utility (Barcode/QR & OCR Label Scanner)
- **Barcode & QR Scanner**: Menggunakan Google ML Kit Barcode Scanning untuk membaca format EAN-13, EAN-8, Code-128, dan QR Code pada kemasan kaleng cat atau dus keramik.
- **OCR Label Text Recognition**: Menggunakan Google ML Kit Text Recognition untuk memindai kode warna atau merk pada kemasan ketika barcode fisik rusak.
- Pop-up modal instan dengan opsi: **+ Masukkan ke Keranjang**, **Buka AR Preview**, atau **Hitung di Estimator**.

### D. Manajemen Proyek & Alur Pemesanan Toko Bangunan
- **Daftar Proyek / Simulasi**: Menyimpan spesifikasi ruangan (misal: "Renovasi Rumah Pak Budi - Ruang Tamu & Kamar Mandi").
- **Keranjang Belanja**: Pengaturan kuantitas barang, subtotal otomatis, dan catatan instruksi proyek/tukang.
- **Alur Pickup Toko Bangunan**:
  - Memilih cabang toko (contoh: Cabang Soekarno Hatta, Ahmad Yani, Sawojajar).
  - Mengatur jadwal tanggal dan waktu pengambilan.
  - Menerbitkan **Tiket Pesanan Digital lengkap dengan QR Code / Barcode Booking** untuk ditunjukkan ke kasir atau petugas gudang toko bangunan.

---

## 📁 2. Struktur Direktori Proyek

```text
D:\Desktop\MobileApplication\
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── local.properties
└── app/
    ├── build.gradle.kts
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   ├── java/com/tokobangunan/buildcraft/
        │   │   ├── MainActivity.kt
        │   │   ├── BuildCraftApplication.kt
        │   │   ├── data/
        │   │   │   ├── local/
        │   │   │   │   ├── AppDatabase.kt
        │   │   │   │   ├── SeedData.kt
        │   │   │   │   ├── dao/ (ProductDao, ProjectDao, CartDao, OrderDao)
        │   │   │   │   └── entity/ (ProductEntity, ProjectEntity, CartItemEntity, OrderEntity)
        │   │   │   ├── model/ (Product, Category, RoomType, SurfaceType)
        │   │   │   └── repository/ (ProductRepository, ProjectRepository, CartRepository, OrderRepository)
        │   │   ├── domain/
        │   │   │   ├── ar/ (ARSurfaceVisualizer, ARMeasurementHelper)
        │   │   │   ├── calculator/ (MaterialEstimatorEngine)
        │   │   │   ├── mlkit/ (BarcodeScannerAnalyzer, TextRecognizerAnalyzer)
        │   │   │   └── model/ (EstimationResult, ARPreviewState, ScanResult)
        │   │   └── presentation/
        │   │       ├── theme/ (Color, Type, Theme)
        │   │       ├── navigation/ (Screen, AppNavigation)
        │   │       ├── catalog/ (CatalogScreen, CatalogViewModel)
        │   │       ├── ar_preview/ (ARVisualizerScreen, ARVisualizerViewModel)
        │   │       ├── estimator/ (EstimatorScreen, EstimatorViewModel)
        │   │       ├── scanner/ (ScannerScreen, ScannerViewModel)
        │   │       ├── projects/ (ProjectListScreen, ProjectViewModel)
        │   │       ├── cart/ (CartScreen, CartViewModel)
        │   │       └── checkout/ (CheckoutScreen, OrderSuccessScreen, CheckoutViewModel)
        │   └── res/
        │       └── values/ (strings.xml, colors.xml, themes.xml)
        └── test/
            └── java/com/tokobangunan/buildcraft/domain/calculator/
                └── MaterialEstimatorEngineTest.kt
```

---

## 🚀 3. Panduan Menjalankan & Menguji Aplikasi

### A. Membuka Proyek di Android Studio
1. Buka **Android Studio**.
2. Pilih **File -> Open...** lalu arahkan ke: `D:\Desktop\MobileApplication`.
3. Tunggu hingga proses **Gradle Sync** selesai.
4. Hubungkan perangkat fisik Android (disarankan untuk kamera AR & ML Kit) atau jalankan Android Emulator dengan webcam aktif.
5. Klik tombol **Run 'app'** (`Shift + F10`).

### B. Skenario Pengujian Fitur Utama:
1. **Menguji Katalog & Filter**:
   - Di tab **Katalog**, gunakan *search bar* untuk mencari "Roman" atau "Dulux".
   - Klik filter chip kategori (misal: *Keramik Lantai*, *Cat Dinding Interior*) dan filter ruangan (*Kamar Tidur*, *Kamar Mandi*).
2. **Menguji AR & Visual Preview**:
   - Klik tombol **AR Preview** pada produk *Roman Granit dCastello 60x60*.
   - Arahkan kamera ke lantai; amati grid keramik berperspektif dan garis nat yang muncul di atas permukaan.
   - Sentuh 2 titik berbeda di layar untuk mengaktifkan **AR Virtual Ruler**; jarak dalam meter akan terhitung otomatis.
   - Klik tombol **Pakai Ukuran AR di Estimator** untuk memindahkan dimensi ke kalkulator.
3. **Menguji Smart Material Estimator**:
   - Ubah dimensi panjang = 5m, lebar = 4m.
   - Pilih cadangan potongan 10% (standar) atau 15% (diagonal).
   - Perhatikan rincian: jumlah dus yang dibutuhkan, semen nat pengisi nat, dan transparansi total biaya.
   - Klik **Simpan Proyek** atau **Masukkan ke Keranjang**.
4. **Menguji ML Kit Barcode & OCR**:
   - Buka tab **Scan ML**.
   - Arahkan kamera ke barcode produk (contoh barcode seed: `899275301011` untuk Roman Granit, atau `899275302018` untuk Dulux Catylac).
   - Card informasi produk akan muncul seketika di bagian bawah dengan status terverifikasi.
5. **Menguji Checkout & Tiket Pickup Toko**:
   - Buka tab **Keranjang**, sesuaikan jumlah pesanan, lalu klik **Lanjut ke Penjadwalan Ambil Toko**.
   - Pilih cabang toko dan masukkan nama serta jadwal pickup.
   - Klik **Konfirmasi Pesanan**; tiket digital resmi dengan **QR Code Booking Pickup** akan diterbitkan dan tersimpan di database lokal Room.

### C. Menjalankan Unit Test Kalkulator Material:
Jalankan perintah pengujian pada terminal:
```bash
./gradlew test
```
Seluruh skenario pengujian di `MaterialEstimatorEngineTest` memverifikasi pembulatan dus, cadangan pecahan 10%, lapisan cat, dan kalkulasi biaya semen nat secara akurat.
