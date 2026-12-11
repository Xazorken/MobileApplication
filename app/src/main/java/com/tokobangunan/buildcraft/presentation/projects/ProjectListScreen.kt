package com.tokobangunan.buildcraft.presentation.projects

import com.tokobangunan.buildcraft.presentation.theme.LightPalette
import com.tokobangunan.buildcraft.presentation.theme.ForestInk
import com.tokobangunan.buildcraft.data.model.FurnitureItem
import com.tokobangunan.buildcraft.presentation.stores.StoreFilter
import com.tokobangunan.buildcraft.presentation.stores.PurchaseLinksSheet
import com.tokobangunan.buildcraft.domain.store.StoreKind
import com.tokobangunan.buildcraft.domain.store.PurchaseLinkBuilder
import com.tokobangunan.buildcraft.domain.store.NearbyStore
import com.tokobangunan.buildcraft.domain.design.RoomSummaryBuilder
import com.tokobangunan.buildcraft.domain.design.DesignKind
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tokobangunan.buildcraft.R
import com.tokobangunan.buildcraft.data.local.entity.ProjectEntity
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.domain.model.PlacedFurniture
import com.tokobangunan.buildcraft.domain.model.PlacedFurnitureTotals
import com.tokobangunan.buildcraft.presentation.ar_preview.components.totalsLabel
import com.tokobangunan.buildcraft.presentation.components.FurnitureImage
import com.tokobangunan.buildcraft.presentation.components.displayName
import com.tokobangunan.buildcraft.presentation.components.priceLabel
import com.tokobangunan.buildcraft.presentation.components.AppChip
import com.tokobangunan.buildcraft.presentation.components.AppIconButton
import com.tokobangunan.buildcraft.presentation.components.AppIcons
import com.tokobangunan.buildcraft.presentation.components.AppTopBar
import com.tokobangunan.buildcraft.presentation.components.IconButtonStyle
import com.tokobangunan.buildcraft.presentation.components.Intents
import com.tokobangunan.buildcraft.presentation.components.MaterialSwatch
import com.tokobangunan.buildcraft.presentation.components.PrimaryButton
import com.tokobangunan.buildcraft.presentation.components.formatRupiah
import com.tokobangunan.buildcraft.presentation.components.formatRupiahShort
import com.tokobangunan.buildcraft.presentation.theme.AppText
import com.tokobangunan.buildcraft.presentation.theme.Canvas
import com.tokobangunan.buildcraft.presentation.theme.Forest
import com.tokobangunan.buildcraft.presentation.theme.ForestSoft
import com.tokobangunan.buildcraft.presentation.theme.GlassFill
import com.tokobangunan.buildcraft.presentation.theme.Radius
import com.tokobangunan.buildcraft.presentation.theme.Sage600
import com.tokobangunan.buildcraft.presentation.theme.Surface
import com.tokobangunan.buildcraft.presentation.theme.TextOnDark
import com.tokobangunan.buildcraft.presentation.theme.TextPrimaryDs
import com.tokobangunan.buildcraft.presentation.theme.TextSecondaryDs
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val idLocale = Locale("in", "ID")

/** Satu desain ruangan = gabungan proyek (material) dengan nama proyek + ruangan yang sama. */
private data class RoomDesign(
    val key: String,
    val projectName: String,
    val roomName: String,
    val lines: List<ProjectEntity>,
) {
    /** Luas ruangan dari baris material (ukuran perabot bukan luas ruangan). */
    val floorAreaM2: Double get() = lines
        .filter { DesignKind.ofCategory(it.productCategory) != DesignKind.PERABOTAN }
        .maxOfOrNull { it.lengthM * it.widthM } ?: 0.0
    val savedAt: Long get() = lines.maxOf { it.createdAt }
    /** Hanya baris berharga terverifikasi yang dijumlahkan (lihat [isPriced]). */
    val total: Double get() = lines.filter { it.isPriced }.sumOf { it.estimatedTotalCost }
    val unpricedCount: Int get() = lines.count { !it.isPriced }
}

/**
 * Baris desain dengan jumlah kemasan & harga terverifikasi. Produk nyata yang harga atau isi
 * kemasannya belum diverifikasi disimpan dengan biaya 0 dan tidak boleh tampil sebagai "Rp 0".
 */
private val ProjectEntity.isPriced: Boolean get() = estimatedTotalCost > 0.0 && unitsRequired > 0

private enum class DesignSection(val title: String, val icon: ImageVector) {
    CAT("CAT DINDING", AppIcons.Paint),
    KERAMIK("KERAMIK", AppIcons.Tiles),
    PERABOTAN("PERABOTAN", AppIcons.Sofa),
    LAINNYA("MATERIAL LAIN", AppIcons.Layers);

    companion object {
        fun of(project: ProjectEntity) = when (DesignKind.ofCategory(project.productCategory)) {
            DesignKind.CAT -> CAT
            DesignKind.KERAMIK -> KERAMIK
            DesignKind.PERABOTAN -> PERABOTAN
            DesignKind.LAINNYA -> LAINNYA
        }
    }
}

@DrawableRes
private fun roomPhoto(roomName: String): Int {
    val n = roomName.lowercase(idLocale)
    return when {
        "tamu" in n || "keluarga" in n -> R.drawable.img_room_living
        "makan" in n || "dapur" in n -> R.drawable.img_room_dining
        else -> R.drawable.img_room_chair
    }
}

/**
 * Desain Ruangan — Figma "07 · Desain Ruangan Saya" (6:486).
 * Ringkasan material per ruangan dari proyek tersimpan (Room) + total estimasi, plus perabot 3D
 * yang ditaruh di layar AR (sesi aplikasi ini) beserta total harganya.
 *
 * @param placedFurniture perabot yang sedang ditaruh di AR; hanya disimpan selama aplikasi terbuka.
 */
@Composable
fun ProjectListScreen(
    viewModel: ProjectViewModel,
    onAddToCart: (List<Pair<ProjectEntity, Product>>) -> Unit,
    onFindInStore: () -> Unit,
    onStartDesign: () -> Unit,
    onBack: () -> Unit,
    placedFurniture: List<PlacedFurniture> = emptyList(),
    onOpenArFurniture: () -> Unit = {},
    /** Fase 7: simpan perabot sesi AR ke desain (baris "Perabotan"). */
    onSaveArFurniture: () -> Unit = {},
    /** Semua perabot katalog — untuk foto & link beli baris perabot tersimpan. */
    furnitureCatalog: List<FurnitureItem> = emptyList(),
    nearbyStores: List<NearbyStore> = emptyList(),
    onNeedStores: (StoreKind) -> Unit = {},
    onOpenStores: (StoreFilter) -> Unit = {},
) {
    val projects by viewModel.projects.collectAsState()
    var buyLine by remember { mutableStateOf<ProjectEntity?>(null) }
    val furnitureById = remember(furnitureCatalog) { furnitureCatalog.associateBy { it.id } }
    // Perabot AR yang belum ada di desain tersimpan → tampilkan kartu sesi dengan tombol Simpan.
    val savedFurnitureIds = remember(projects) {
        projects.filter { DesignKind.ofCategory(it.productCategory) == DesignKind.PERABOTAN }.map { it.productId }.toSet()
    }
    val unsavedPlaced = placedFurniture.filter { it.item.id !in savedFurnitureIds }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val designs = remember(projects) {
        projects.groupBy { "${it.projectName}|${it.roomName}" }
            .map { (key, lines) -> RoomDesign(key, lines.first().projectName, lines.first().roomName, lines) }
            .sortedByDescending { it.savedAt }
    }
    var selectedKey by rememberSaveable { mutableStateOf<String?>(null) }
    val design = designs.firstOrNull { it.key == selectedKey } ?: designs.firstOrNull()

    // Produk katalog per proyek (untuk satuan & tekstur); dimuat lewat ViewModel yang ada.
    val products = remember { mutableStateMapOf<String, Product>() }
    LaunchedEffect(projects) {
        projects.map { it.productId }.distinct().filterNot { it in products }.forEach { id ->
            viewModel.getProductForProject(id)?.let { products[id] = it }
        }
    }

    // Edge-to-edge (targetSdk 37): TotalCard kini berada di atas navigation bar.
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(modifier = Modifier.fillMaxSize().background(Canvas)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = (if (design != null) 170.dp else 24.dp) + navBarBottom)
        ) {
            AppTopBar(title = "Desain Ruangan", onBack = onBack, modifier = Modifier.padding(top = 4.dp)) {
                if (design != null) {
                    AppIconButton(
                        icon = AppIcons.Share, contentDescription = "Bagikan desain",
                        onClick = {
                            Intents.shareText(
                                context,
                                RoomSummaryBuilder.shareText(
                                    "Desain ${design.roomName} — ${design.projectName}",
                                    RoomSummaryBuilder.fromProjects(design.lines),
                                ) { formatRupiah(it) }
                            )
                        },
                        style = IconButtonStyle.Light, size = 42.dp
                    )
                }
            }

            if (design == null) {
                if (unsavedPlaced.isNotEmpty()) {
                    PlacedFurnitureCard(
                        placed = unsavedPlaced,
                        onOpenAr = onOpenArFurniture,
                        onSave = onSaveArFurniture,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
                EmptyState(onStartDesign)
                return@Column
            }

            if (designs.size > 1) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    items(designs, key = { it.key }) { d ->
                        AppChip(
                            label = d.roomName,
                            selected = d.key == design.key,
                            onClick = { selectedKey = d.key }
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                RoomSnapshot(design)
                design.lines.groupBy { DesignSection.of(it) }.toSortedMap().forEach { (section, lines) ->
                    SectionCard(
                        section = section,
                        lines = lines,
                        products = products,
                        furnitureById = furnitureById,
                        onOpenLinks = { line ->
                            buyLine = line
                            onNeedStores(if (section == DesignSection.PERABOTAN) StoreKind.FURNITUR else StoreKind.BAHAN)
                        },
                        onDelete = { project -> scope.launch { viewModel.deleteProject(project) } }
                    )
                }
                if (unsavedPlaced.isNotEmpty()) {
                    PlacedFurnitureCard(placed = unsavedPlaced, onOpenAr = onOpenArFurniture, onSave = onSaveArFurniture)
                }
            }
        }

        buyLine?.let { line ->
            val item = furnitureById[line.productId]
            val product = products[line.productId]
            val links = item?.let(PurchaseLinkBuilder::forFurniture) ?: product?.let(PurchaseLinkBuilder::forProduct).orEmpty()
            PurchaseLinksSheet(
                productName = line.productName,
                links = PurchaseLinkBuilder.rank(links, nearbyStores),
                hasNearbyData = nearbyStores.any { it.chain != null },
                onOpenStores = { onOpenStores(if (item != null) StoreFilter.FURNITUR else StoreFilter.BAHAN) },
                onDismiss = { buyLine = null },
            )
        }

        if (design != null) {
            TotalCard(
                design = design,
                onFindInStore = onFindInStore,
                onAddToCart = {
                    val pairs = design.lines
                        .filter { it.isPriced }
                        .mapNotNull { p -> products[p.productId]?.takeIf { it.hasVerifiedPrice }?.let { p to it } }
                    if (pairs.isNotEmpty()) onAddToCart(pairs)
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
            )
        }
    }
}


@Composable
private fun RoomSnapshot(design: RoomDesign) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(170.dp)
            .clip(RoundedCornerShape(24.dp))
    ) {
        Image(
            painter = painterResource(roomPhoto(design.roomName)),
            contentDescription = "Foto ruangan ${design.roomName}",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
                .clip(RoundedCornerShape(Radius.lg))
                .background(GlassFill.copy(alpha = 0.45f))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(design.roomName, style = AppText.DisplayM, color = TextOnDark, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val date = SimpleDateFormat("d MMM yyyy", idLocale).format(Date(design.savedAt))
            Text(
                // Desain dari AR menyimpan luas bidang, bukan panjang × lebar ruangan.
                if (design.floorAreaM2 > 0) String.format(idLocale, "%.1f m² • disimpan %s", design.floorAreaM2, date)
                else "Luas dari AR • disimpan $date",
                style = AppText.Caption,
                color = TextOnDark
            )
        }
    }
}

@Composable
private fun SectionCard(
    section: DesignSection,
    lines: List<ProjectEntity>,
    products: Map<String, Product>,
    furnitureById: Map<String, FurnitureItem>,
    onOpenLinks: (ProjectEntity) -> Unit,
    onDelete: (ProjectEntity) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.xl))
            .background(Surface)
            .padding(start = 14.dp, end = 4.dp, top = 14.dp, bottom = 6.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(section.icon, contentDescription = null, tint = Sage600, modifier = Modifier.size(14.dp))
            Text(section.title, style = AppText.Caption, color = Sage600)
        }
        lines.forEach { line ->
            val product = products[line.productId]
            val furniture = furnitureById[line.productId]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(Radius.md))
                    // Fase 7: ketuk baris → link beli resmi + toko terdekat.
                    .clickable(role = Role.Button, onClickLabel = "Lihat link beli ${line.productName}") { onOpenLinks(line) },
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(40.dp).clip(RoundedCornerShape(Radius.sm))) {
                    if (furniture != null) {
                        FurnitureImage(item = furniture, modifier = Modifier.size(40.dp), iconSize = 18.dp)
                    } else {
                        MaterialSwatch(
                            colorHex = line.colorHex,
                            texturePattern = product?.texturePattern,
                            isTile = section == DesignSection.KERAMIK
                        )
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(line.productName, style = AppText.LabelM, color = TextPrimaryDs, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    val unit = product?.unitLabel?.lowercase(idLocale) ?: if (furniture != null) "buah" else "unit"
                    Text(
                        if (line.isPriced) "${line.unitsRequired} $unit × ${formatRupiah(line.unitPrice)}"
                        else line.notes.substringBefore(" | ").ifBlank { "Harga/kemasan perlu diverifikasi" },
                        style = AppText.Caption, color = TextSecondaryDs, maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    if (line.isPriced) formatRupiahShort(line.estimatedTotalCost) else "Cek harga",
                    style = AppText.LabelM,
                    color = if (line.isPriced) TextPrimaryDs else TextSecondaryDs
                )
                AppIconButton(
                    icon = AppIcons.Trash,
                    contentDescription = "Hapus ${line.productName}",
                    onClick = { onDelete(line) },
                    style = IconButtonStyle.Light,
                    size = 32.dp,
                    iconSize = 16.dp,
                    tint = TextSecondaryDs,
                    modifier = Modifier
                )
            }
        }
    }
}

/**
 * Perabot yang ditaruh di AR: foto, merek, nama, dimensi, harga per item, dan total. Harga yang
 * belum diverifikasi tidak ikut dijumlahkan (ditandai "perlu dicek").
 */
@Composable
private fun PlacedFurnitureCard(
    placed: List<PlacedFurniture>,
    onOpenAr: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val totals = PlacedFurnitureTotals.of(placed)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.xl))
            .background(Surface)
            .padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(AppIcons.Sofa, contentDescription = null, tint = Sage600, modifier = Modifier.size(14.dp))
            Text("Perabot di AR • belum disimpan", style = AppText.Caption, color = Sage600, modifier = Modifier.weight(1f))
            Text(
                "Buka AR",
                style = AppText.LabelM,
                color = ForestInk,
                modifier = Modifier
                    .clip(Radius.Pill)
                    .clickable(role = Role.Button, onClickLabel = "Buka perabot di AR", onClick = onOpenAr)
                    .padding(horizontal = 12.dp, vertical = 14.dp)
            )
            Text(
                "Simpan",
                style = AppText.LabelM,
                color = ForestInk,
                modifier = Modifier
                    .clip(Radius.Pill)
                    .clickable(role = Role.Button, onClickLabel = "Simpan perabot ke desain", onClick = onSave)
                    .padding(horizontal = 12.dp, vertical = 14.dp)
            )
        }
        placed.forEach { p ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FurnitureImage(item = p.item, modifier = Modifier.size(40.dp).clip(RoundedCornerShape(Radius.sm)), iconSize = 18.dp)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        "${p.item.brand} ${p.item.displayName()}",
                        style = AppText.LabelM, color = TextPrimaryDs, maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    Text(p.item.dimensionLabel, style = AppText.Caption, color = TextSecondaryDs, maxLines = 1)
                }
                Text(
                    p.item.priceLabel(short = true),
                    style = AppText.LabelM,
                    color = if (p.item.hasVerifiedPrice) TextPrimaryDs else TextSecondaryDs,
                    maxLines = 1
                )
            }
        }
        Text(totalsLabel(totals), style = AppText.Caption, color = TextSecondaryDs)
    }
}

@Composable
private fun TotalCard(
    design: RoomDesign,
    onFindInStore: () -> Unit,
    onAddToCart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Forest)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Total estimasi", style = AppText.Caption, color = TextOnDark)
                if (design.unpricedCount < design.lines.size) {
                    Text(formatRupiahShort(design.total), style = AppText.DisplayL, color = TextOnDark)
                } else {
                    Text("Harga perlu diverifikasi", style = AppText.TitleM, color = TextOnDark)
                }
                if (design.unpricedCount > 0 && design.unpricedCount < design.lines.size) {
                    Text("+${design.unpricedCount} item belum berharga", style = AppText.Caption, color = TextOnDark)
                }
            }
            val categories = design.lines.map { DesignSection.of(it) }.distinct().size
            Text("${design.lines.size} item • $categories kategori", style = AppText.Caption, color = TextOnDark)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PillOnDark(
                // Di atas kartu forest: pil putih + teks hijau tua di semua tema (kontras tetap).
                label = "Cari di Toko", icon = AppIcons.MapPin, fill = TextOnDark, content = LightPalette.forest,
                onClick = onFindInStore, modifier = Modifier.weight(1f)
            )
            PillOnDark(
                label = "Ke Keranjang", icon = AppIcons.Bag, fill = ForestSoft, content = TextOnDark,
                onClick = onAddToCart, modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun PillOnDark(
    label: String,
    icon: ImageVector,
    fill: Color,
    content: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(Radius.Pill)
            .background(fill)
            .clickable(role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(16.dp))
        Text(label, style = AppText.LabelM, color = content, maxLines = 1)
    }
}

@Composable
private fun EmptyState(onStartDesign: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Belum ada desain", style = AppText.DisplayL, color = ForestInk, textAlign = TextAlign.Center)
        Text(
            "Cat dinding, pasang keramik, atau taruh perabot di AR, lalu simpan lewat ikon ringkasan " +
                "di kanan atas layar AR. Hasil Estimator juga bisa disimpan sebagai proyek.",
            style = AppText.BodyS, color = TextSecondaryDs, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(4.dp))
        PrimaryButton(label = "Mulai Desain di AR", onClick = onStartDesign, icon = AppIcons.Cube)
    }
}
