package com.tokobangunan.buildcraft.data.local

import com.tokobangunan.buildcraft.data.model.AssetSources
import com.tokobangunan.buildcraft.data.model.Category
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.data.model.RoomType
import com.tokobangunan.buildcraft.data.model.SurfaceType

/**
 * Katalog cat dinding & keramik lantai produk nyata (Fase 4–5).
 *
 * Diisi MANUAL dari halaman resmi produsen (dicek 8 Des 2026), tanpa scraping:
 * - Cat: kartu warna Jotun Indonesia (kode, nama, hex resmi di halaman tiap warna) dan halaman
 *   produk Majestic True Beauty Matt/Sheen (daya sebar, hasil akhir) + TDS 59403/59402.
 * - Keramik: halaman produk Roman (roman.co.id): kode, ukuran, permukaan, motif, PEI, slip.
 *
 * Yang TIDAK ada di sumber resmi dibiarkan null/0 dan tampil "PERLU DIVERIFIKASI": harga
 * (priceCheckedAt = null), ukuran kaleng, isi per dus (keping & m²). Jangan diisi dari tebakan.
 */
internal object SurfaceSeedData {

    /** Tanggal data resmi dicek, ditampilkan di Tentang & Lisensi. */
    const val CHECKED_ON = "8 Desember 2026"

    // ---------------------------------------------------------------------------------------
    // CAT — Jotun Majestic True Beauty (interior)
    // ---------------------------------------------------------------------------------------

    /** Satu warna kartu warna Jotun: kode, nama, hex resmi, slug URL halaman warnanya. */
    private data class JotunColour(val code: String, val name: String, val hex: String, val slug: String)

    private val jotunColours = listOf(
        JotunColour("1001", "Egg White", "EFEDE3", "egg-white"),
        JotunColour("11364", "Century White", "F1EDE2", "century-white"),
        JotunColour("7236", "Chi", "F3F4EE", "chi"),
        JotunColour("1024", "Timeless", "E0DDD3", "timeless"),
        JotunColour("1281", "Pearl Beige", "E8E2D4", "pearl-beige"),
        JotunColour("1391", "Bare", "D4D3C9", "bare"),
        JotunColour("10679", "Washed Linen", "C9C3B6", "washed-linen"),
        JotunColour("10005", "Tangy", "F4A867", "tangy"),
        JotunColour("1987", "Oak Sand", "CD965B", "oak-sand"),
        JotunColour("2087", "Roma", "B48368", "roma"),
        JotunColour("20118", "Amber Red", "9B6C5C", "amber-red"),
        JotunColour("6402", "Restful", "CAD4D2", "restful"),
        JotunColour("4223", "Sama", "86A0B1", "sama"),
        JotunColour("8493", "Green Tea", "A09B7C", "green-tea"),
        JotunColour("5490", "Serene Blue", "798484", "serene-blue"),
        JotunColour("4403", "Midnight Blue", "3D464E", "midnight-blue"),
        JotunColour("9938", "Blackened Black", "494948", "blackened-black"),
        JotunColour("5550", "Midnight Shadow", "374E55", "midnight-shadow"),
        JotunColour("10981", "Norwegian Wood", "7F5C47", "norwegian-wood"),
    )

    /** Lini produk: kode produk TDS, hasil akhir resmi, URL halaman produk & TDS. */
    private data class JotunLine(
        val idPrefix: String,
        val lineName: String,
        val productCode: String,
        val finish: String,
        val texture: String,
        val productUrl: String,
        val tdsUrl: String,
    )

    private val jotunLines = listOf(
        JotunLine(
            idPrefix = "JTN-TBM",
            lineName = "Majestic True Beauty Matt",
            productCode = "59403",
            finish = "Matt",
            texture = "Smooth Matte",
            productUrl = "https://www.jotun.com/id-id/decorative/products/interior/all-interior-products/majestic-true-beauty-matt",
            tdsUrl = "https://jotundatasheetsprod.blob.core.windows.net/tds/TDS%C2%A459403%C2%A4%C2%A4id-ID%C2%A4ID.pdf",
        ),
        JotunLine(
            idPrefix = "JTN-TBS",
            lineName = "Majestic True Beauty Sheen",
            productCode = "59402",
            finish = "Sheen",
            texture = "Smooth Sheen",
            productUrl = "https://www.jotun.com/id-id/decorative/products/interior/all-interior-products/majestic-true-beauty-sheen",
            tdsUrl = "https://jotundatasheetsprod.blob.core.windows.net/tds/TDS%C2%A459402%C2%A4%C2%A4id-ID%C2%A4ID.pdf",
        ),
    )

    /** "Daya sebar 10.5 m2" di halaman produk resmi (per liter per lapis; TDS: teoretis 9–12 m²/l). */
    const val JOTUN_SPREAD_RATE_M2_PER_L = 10.5

    fun jotunColourUrl(code: String, slug: String): String =
        "https://www.jotun.com/id-id/decorative/colours/interior/all-interior-colours/$code-$slug-interior"

    val paints: List<Product> = jotunLines.flatMap { line ->
        jotunColours.map { c ->
            Product(
                id = "${line.idPrefix}-${c.code}",
                name = "Jotun ${line.lineName} — ${c.code} ${c.name}",
                brand = "Jotun",
                category = Category.CAT_INTERIOR,
                surfaceType = SurfaceType.DINDING,
                price = 0.0,
                unitLabel = "Kaleng",
                coveragePerUnit = 0.0,
                colorHex = "#${c.hex}",
                texturePattern = line.texture,
                stock = 0,
                barcode = "",
                description = "Warna Jotun ${c.code} ${c.name} pada ${line.lineName} (kode produk ${line.productCode}), " +
                    "cat tembok interior dengan hasil akhir ${line.finish.lowercase()}. Daya sebar 10,5 m²/liter per lapis " +
                    "(halaman produk resmi; TDS: teoretis 9–12 m²/liter). Sistem menurut TDS: 1 lapis Majestic Primer " +
                    "+ 2 lapis cat akhir. TDS: ${line.tdsUrl} • Ukuran kaleng & harga: PERLU DIVERIFIKASI. " +
                    "Warna di layar adalah perkiraan; cek kartu warna fisik di toko.",
                finishType = line.finish,
                suitableRooms = listOf(
                    RoomType.RUANG_TAMU, RoomType.KAMAR_TIDUR, RoomType.DAPUR, RoomType.RUANG_KERJA,
                ),
                sku = line.productCode,
                productUrl = jotunColourUrl(c.code, c.slug),
                assetSource = AssetSources.JOTUN_COLOUR_DATA,
                assetLicense = AssetSources.jotunInfo.license,
                spreadRateM2PerL = JOTUN_SPREAD_RATE_M2_PER_L,
                packSizeL = null,
                colorCode = c.code,
            )
        }
    }

    // ---------------------------------------------------------------------------------------
    // KERAMIK — Roman (RomanGranit & Roman Classic), lantai
    // ---------------------------------------------------------------------------------------

    /**
     * Satu produk Roman. [illustrationHex] BUKAN warna resmi: hanya warna isian ilustrasi
     * (tekstur produk asli belum boleh dipakai) yang diturunkan dari kolom "Color" resmi.
     */
    private data class RomanTile(
        val code: String,
        val name: String,
        val slug: String,
        val widthCm: Int,
        val lengthCm: Int,
        val surface: String,
        val design: String,
        val officialColor: String,
        val pei: String,
        val slip: String,
        val category: String,
        val illustrationHex: String,
        val rooms: List<RoomType>,
        val note: String,
    )

    private val interiorFloor = listOf(RoomType.RUANG_TAMU, RoomType.KAMAR_TIDUR, RoomType.DAPUR, RoomType.RUANG_KERJA)

    private val romanTiles = listOf(
        RomanTile("GT609852FR", "dAvenza Carrara", "davenza-carrara", 60, 60, "Polished Glossy", "Marble", "White",
            "PEI III", "P1", "Roman Granit", "#EEEDEA", interiorFloor,
            "Motif marmer putih untuk interior hunian."),
        RomanTile("GT609856FR", "dBotticino Natural", "dbotticino-natural", 60, 60, "Polished Glossy", "Marble", "Beige",
            "PEI III", "P1", "Roman Granit", "#DCCBB0", interiorFloor,
            "Motif marmer botticino dengan urat halus berwarna krem alami."),
        RomanTile("GT1269876FR", "dBolzano Bianco", "dbolzano-bianco", 120, 60, "Polished Glossy", "Marble", "White",
            "PEI III", "P1", "Roman Granit", "#F0EEE9", interiorFloor,
            "Marmer putih dengan urat abu-abu dan emas, ukuran besar 120×60 cm."),
        RomanTile("GT1262024R", "dBaltimore Grey", "dbaltimore-grey", 120, 60, "Matt", "Marble", "Grey",
            "PEI IV", "P2", "Roman Granit", "#8F8E8A", interiorFloor,
            "Motif batuan berlapis, permukaan matt satin untuk dinding dan lantai."),
        RomanTile("G442240", "Adelaide Bone", "adelaide-bone", 40, 40, "Matt", "Salt & Pepper", "Beige",
            "PEI IV", "P1", "Roman Classic", "#E3D9C6", interiorFloor,
            "Keramik 40×40 cm permukaan matt satin untuk lantai interior hunian dan komersial."),
        RomanTile("G447314", "Chrysant Grey", "chrysant-grey", 40, 40, "Matt", "Cement", "Grey",
            "PEI III", "P1", "Roman Classic", "#9E9C97", interiorFloor,
            "Warna homogen lembut terinspirasi batu alam, permukaan matt."),
        RomanTile("G330510", "dBatur Perla", "dbatur-perla", 30, 30, "Structured Matt", "Stone", "Grey",
            "PEI IV", "P4", "Roman Classic", "#B5B2AA", listOf(RoomType.TERAS, RoomType.KAMAR_MANDI),
            "Motif batu alam bertekstur anti-slip untuk taman, garasi, jalan setapak dan area luar."),
        RomanTile("GT332500R", "dBasalt Charcoal", "dbasalt-charcoal", 30, 30, "Structured Matt", "Stone", "Grey",
            "PEI IV", "P5", "Roman Granit", "#5A5A58", listOf(RoomType.TERAS, RoomType.KAMAR_MANDI),
            "Motif batu basal bertekstur anti-slip (P5) untuk area basah dan luar."),
        RomanTile("GT1222216R", "dJepara Oak", "djepara-oak", 120, 20, "Matt", "Wood", "Brown",
            "PEI IV", "P2", "Roman Granit", "#A57A52", listOf(RoomType.RUANG_TAMU, RoomType.KAMAR_TIDUR, RoomType.RUANG_KERJA),
            "Granit motif kayu tropis Indonesia (jati Jepara), bilah 120×20 cm."),
        RomanTile("GT1222215R", "dMerbau Walnut", "dmerbau-walnut", 120, 20, "Matt", "Wood", "Brown",
            "PEI IV", "P2", "Roman Granit", "#6E4B35", listOf(RoomType.RUANG_TAMU, RoomType.KAMAR_TIDUR, RoomType.RUANG_KERJA),
            "Granit motif kayu merbau bernuansa tropis, bilah 120×20 cm."),
    )

    val tiles: List<Product> = romanTiles.map { t ->
        Product(
            id = "ROM-${t.code}",
            name = "${t.category} ${t.name} ${t.widthCm}x${t.lengthCm}",
            brand = "Roman",
            category = Category.KERAMIK_LANTAI,
            surfaceType = SurfaceType.LANTAI,
            price = 0.0,
            unitLabel = "Dus",
            coveragePerUnit = 0.0,
            tileDimensionWidthCm = t.widthCm,
            tileDimensionLengthCm = t.lengthCm,
            piecesPerBox = null,
            colorHex = t.illustrationHex,
            texturePattern = t.design,
            stock = 0,
            barcode = "",
            description = "${t.note} Ukuran ${t.widthCm}×${t.lengthCm} cm, permukaan ${t.surface}, motif ${t.design}, " +
                "warna ${t.officialColor}, ketahanan gores ${t.pei}, ketahanan selip ${t.slip} (data resmi roman.co.id). " +
                "Isi per dus (keping & m²) dan harga: PERLU DIVERIFIKASI. Warna & tekstur di aplikasi adalah " +
                "ilustrasi – bukan produk asli.",
            finishType = t.surface,
            suitableRooms = t.rooms,
            textureAsset = null,
            sku = t.code,
            productUrl = "https://roman.co.id/en/products/${t.slug}",
            assetSource = AssetSources.ROMAN_PRODUCT_DATA,
            assetLicense = AssetSources.romanInfo.license,
        )
    }
}
