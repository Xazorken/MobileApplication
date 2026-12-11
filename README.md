# BuildCraft AR — Toko Bangunan Pintar & Smart Material Visualizer
**Final Project — Mata Kuliah Mobile Application Programming**

Aplikasi Android native modern berbasis **Kotlin + Jetpack Compose (Material 3)**, menerapkan arsitektur bersih **Clean Architecture (MVVM + Repository Pattern + StateFlow)**, **Room Database (Offline-First & Pre-population)**, **CameraX + Canvas AR Overlay**, **Google ML Kit (Barcode/QR & Text Recognition OCR)**, serta **AI Room Detection & Rekomendasi Perabotan Dataset IKEA** ([votiakov/ikea-products-sample](https://www.kaggle.com/datasets/votiakov/ikea-products-sample/data)).

---

## 🏗️ 1. Fokus & Arsitektur Utama

### A. AR & Visual Preview Keramik, Cat, dan Perabotan IKEA
- **CameraX Live Stream**: Menampilkan kamera real-time dengan aspect ratio yang adaptif.
- **Hardware-Accelerated AR Overlay Canvas**:
  - **Simulasi Cat Tembok**: Menerapkan masking area dinding dengan palet warna asli produk menggunakan PorterDuff `BlendMode.Multiply`, sehingga mempertahankan bayangan dan tekstur dinding asli secara fotorealistis.
  - **Simulasi Keramik Lantai**: Merender grid keping keramik berdimensi proporsional ($30\times30$, $40\times40$, $60\times60$, $15\times60\text{ cm}$) lengkap dengan garis nat semen (*grout joint lines* $\approx 2.5\text{ mm}$), sudut perspektif proyeksi (*vanishing point*), dan serat urat marmer (*marble veining*).
- **AI Room Detection**: Kamera AR mengidentifikasi tipe ruangan secara otomatis (Ruang Tamu, Kamar Tidur, Dapur, Ruang Kerja, Kamar Mandi, Teras) berdasarkan pencahayaan dan bidang permukaan.
- **Rekomendasi Perabotan IKEA (Kaggle Dataset)**:
  - Menganalisis keselarasan estetika (*Color Harmony*) antara warna cat dinding/keramik aktif dengan warna furnitur (White, Dark Grey, Oak Veneer, Solid Pine, Bamboo).
  - Menghitung proporsi ukuran fisik ($W \times D \times H\text{ cm}$) terhadap luas ruangan hasil pengukuran AR ruler agar tidak menimbulkan kesan sempit/padat.
  - Menampilkan persentase kecocokan (*Match Score*, misal `96% Cocok`) dan alasan rekomendasi.
- **Proyeksi Perabotan 3D Virtual di Lantai AR**:
  - Memproyeksikan bentuk balok isometrik 3D furnitur sesuai dimensi aslinya di atas lantai keramik.
  - Pengguna dapat mengetuk layar untuk memindahkan letak furnitur dan memutar sudut rotasinya.
- **AR Virtual Ruler**: Mengukur dimensi fisik ruangan (meter) via 2 titik acuan kamera.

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
- **Keranjang Belanja**: Pengaturan kuantitas bahan bangunan dan perabotan IKEA yang dipilih, subtotal otomatis, dan catatan instruksi proyek/tukang.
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
        │   │   │   │   ├── SeedData.kt (Cat, Keramik & IKEA Furniture Sample Dataset)
        │   │   │   │   ├── dao/ (ProductDao, ProjectDao, CartDao, OrderDao, FurnitureDao)
        │   │   │   │   └── entity/ (ProductEntity, ProjectEntity, CartItemEntity, OrderEntity, FurnitureEntity)
        │   │   │   ├── model/ (Product, FurnitureItem, Category, RoomType, SurfaceType)
        │   │   │   └── repository/ (ProductRepository, FurnitureRepository, ProjectRepository, CartRepository, OrderRepository)
        │   │   ├── domain/
        │   │   │   ├── ar/ (ARSurfaceVisualizer, ARRoomDetector, IKEARecommendationEngine, ARMeasurementHelper)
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
            └── java/com/tokobangunan/buildcraft/
                ├── ar/IKEARecommendationEngineTest.kt
                └── domain/calculator/MaterialEstimatorEngineTest.kt
```

---

## 🛋️ 3. Alur Kerja Deteksi Ruangan & Rekomendasi Perabotan IKEA di AR

1. **Buka Menu AR Preview**:
   - Di tab bawah, pilih **AR Preview**. Kamera aktif akan menampilkan feed live.
2. **Deteksi Ruangan Otomatis**:
   - Sistem AI AR secara otomatis mendeteksi tipe ruangan (misal: *"Ruang Tamu / Keluarga"* dengan tingkat kepercayaan 94%).
   - Anda juga dapat mengetuk badge ruangan untuk memilih/mengubah jenis ruangan secara manual (*Kamar Tidur, Dapur, Ruang Kerja, Kamar Mandi, Teras*).
3. **Melihat Rekomendasi Perabotan IKEA**:
   - Buka tab bawah **"Rekomendasi IKEA"**.
   - Carousel horizontal akan menampilkan deretan perabotan IKEA (STRANDMON, KALLAX, MALM, LACK, FRIHETEN, BILLY, EKEDALEN, MICKE, dll) yang diperingkat berdasarkan:
     - Keserasian warna dengan cat/keramik yang sedang disimulasikan.
     - Kesesuaian dimensi fisik perabotan dengan luas ruangan.
4. **Tempatkan Perabotan Virtual 3D di AR**:
   - Klik tombol **"Lihat di AR"** pada salah satu kartu perabotan.
   - Balok 3D isometrik dengan skala ukuran fisik asli ($W \times D \times H\text{ cm}$) dan bayangan lantai akan muncul di atas lantai keramik!
   - Sentuh titik lantai mana saja di layar kamera untuk memindahkan posisi perabotan, atau gunakan tombol putar untuk mengatur rotasinya.
5. **Tambahkan ke Keranjang**:
   - Klik tombol ikon keranjang pada kartu perabotan untuk memasukkannya langsung ke keranjang belanja toko bangunan bersama dengan cat dan keramik yang dibutuhkan.

---

## 🚀 4. Panduan Menjalankan & Menguji Aplikasi

### A. Membuka Proyek di Android Studio
1. Buka **Android Studio**.
2. Pilih **File -> Open...** lalu arahkan ke: `D:\Desktop\MobileApplication`.
3. Tunggu hingga proses **Gradle Sync** selesai.
4. Hubungkan HP fisik Android atau nyalakan Android Emulator.
5. Klik tombol **Run 'app'** (`Shift + F10`).

### A2. API key Google Places (Toko Terdekat, opsional)
Layar **Toko Terdekat** memakai Places API (New). Tanpa key, aplikasi tetap jalan dan menawarkan pencarian di Google Maps.
1. Google Cloud Console → buat/pilih proyek → aktifkan **penagihan (billing)**.
2. **APIs & Services → Library** → aktifkan **Places API (New)**.
3. **APIs & Services → Credentials → Create credentials → API key**. Batasi key:
   - *Application restrictions*: **Android apps** → package `com.tokobangunan.buildcraft` + SHA-1 keystore
     (debug: `./gradlew signingReport`).
   - *API restrictions*: hanya **Places API (New)**.
4. Buat file `secrets.properties` di root proyek (sudah di `.gitignore`, **jangan di-commit**):
   ```properties
   PLACES_API_KEY=isi_key_anda
   ```
   Nilai pengganti ada di `local.defaults.properties` (`DEFAULT_API_KEY` = pencarian toko nonaktif).

### A3. Tampilan, mode gelap & screenshot (Fase 7)
- **Akun › Tampilan**: tema *Ikuti sistem / Terang / Gelap* dan **Warna dinamis** (Material You, Android 12+). Disimpan di DataStore bersama flag panduan AR 3 langkah (tombol "Tampilkan lagi panduan AR").
- Token warna desain (`Forest`, `Surface`, `TextPrimaryDs`, …) di `presentation/theme/Color.kt` kini mengikuti tema; pakai `ForestInk` untuk teks/ikon beraksen.
- Screenshot terang/gelap tanpa emulator (Robolectric, grafis native) → `app/build/screenshots/`:
  ```powershell
  .\gradlew.bat testDebugUnitTest --tests "*ScreenshotTest*"
  ```
  Cache Robolectric (±200 MB) disimpan di `<Gradle user home>/robolectric-m2` karena Robolectric gagal membaca `~/.m2` bila path home Windows mengandung spasi.

### B. Menjalankan Unit Test (Estimator & Rekomendasi IKEA):
Jalankan perintah pengujian pada terminal:
```powershell
cd "D:\Desktop\MobileApplication"
.\gradlew.bat test
```
Seluruh pengujian unit test pada [MaterialEstimatorEngineTest.kt](file:///D:/Desktop/MobileApplication/app/src/test/java/com/tokobangunan/buildcraft/domain/calculator/MaterialEstimatorEngineTest.kt) dan [IKEARecommendationEngineTest.kt](file:///D:/Desktop/MobileApplication/app/src/test/java/com/tokobangunan/buildcraft/domain/ar/IKEARecommendationEngineTest.kt) akan dieksekusi secara otomatis.

---

## 👥 Tim Pengembang & Kontributor (Contributors)

Proyek ini dikembangkan bersama untuk Final Project Mata Kuliah **Mobile Application Programming**:

| Nama Lengkap / Akun | Akun GitHub | Peran & Kontribusi |
|---|---|---|
| **Xazorken** | [@Xazorken](https://github.com/Xazorken) | **Repository Owner & Project Lead** — Arsitektur Clean Architecture MVVM, integrasi Room DB, & CameraX pipeline |
| **Christian Anthony Sucipto** | [@ChristianAnthonySucipto](https://github.com/ChristianAnthonySucipto) | **Collaborator** — UI/UX Jetpack Compose Glassmorphism, Material 3 theming, & manajemen alur pemesanan |
| **Calvin3C** | [@Calvin3C](https://github.com/Calvin3C) | **Collaborator** — Smart Material Estimator Engine, waste factor logic, & Google ML Kit Barcode/OCR |
| **Steven Christopher Martin** | [@stevenchristm](https://github.com/stevenchristm) | **Collaborator** — Kurasi dataset perabotan IKEA, AR Room Detector, & visualisasi proyeksi 3D isometrik |

