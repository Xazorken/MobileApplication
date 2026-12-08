package com.tokobangunan.buildcraft.data.model

/**
 * Sumber aset 3D/foto produk nyata beserta lisensi dan kewajiban atribusinya.
 * Ditampilkan di Akun › Tentang & Lisensi. Nilai [Info.key] disimpan di field `assetSource`.
 */
object AssetSources {
    const val ABO = "ABO"
    const val IKEA_3D_ASSEMBLY = "IKEA_3D_ASSEMBLY"
    const val JOTUN_COLOUR_DATA = "JOTUN_COLOUR_DATA"
    const val ROMAN_PRODUCT_DATA = "ROMAN_PRODUCT_DATA"

    data class Info(
        val key: String,
        val name: String,
        val url: String,
        val license: String,
        /** null = bukan lisensi terbuka (data resmi produsen), tidak ada teks lisensi untuk ditautkan. */
        val licenseUrl: String?,
        /** Kredit yang diwajibkan pemberi lisensi, dikutip apa adanya. */
        val requiredCredit: String,
        /** Perubahan yang dilakukan aplikasi ini terhadap aset asli. */
        val modifications: String,
        val notes: String,
        val nonCommercial: Boolean,
    )

    val aboInfo = Info(
        key = ABO,
        name = "Amazon Berkeley Objects (ABO)",
        url = "https://amazon-berkeley-objects.s3.amazonaws.com/index.html",
        license = "CC BY 4.0",
        licenseUrl = "https://creativecommons.org/licenses/by/4.0/",
        requiredCredit = "Data, termasuk semua gambar dan model 3D: Amazon.com. " +
            "Penyusun dataset: Matthieu Guillaumin, Thomas Dideriksen, Kenan Deng, Himanshu Arora (Amazon.com), " +
            "Jasmine Collins dan Jitendra Malik (UC Berkeley).",
        modifications = "Tekstur diperkecil (maks. 2048 px, 1024 px untuk barang kecil) dan dikonversi ke JPEG; " +
            "titik pivot dipindah ke tengah-bawah (hiasan dinding: tengah-belakang); mesh digabung. " +
            "Foto produk dipakai apa adanya (256 px).",
        notes = "Produk dijual di amazon.com (AS) dan belum tentu tersedia di Indonesia. Penggunaan aset ini " +
            "tidak berarti Amazon mendukung atau bekerja sama dengan aplikasi ini.",
        nonCommercial = false,
    )

    val ikeaInfo = Info(
        key = IKEA_3D_ASSEMBLY,
        name = "IKEA 3D Assembly Dataset",
        url = "https://github.com/IKEA/IKEA3DAssemblyDataset",
        license = "CC BY-NC-SA 4.0",
        licenseUrl = "https://creativecommons.org/licenses/by-nc-sa/4.0/",
        requiredCredit = "Copyright © Inter IKEA Systems B.V. 2021. IKEA 3D Assembly Dataset, " +
            "dilisensikan oleh Inter IKEA Systems B.V. di bawah CC BY-NC-SA 4.0.",
        modifications = "Komponen perakitan yang tersembunyi di dalam panel (sekrup, pasak, rel laci) dihapus, " +
            "geometri disederhanakan, normal permukaan dibuat ulang (EKET), model diputar agar sisi depan " +
            "menghadap +Z, pivot dipindah ke tengah-bawah, tekstur maks. 1024 px JPEG. Hasil modifikasi " +
            "dibagikan di bawah lisensi yang sama (CC BY-NC-SA 4.0).",
        notes = "Hanya untuk penggunaan non-komersial. Lisensi mencakup data model 3D saja, bukan produk IKEA; " +
            "hak desain produk tetap milik IKEA. Nomor artikel merujuk pasar Eropa (tautan ikea.com/nl). " +
            "Foto produk dataset tidak termasuk lisensi sehingga tidak disertakan.",
        nonCommercial = true,
    )

    /** Data warna cat (bukan aset grafis): kode, nama, dan hex dari halaman warna resmi Jotun Indonesia. */
    val jotunInfo = Info(
        key = JOTUN_COLOUR_DATA,
        name = "Kartu warna & data produk Jotun Indonesia",
        url = "https://www.jotun.com/id-id/decorative/colours/interior",
        license = "Data resmi produsen (bukan lisensi terbuka)",
        licenseUrl = null,
        requiredCredit = "Kode, nama, dan nilai hex warna; daya sebar dan hasil akhir Majestic True Beauty " +
            "Matt/Sheen: Jotun Indonesia (jotun.com/id-id), dicatat manual dari halaman resmi.",
        modifications = "Tidak ada; nilai hex dipakai apa adanya. Tampilan di AR diberi pencahayaan " +
            "ruangan (Light Estimation) sehingga tampak berbeda dari hex.",
        notes = "Warna di layar adalah perkiraan; cek kartu warna fisik di toko. Ukuran kaleng dan harga " +
            "tidak ada di halaman resmi → PERLU DIVERIFIKASI. Jotun & Majestic adalah merek milik Jotun.",
        nonCommercial = false,
    )

    /**
     * Data spesifikasi keramik Roman. Foto/tekstur produk Roman TIDAK dibundel (belum ada izin), jadi
     * keramik di AR memakai isian ilustrasi buatan aplikasi.
     */
    val romanInfo = Info(
        key = ROMAN_PRODUCT_DATA,
        name = "Data produk Roman (RomanGranit & Roman Classic)",
        url = "https://roman.co.id/en/products",
        license = "Data resmi produsen (bukan lisensi terbuka)",
        licenseUrl = null,
        requiredCredit = "Kode produk, ukuran, permukaan, motif, warna, PEI dan ketahanan selip: " +
            "PT Satya Langgeng Sentosa / Roman (roman.co.id), dicatat manual dari halaman produk resmi.",
        modifications = "Tidak ada foto atau tekstur Roman yang dipakai. Keramik di AR digambar sebagai " +
            "ilustrasi warna polos + nat — bukan produk asli.",
        notes = "Isi per dus (keping & m²) dan harga tidak tercantum di halaman produk → PERLU DIVERIFIKASI. " +
            "Tekstur asli hanya boleh dipakai dengan izin merek/toko atau dari foto sampel milik sendiri " +
            "(lihat tools/asset-pipeline/textures).",
        nonCommercial = false,
    )

    val all: List<Info> = listOf(aboInfo, ikeaInfo, jotunInfo, romanInfo)

    fun byKey(key: String?): Info? = all.find { it.key == key }
}
