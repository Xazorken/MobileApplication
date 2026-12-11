package com.tokobangunan.buildcraft.domain.design

import com.tokobangunan.buildcraft.data.local.entity.ProjectEntity
import com.tokobangunan.buildcraft.data.model.FurnitureItem
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.domain.calculator.MaterialEstimatorEngine
import java.util.Locale

/** Kategori baris "Desain Ruangan Saya" (Fase 7): tiga aset AR + material lain dari Estimator. */
enum class DesignKind(val title: String) {
    CAT("Cat dinding"),
    KERAMIK("Keramik lantai"),
    PERABOTAN("Perabotan"),
    LAINNYA("Material lain");

    companion object {
        /** Nilai `productCategory` untuk perabot yang disimpan sebagai baris proyek. */
        const val FURNITURE_CATEGORY = "Perabotan"

        fun ofCategory(category: String): DesignKind = when {
            category.startsWith("Cat", ignoreCase = true) -> CAT
            category.startsWith("Keramik", ignoreCase = true) -> KERAMIK
            category.equals(FURNITURE_CATEGORY, ignoreCase = true) -> PERABOTAN
            else -> LAINNYA
        }
    }
}

/**
 * Satu baris ringkasan. [cost] null = harga atau isi kemasan belum diverifikasi → tidak dijumlahkan
 * dan tidak pernah ditampilkan sebagai "Rp 0".
 */
data class SummaryLine(
    val kind: DesignKind,
    val id: String,
    val name: String,
    val detail: String,
    val cost: Double?,
    val colorHex: String,
)

data class RoomSummary(val lines: List<SummaryLine>) {
    val total: Double get() = lines.sumOf { it.cost ?: 0.0 }
    val pricedCount: Int get() = lines.count { it.cost != null }
    val unpricedCount: Int get() = lines.count { it.cost == null }
    val isEmpty: Boolean get() = lines.isEmpty()
    fun of(kind: DesignKind): List<SummaryLine> = lines.filter { it.kind == kind }
}

object RoomSummaryBuilder {
    private val id = Locale.forLanguageTag("id-ID")

    /**
     * Ringkasan sesi AR: dinding yang dicat (per warna), lantai berkeramik, dan perabot yang
     * ditaruh. Kebutuhan liter/keping dihitung dari luas AR dengan data resmi produk.
     */
    fun fromArSession(
        paint: List<Pair<Product, Double>>,
        floor: Pair<Product, Double>?,
        tileWastePercent: Double,
        furniture: List<FurnitureItem>,
    ): RoomSummary {
        val lines = buildList {
            paint.filter { it.second > 0 }.forEach { (p, area) ->
                val est = MaterialEstimatorEngine.calculatePaintForArea(p, area)
                val litres = est.litersRequired?.let { " • ±" + fmt1(it) + " liter (${est.coats} lapis)" } ?: ""
                add(
                    SummaryLine(
                        DesignKind.CAT, p.id, p.name, "${fmt1(area)} m² dinding$litres",
                        est.takeIf { it.unitsKnown && it.priceVerified && it.estimatedTotalCost > 0 }?.estimatedTotalCost,
                        p.colorHex,
                    )
                )
            }
            floor?.takeIf { it.second > 0 }?.let { (p, area) ->
                val est = MaterialEstimatorEngine.calculateTileForArea(p, area, tileWastePercent)
                val pieces = est.piecesRequired?.let { " • $it keping" } ?: ""
                add(
                    SummaryLine(
                        DesignKind.KERAMIK, p.id, p.name,
                        "${fmt1(area)} m² lantai (+${tileWastePercent.toInt()}%)$pieces",
                        est.takeIf { it.unitsKnown && it.priceVerified && it.estimatedTotalCost > 0 }?.estimatedTotalCost,
                        p.colorHex,
                    )
                )
            }
            furniture.groupBy { it.id }.values.forEach { same ->
                val item = same.first()
                val count = same.size
                add(
                    SummaryLine(
                        DesignKind.PERABOTAN, item.id, "${item.brand} ${item.name}",
                        (if (count > 1) "$count × " else "") + "${item.widthCm} × ${item.depthCm} × ${item.heightCm} cm",
                        item.price?.takeIf { item.hasVerifiedPrice }?.times(count),
                        item.colorHex,
                    )
                )
            }
        }
        return RoomSummary(lines)
    }

    /** Ringkasan dari baris proyek tersimpan (Room). */
    fun fromProjects(lines: List<ProjectEntity>): RoomSummary = RoomSummary(
        lines.map { p ->
            SummaryLine(
                kind = DesignKind.ofCategory(p.productCategory),
                id = p.productId,
                name = p.productName,
                detail = p.notes.substringBefore(" | "),
                cost = p.estimatedTotalCost.takeIf { it > 0.0 && p.unitsRequired > 0 },
                colorHex = p.colorHex,
            )
        }
    )

    /**
     * Perabot AR → baris proyek (tanpa migrasi Room: memakai kolom yang ada). Satu baris per produk;
     * jumlah = berapa kali ditaruh. Harga belum diverifikasi disimpan 0 (ditampilkan "Cek harga").
     */
    fun furnitureProjects(furniture: List<FurnitureItem>, projectName: String, roomName: String, now: Long): List<ProjectEntity> =
        furniture.groupBy { it.id }.values.map { same ->
            val item = same.first()
            val verifiedPrice = item.price?.takeIf { item.hasVerifiedPrice } ?: 0.0
            ProjectEntity(
                projectName = projectName,
                roomName = roomName,
                roomType = item.roomCategory.displayName,
                lengthM = item.widthCm / 100.0,
                widthM = item.depthCm / 100.0,
                heightM = item.heightCm / 100.0,
                productId = item.id,
                productName = "${item.brand} ${item.name}",
                productCategory = DesignKind.FURNITURE_CATEGORY,
                surfaceType = "Lantai",
                colorHex = item.colorHex,
                grossAreaM2 = 0.0,
                unitsRequired = same.size,
                unitPrice = verifiedPrice,
                estimatedTotalCost = verifiedPrice * same.size,
                notes = "${same.size} × ${item.widthCm} × ${item.depthCm} × ${item.heightCm} cm" +
                    if (verifiedPrice == 0.0) " | harga perlu diverifikasi" else "",
                createdAt = now,
            )
        }

    /** Teks untuk dibagikan (WhatsApp, dsb.): per kategori + total terverifikasi. */
    fun shareText(title: String, summary: RoomSummary, formatRupiah: (Double) -> String): String = buildString {
        appendLine(title)
        DesignKind.entries.forEach { kind ->
            val lines = summary.of(kind)
            if (lines.isEmpty()) return@forEach
            appendLine()
            appendLine(kind.title.uppercase(id))
            lines.forEach { l ->
                append("• ${l.name}")
                if (l.detail.isNotBlank()) append(" — ${l.detail}")
                appendLine(l.cost?.let { ": ${formatRupiah(it)}" } ?: ": harga perlu diverifikasi")
            }
        }
        appendLine()
        append("Total estimasi: ${formatRupiah(summary.total)}")
        if (summary.unpricedCount > 0) append(" (+${summary.unpricedCount} item belum berharga)")
    }

    private fun fmt1(v: Double) = String.format(id, "%.1f", v)
}
