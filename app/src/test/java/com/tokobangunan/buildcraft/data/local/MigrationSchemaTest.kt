package com.tokobangunan.buildcraft.data.local

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Memastikan MIGRATION_2_3 menghasilkan tabel yang sama persis dengan skema Room versi 3
 * (diekspor KSP ke app/schemas). Room memvalidasi skema saat database dibuka; selisih satu kolom
 * saja membuat aplikasi crash setelah update, jadi ini diuji tanpa perangkat.
 */
class MigrationSchemaTest {

    private fun load(version: Int): JsonObject {
        val file = File("schemas/com.tokobangunan.buildcraft.data.local.AppDatabase/$version.json")
        assertTrue("Skema Room v$version belum diekspor: ${file.absolutePath}", file.isFile)
        return JsonParser.parseString(file.readText()).asJsonObject.getAsJsonObject("database")
    }

    private val schema: JsonObject by lazy { load(3) }
    private val schemaV4: JsonObject by lazy { load(4) }

    private fun entity(table: String, db: JsonObject = schema): JsonObject =
        db.getAsJsonArray("entities").map { it.asJsonObject }
            .first { it.get("tableName").asString == table }

    @Test
    fun `schema versions are 3 and 4`() {
        assertEquals(3, schema.get("version").asInt)
        assertEquals(4, schemaV4.get("version").asInt)
    }

    @Test
    fun `product columns added by migration 3 to 4 match the v4 entity`() {
        val v3 = entity("products").getAsJsonArray("fields").map { it.asJsonObject.get("columnName").asString }.toSet()
        val fields = entity("products", schemaV4).getAsJsonArray("fields").map { it.asJsonObject }
            .associateBy { it.get("columnName").asString }
        val added = Migrations.PRODUCT_COLUMNS_ADDED_V4.associateBy { it.substringAfter('`').substringBefore('`') }
        assertEquals(v3 + added.keys, fields.keys)
        added.forEach { (name, definition) ->
            val field = fields.getValue(name)
            assertEquals(name, field.get("affinity").asString, definition.substringAfter("` ").substringBefore(' '))
            assertEquals(name, field.get("notNull")?.asBoolean ?: false, definition.contains("NOT NULL"))
            assertEquals(name, field.get("defaultValue")?.asString, null)
        }
        // Tabel lain tidak berubah di v4 → migrasi cukup ALTER TABLE products.
        listOf("furniture_items", "projects", "cart_items", "orders").forEach { table ->
            assertEquals(table, entity(table).get("createSql").asString, entity(table, schemaV4).get("createSql").asString)
        }
    }

    @Test
    fun `recreated furniture table equals Room create statement`() {
        val roomSql = entity("furniture_items").get("createSql").asString.replace("\${TABLE_NAME}", "furniture_items")
        assertEquals(roomSql, Migrations.CREATE_FURNITURE_V3)
    }

    @Test
    fun `product columns added by migration match the v3 entity`() {
        val fields = entity("products").getAsJsonArray("fields").map { it.asJsonObject }
            .associateBy { it.get("columnName").asString }
        val added = Migrations.PRODUCT_COLUMNS_ADDED_V3.associateBy { it.substringAfter('`').substringBefore('`') }

        // Kolom v3 = kolom v2 (tidak berubah) + kolom yang ditambahkan migrasi, tidak lebih/kurang.
        assertEquals(PRODUCT_COLUMNS_V2 + added.keys, fields.keys)

        added.forEach { (name, definition) ->
            val field = fields.getValue(name)
            assertEquals(name, field.get("affinity").asString, definition.substringAfter("` ").substringBefore(' '))
            // Room hanya menulis "notNull" bila true.
            assertEquals(name, field.get("notNull")?.asBoolean ?: false, definition.contains("NOT NULL"))
            val default = field.get("defaultValue")?.asString
            assertEquals(name, default, definition.substringAfter("DEFAULT ", "").ifEmpty { null })
        }
    }

    private companion object {
        /** Kolom tabel `products` di skema versi 2 (sebelum Fase 2). */
        val PRODUCT_COLUMNS_V2 = setOf(
            "id", "name", "brand", "category", "surfaceType", "price", "unitLabel", "coveragePerUnit",
            "tileDimensionWidthCm", "tileDimensionLengthCm", "piecesPerBox", "colorHex", "texturePattern",
            "stock", "barcode", "description", "finishType", "suitableRoomsRaw"
        )
    }
}
