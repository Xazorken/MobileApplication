package com.tokobangunan.buildcraft.data.local

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.tokobangunan.buildcraft.data.model.AssetSources
import com.tokobangunan.buildcraft.data.model.FurnitureCategory
import com.tokobangunan.buildcraft.data.model.FurnitureItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs
import kotlin.math.max

/**
 * Menjaga katalog perabotan tetap "produk nyata": aset ada & ≤ 5 MB, ukuran model 3D cocok
 * dengan dimensi resmi (±2%), pivot di tengah-bawah, atribusi lengkap, dan tidak ada harga karangan.
 * Unit test berjalan dari folder modul `app/`, jadi aset dibaca dari src/main/assets.
 */
class SeedDataAssetsTest {

    private val items = SeedData.initialFurniture
    private val assets = File("src/main/assets")

    @Test
    fun `ids and skus are unique`() {
        assertEquals(items.size, items.map { it.id }.toSet().size)
        assertEquals(items.size, items.map { it.sku }.toSet().size)
    }

    @Test
    fun `every category has at least two real products`() {
        FurnitureCategory.entries.forEach { category ->
            val count = items.count { it.category == category }
            assertTrue("$category hanya punya $count produk", count >= 2)
        }
    }

    @Test
    fun `no invented prices`() {
        items.forEach { item ->
            // ABO & dataset IKEA tidak memuat harga: harga baru boleh ada bila sudah dicek (priceCheckedAt).
            if (item.priceCheckedAt == null) assertFalse(item.name, item.hasVerifiedPrice)
            if (item.price == null) assertNull(item.name, item.priceCheckedAt)
        }
    }

    @Test
    fun `licence, attribution and links are complete`() {
        items.forEach { item ->
            val source = AssetSources.byKey(item.assetSource)
            assertNotNull("${item.name}: sumber aset tidak dikenal", source)
            assertEquals(item.name, source!!.license, item.assetLicense)
            assertTrue(item.name, item.attributionText.orEmpty().contains(source.license))
            assertTrue(item.name, item.productUrl.orEmpty().startsWith("https://"))
            assertEquals(item.name, item.productUrl, item.purchaseLinks.firstOrNull()?.url)
        }
    }

    @Test
    fun `model and thumbnail files exist and stay within budget`() {
        items.forEach { item ->
            val path = item.modelAsset
            assertNotNull("${item.name}: modelAsset kosong", path)
            val model = File(assets, path!!)
            assertTrue("${item.modelAsset} tidak ada", model.isFile)
            assertTrue("${item.modelAsset} > 5 MB", model.length() <= MAX_MODEL_BYTES)
            item.thumbnailAsset?.let { assertTrue("$it tidak ada", File(assets, it).isFile) }
        }
    }

    @Test
    fun `model bounding box matches official dimensions and pivot`() {
        items.forEach { item ->
            val bounds = glbBounds(File(assets, item.modelAsset!!))
            val (min, max) = bounds
            val sizeCm = DoubleArray(3) { (max[it] - min[it]) * 100.0 }
            // Lebar = X, kedalaman = Z, tinggi = Y.
            assertClose(item, "lebar", item.widthCm, sizeCm[0])
            assertClose(item, "kedalaman", item.depthCm, sizeCm[2])
            assertClose(item, "tinggi", item.heightCm, sizeCm[1])
            assertEquals("${item.name}: pusat X", 0.0, (min[0] + max[0]) / 2, PIVOT_TOLERANCE_M)
            if (item.category.mountsOnWall) {
                // Hiasan dinding: sisi belakang di Z = 0, tengah vertikal di Y = 0.
                assertEquals("${item.name}: belakang Z", 0.0, min[2], PIVOT_TOLERANCE_M)
                assertEquals("${item.name}: pusat Y", 0.0, (min[1] + max[1]) / 2, PIVOT_TOLERANCE_M)
            } else {
                assertEquals("${item.name}: alas Y", 0.0, min[1], PIVOT_TOLERANCE_M)
                assertEquals("${item.name}: pusat Z", 0.0, (min[2] + max[2]) / 2, PIVOT_TOLERANCE_M)
            }
        }
    }

    private fun assertClose(item: FurnitureItem, axis: String, officialCm: Int, modelCm: Double) {
        // ±2% sesuai aturan kurasi; minimal 1 cm karena dimensi resmi disimpan sebagai cm bulat.
        val tolerance = max(officialCm * 0.02, 1.0)
        assertTrue(
            "${item.brand} ${item.name}: $axis resmi $officialCm cm vs model %.1f cm".format(modelCm),
            abs(officialCm - modelCm) <= tolerance
        )
    }

    /** Bounding box dunia dari min/max accessor POSITION (wajib menurut spesifikasi glTF 2.0). */
    private fun glbBounds(file: File): Pair<DoubleArray, DoubleArray> {
        val bytes = file.readBytes()
        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        assertEquals("${file.name} bukan GLB", 0x46546C67, buf.getInt(0))          // "glTF"
        val jsonLength = buf.getInt(12)
        assertEquals("${file.name}: chunk pertama harus JSON", 0x4E4F534A, buf.getInt(16))
        val json = JsonParser.parseString(String(bytes, 20, jsonLength, Charsets.UTF_8)).asJsonObject
        val accessors = json.getAsJsonArray("accessors")
        // Pipeline memanggang semua transform node ke geometri, jadi node harus identitas.
        json.getAsJsonArray("nodes")?.forEach { node ->
            val n = node.asJsonObject
            assertFalse("${file.name}: node bertransform", n.has("matrix") || n.has("translation") || n.has("rotation") || n.has("scale"))
        }
        val min = DoubleArray(3) { Double.MAX_VALUE }
        val max = DoubleArray(3) { -Double.MAX_VALUE }
        json.getAsJsonArray("meshes").forEach { mesh ->
            mesh.asJsonObject.getAsJsonArray("primitives").forEach { primitive ->
                val index = (primitive as JsonObject).getAsJsonObject("attributes").get("POSITION").asInt
                val accessor = accessors[index].asJsonObject
                val aMin = accessor.getAsJsonArray("min")
                val aMax = accessor.getAsJsonArray("max")
                for (i in 0..2) {
                    min[i] = minOf(min[i], aMin[i].asDouble)
                    max[i] = maxOf(max[i], aMax[i].asDouble)
                }
            }
        }
        return min to max
    }

    private companion object {
        const val MAX_MODEL_BYTES = 5L * 1024 * 1024
        const val PIVOT_TOLERANCE_M = 0.005
    }
}
