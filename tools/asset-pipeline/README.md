# Pipeline aset perabotan 3D (Fase 2)

Mengubah model `.glb` produk nyata dari dataset terbuka menjadi aset siap AR di
`app/src/main/assets/models/` (≤ 5 MB per model). Atribusi & lisensi: lihat
`app/src/main/java/.../data/model/AssetSources.kt` dan layar Akun › Tentang & Lisensi.

| Sumber | Lisensi | Catatan |
|---|---|---|
| [Amazon Berkeley Objects](https://amazon-berkeley-objects.s3.amazonaws.com/index.html) | CC BY 4.0 — kredit "Amazon.com" | 18 model + foto katalog 256 px |
| [IKEA 3D Assembly Dataset](https://github.com/IKEA/IKEA3DAssemblyDataset) | CC BY-NC-SA 4.0 — non-komersial | LACK, EKET, DALFRED; foto dataset tidak berlisensi → tidak dipakai |

## Langkah

```bash
cd tools/asset-pipeline
npm ci            # atau: npm install
# 1. Unduh file sumber (bukan dari ikea.com; hanya URL resmi dataset)
while read dest url; do mkdir -p "$(dirname "$dest")"; curl -sSf -o "$dest" "$url"; done < sources.txt
# 2. Optimasi → app/src/main/assets/models
npm run optimize
# 3. Validasi dengan Khronos glTF Validator (harus 0 error)
npm run validate
# 4. Foto ABO: salin raw/img/<ASIN>.jpg → app/src/main/assets/thumbnails/<nama-model>.jpg
```

## Apa yang dilakukan `optimize.mjs` (per item di `items.json`)

1. IKEA (`dropHardware`): hapus komponen perakitan tersembunyi — node bernomor artikel ≤ 14 cm
   (sekrup, pasak, pengunci) dan rel laci.
2. Panggang semua transform node ke geometri (tiap node mendapat salinan accessor sendiri).
3. Putar `rotY` derajat bila sisi depan model bukan +Z (EKET: −90°). ABO sudah +Z depan.
4. Pivot: lantai → tengah-bawah di origin; hiasan dinding → tengah X/Y, sisi belakang di Z = 0.
5. `weld` + `join`; bila > 60 000 verteks: `simplify` (meshoptimizer), lalu bila masih berat
   buang normal primitif besar → weld → simplify → buat ulang normal.
6. Tekstur diperkecil ke `maxTex` (2048, atau 1024 untuk barang kecil) dan dikonversi ke JPEG
   (PNG hanya bila material memakai alpha). KHR_texture_transform IKEA dipertahankan.
7. Laporan: ukuran file, verteks, bbox model vs dimensi resmi (`official`, cm: lebar X ×
   kedalaman Z × tinggi Y), dan warna rata-rata tekstur (dipakai sebagai `colorHex`).

Hasil saat ini (8 Des 2026): 21 model, total ±20,6 MB, selisih bbox vs dimensi resmi ≤ 1,8%
kecuali ketebalan bingkai Boho (2,8 vs 2,9 cm). Unit test `SeedDataAssetsTest` memeriksa ulang
ukuran file, pivot, dan bbox setiap build.

## Tekstur keramik (Fase 5)

Keramik di AR saat ini memakai **isian ilustrasi** (warna polos + nat) berlabel
"Ilustrasi – bukan produk asli", karena foto produk Roman belum boleh dipakai tanpa izin.
Tekstur asli hanya dari: (a) foto resmi dengan izin tertulis merek/toko, atau (b) foto sampel
keping milik sendiri yang dikalibrasi. Jangan memakai tekstur generik/CC0 atau buatan AI sebagai
"produk".

```bash
cd tools/asset-pipeline
# Foto keping tegak lurus, cahaya rata, kartu abu-abu 18% di samping keping
npm run texture -- foto-sampel.jpg GT609852FR --crop 410,220,1800,1800 --grey 40,60,200,200
```

Lalu isi `textureAsset = "textures/<SKU>.jpg"` di `SurfaceSeedData.kt`. `SurfaceSeedDataTest`
memastikan file yang dirujuk benar-benar ada.
