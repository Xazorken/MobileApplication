package com.tokobangunan.buildcraft.data.local

import com.tokobangunan.buildcraft.data.model.Category
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.data.model.RoomType
import com.tokobangunan.buildcraft.data.model.SurfaceType

/**
 * Dataset katalog produk awal (Realistic Building Materials & Paint Catalog).
 * Berisi produk cat dan keramik populer di Indonesia lengkap dengan barcode EAN-13,
 * hex color untuk rendering visual AR, dimensi keping, dan daya sebar.
 */
object SeedData {
    val initialProducts: List<Product> = listOf(
        // === KERAMIK LANTAI ===
        Product(
            id = "KRM-001",
            name = "Roman Granit dCastello Bianco 60x60",
            brand = "Roman Granit",
            category = Category.KERAMIK_LANTAI,
            surfaceType = SurfaceType.LANTAI,
            price = 195000.0,
            unitLabel = "Dus",
            coveragePerUnit = 1.44, // 4 keping x (0.6 * 0.6) = 1.44 m2
            tileDimensionWidthCm = 60,
            tileDimensionLengthCm = 60,
            piecesPerBox = 4,
            colorHex = "#F4F1EA",
            texturePattern = "Marble",
            stock = 85,
            barcode = "899275301011",
            description = "Granite tile glazed polished motif marmer carrara putih mewah dengan urat abu-abu halus. Cocok untuk ruang tamu dan kamar tidur utama.",
            finishType = "Glossy Polished",
            suitableRooms = listOf(RoomType.RUANG_TAMU, RoomType.KAMAR_TIDUR)
        ),
        Product(
            id = "KRM-002",
            name = "Milan Ceramics Travertine Beige 40x40",
            brand = "Milan Ceramics",
            category = Category.KERAMIK_LANTAI,
            surfaceType = SurfaceType.LANTAI,
            price = 98000.0,
            unitLabel = "Dus",
            coveragePerUnit = 0.96, // 6 keping x (0.4 * 0.4) = 0.96 m2
            tileDimensionWidthCm = 40,
            tileDimensionLengthCm = 40,
            piecesPerBox = 6,
            colorHex = "#D7C4A5",
            texturePattern = "Granit Speckles",
            stock = 120,
            barcode = "899275301028",
            description = "Keramik lantai motif batu travertine krem natural bertekstur satin halus, tidak licin dan sejuk di kaki.",
            finishType = "Satin Matt",
            suitableRooms = listOf(RoomType.RUANG_TAMU, RoomType.DAPUR, RoomType.TERAS)
        ),
        Product(
            id = "KRM-003",
            name = "Platinum Rustic Stone Grey Anti-Slip 30x30",
            brand = "Platinum Tiles",
            category = Category.KERAMIK_LANTAI,
            surfaceType = SurfaceType.LANTAI,
            price = 78000.0,
            unitLabel = "Dus",
            coveragePerUnit = 0.99, // 11 keping x (0.3 * 0.3) = 0.99 m2
            tileDimensionWidthCm = 30,
            tileDimensionLengthCm = 30,
            piecesPerBox = 11,
            colorHex = "#7D8285",
            texturePattern = "Textured",
            stock = 95,
            barcode = "899275301035",
            description = "Keramik lantai tekstur kasar embos batu alam abu-abu, tahan slip grade R11. Sangat aman untuk kamar mandi basah dan garasi luar.",
            finishType = "Textured Matt",
            suitableRooms = listOf(RoomType.KAMAR_MANDI, RoomType.TERAS)
        ),
        Product(
            id = "KRM-004",
            name = "Mulia Signature Wood Plank Parquet 15x60",
            brand = "Mulia Ceramics",
            category = Category.KERAMIK_LANTAI,
            surfaceType = SurfaceType.LANTAI,
            price = 115000.0,
            unitLabel = "Dus",
            coveragePerUnit = 1.08, // 12 keping x (0.15 * 0.60) = 1.08 m2
            tileDimensionWidthCm = 15,
            tileDimensionLengthCm = 60,
            piecesPerBox = 12,
            colorHex = "#8B5A2B",
            texturePattern = "Wood Grain",
            stock = 64,
            barcode = "899275301042",
            description = "Keramik motif parket kayu jati hangat natural dengan guratan serat kayu 3D. Tampilan kayu asli dengan kemudahan perawatan keramik.",
            finishType = "Matte",
            suitableRooms = listOf(RoomType.KAMAR_TIDUR, RoomType.RUANG_TAMU)
        ),

        // === KERAMIK DINDING ===
        Product(
            id = "KRM-005",
            name = "Roman Glossy Subway White Bevel 10x20",
            brand = "Roman Ceramics",
            category = Category.KERAMIK_DINDING,
            surfaceType = SurfaceType.DINDING,
            price = 145000.0,
            unitLabel = "Dus",
            coveragePerUnit = 1.00, // 50 keping x (0.10 * 0.20) = 1.00 m2
            tileDimensionWidthCm = 10,
            tileDimensionLengthCm = 20,
            piecesPerBox = 50,
            colorHex = "#FAFAFA",
            texturePattern = "Subway Brick",
            stock = 70,
            barcode = "899275301059",
            description = "Keramik dinding subway tile putih mengkilap tepi beveled. Sangat elegan untuk backsplash dapur modern dan dinding shower kamar mandi.",
            finishType = "Glossy Beveled",
            suitableRooms = listOf(RoomType.DAPUR, RoomType.KAMAR_MANDI)
        ),
        Product(
            id = "KRM-006",
            name = "Habitat Marble Wall Calacatta 30x60",
            brand = "Habitat Tiles",
            category = Category.KERAMIK_DINDING,
            surfaceType = SurfaceType.DINDING,
            price = 160000.0,
            unitLabel = "Dus",
            coveragePerUnit = 1.44, // 8 keping x (0.30 * 0.60) = 1.44 m2
            tileDimensionWidthCm = 30,
            tileDimensionLengthCm = 60,
            piecesPerBox = 8,
            colorHex = "#EFEFEF",
            texturePattern = "Marble",
            stock = 50,
            barcode = "899275301066",
            description = "Keramik dinding motif marmer calacatta putih bersih urat abu emas, memberi nuansa hotel bintang lima pada kamar mandi.",
            finishType = "Glossy",
            suitableRooms = listOf(RoomType.KAMAR_MANDI, RoomType.RUANG_TAMU)
        ),

        // === CAT TEMBOK INTERIOR ===
        Product(
            id = "CAT-101",
            name = "Dulux Catylac Interior Putih Salju 5kg",
            brand = "Dulux",
            category = Category.CAT_INTERIOR,
            surfaceType = SurfaceType.DINDING,
            price = 135000.0,
            unitLabel = "Galon 5kg",
            coveragePerUnit = 45.0, // Daya sebar 9-11 m2/kg untuk 1 lapis = ~45 m2/galon
            colorHex = "#F8F9FA",
            texturePattern = "Smooth Matte",
            stock = 140,
            barcode = "899275302018",
            description = "Cat dinding interior formula Chroma Brite Technology menghadirkan warna putih salju terang bersinar, daya tutup tinggi dan minim bau.",
            finishType = "Matt",
            suitableRooms = listOf(RoomType.RUANG_TAMU, RoomType.KAMAR_TIDUR, RoomType.DAPUR)
        ),
        Product(
            id = "CAT-102",
            name = "Nippon Paint Spot-Less Navy Aristocrat 2.5L",
            brand = "Nippon Paint",
            category = Category.CAT_INTERIOR,
            surfaceType = SurfaceType.DINDING,
            price = 210000.0,
            unitLabel = "Galon 2.5L",
            coveragePerUnit = 25.0, // 10-12 m2 per liter 1 lapis
            colorHex = "#1D3557",
            texturePattern = "Satin Luxury",
            stock = 45,
            barcode = "899275302025",
            description = "Cat interior premium anti noda dengan Stain Guard Technology. Noda kopi, saus, krayon dapat dibersihkan hanya dengan lap basah.",
            finishType = "Low Sheen Satin",
            suitableRooms = listOf(RoomType.RUANG_TAMU, RoomType.KAMAR_TIDUR)
        ),
        Product(
            id = "CAT-103",
            name = "Avian Avitex Interior Sage Green Warm 5kg",
            brand = "Avian Brands",
            category = Category.CAT_INTERIOR,
            surfaceType = SurfaceType.DINDING,
            price = 120000.0,
            unitLabel = "Galon 5kg",
            coveragePerUnit = 42.0,
            colorHex = "#8A9A86",
            texturePattern = "Smooth Matte",
            stock = 88,
            barcode = "899275302032",
            description = "Cat tembok interior warna hijau sage menenangkan bernuansa earthy scandinavian. Anti jamur dan ramah lingkungan bebas timbal & merkuri.",
            finishType = "Matt",
            suitableRooms = listOf(RoomType.KAMAR_TIDUR, RoomType.RUANG_TAMU)
        ),
        Product(
            id = "CAT-104",
            name = "Jotun Majestic True Beauty Warm Stone 2.5L",
            brand = "Jotun",
            category = Category.CAT_INTERIOR,
            surfaceType = SurfaceType.DINDING,
            price = 245000.0,
            unitLabel = "Galon 2.5L",
            coveragePerUnit = 26.0,
            colorHex = "#C8B6A6",
            texturePattern = "Velvet Matte",
            stock = 32,
            barcode = "899275302049",
            description = "Cat interior ultra-smooth dengan pigmen warna kaya dan elegan. Menampilkan permukaan dinding mulus tanpa silau pantulan.",
            finishType = "Sheen Velvet",
            suitableRooms = listOf(RoomType.RUANG_TAMU, RoomType.KAMAR_TIDUR)
        ),

        // === CAT TEMBOK EKSTERIOR ===
        Product(
            id = "CAT-201",
            name = "Dulux Weathershield Powerflex Grey Shield 2.5L",
            brand = "Dulux",
            category = Category.CAT_EKSTERIOR,
            surfaceType = SurfaceType.DINDING,
            price = 285000.0,
            unitLabel = "Galon 2.5L",
            coveragePerUnit = 28.0,
            colorHex = "#6C757D",
            texturePattern = "Weather Resistant",
            stock = 60,
            barcode = "899275303015",
            description = "Cat tembok eksterior pelindung cuaca ekstrem tropis. Elastomeric film menutupi retak rambut dan mencegah rembesan air hujan.",
            finishType = "Semi-Gloss",
            suitableRooms = listOf(RoomType.FASAD_LUAR, RoomType.TERAS)
        ),
        Product(
            id = "CAT-202",
            name = "Nippon Weatherbond Modern Terracotta 2.5L",
            brand = "Nippon Paint",
            category = Category.CAT_EKSTERIOR,
            surfaceType = SurfaceType.DINDING,
            price = 260000.0,
            unitLabel = "Galon 2.5L",
            coveragePerUnit = 27.0,
            colorHex = "#B85D43",
            texturePattern = "Weather Shield",
            stock = 40,
            barcode = "899275303022",
            description = "Cat eksterior tangguh dengan Sunproof Technology melawan sinar UV matahari agar warna terracotta tetap cerah dan tidak cepat pudar.",
            finishType = "Matt",
            suitableRooms = listOf(RoomType.FASAD_LUAR, RoomType.TERAS)
        ),

        // === SEMEN INSTAN & GROUT NAT ===
        Product(
            id = "SMN-301",
            name = "MU-408 PowerGrout Semen Nat Putih 1kg",
            brand = "Mortar Utama (MU)",
            category = Category.SEMEN_GROUT,
            surfaceType = SurfaceType.LANTAI,
            price = 18000.0,
            unitLabel = "Bungkus 1kg",
            coveragePerUnit = 4.0, // ~4 m2 per 1kg untuk keramik 60x60
            colorHex = "#F5F5F5",
            texturePattern = "Grout",
            stock = 250,
            barcode = "899275304012",
            description = "Pengisi nat keramik dan granit bermutu tinggi dengan SmartShield Plus anti lumut, anti jamur, dan tidak mudah retak.",
            finishType = "Grout",
            suitableRooms = listOf(RoomType.SEMUA)
        ),
        Product(
            id = "SMN-302",
            name = "MU-400 Perekat Keramik Dinding & Lantai 25kg",
            brand = "Mortar Utama (MU)",
            category = Category.SEMEN_GROUT,
            surfaceType = SurfaceType.LANTAI,
            price = 95000.0,
            unitLabel = "Sak 25kg",
            coveragePerUnit = 5.0, // ~5 m2 per sak 25kg
            colorHex = "#A0A0A0",
            texturePattern = "Adhesive",
            stock = 180,
            barcode = "899275304029",
            description = "Mortar instan perekat keramik tebal 3mm, daya rekat tinggi mencegah keramik terangkat (popping).",
            finishType = "Mortar",
            suitableRooms = listOf(RoomType.SEMUA)
        )
    )
}
