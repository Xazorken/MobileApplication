package com.tokobangunan.buildcraft.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.tokobangunan.buildcraft.R
import com.tokobangunan.buildcraft.data.model.FurnitureItem
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.presentation.theme.Sage50

/** Label kategori dalam bahasa Indonesia, mis. "Meja Kopi & Samping". */
fun FurnitureItem.typeLabel(): String = category.displayName

/** Nama tampilan perabotan: "Andover Modern Sofa"; nama huruf besar (mis. "EKET") dirapikan → "Eket". */
fun FurnitureItem.displayName(): String =
    if (name.any { it.isLowerCase() }) name else name.lowercase().replaceFirstChar { it.uppercase() }

/** Nama lengkap dengan merek, mis. "Stone & Beam Andover Modern Sofa" / "IKEA EKET". */
fun FurnitureItem.fullName(): String = "$brand $name"

/** Harga untuk UI; harga yang belum diverifikasi tidak pernah ditampilkan sebagai angka. */
fun FurnitureItem.priceLabel(short: Boolean = false): String {
    val p = price
    return when {
        p == null || priceCheckedAt == null -> if (short) "Cek harga" else "Harga perlu diverifikasi"
        short -> formatRupiahShort(p, withPrefix = false)
        else -> formatRupiah(p)
    }
}

/**
 * Foto katalog produk asli dari assets/thumbnails (Coil, dimuat di luar main thread).
 * Tanpa foto (mis. dataset IKEA yang fotonya tidak berlisensi) → swatch warna + ikon kategori,
 * bukan foto produk lain, agar tidak menyesatkan.
 */
@Composable
fun FurnitureImage(item: FurnitureItem, modifier: Modifier = Modifier, iconSize: Dp = 40.dp) {
    val asset = item.thumbnailAsset
    if (asset != null) {
        AsyncImage(
            model = "file:///android_asset/$asset",
            contentDescription = "Foto produk ${item.fullName()}",
            contentScale = ContentScale.Fit,
            modifier = modifier.fillMaxSize().background(Color.White).padding(4.dp)
        )
    } else {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Sage50)
                .semantics { contentDescription = "${item.typeLabel()} ${item.fullName()}, foto belum tersedia" },
            contentAlignment = Alignment.Center
        ) {
            Box(
                Modifier.size(iconSize + 24.dp).background(parseHexColor(item.colorHex), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(AppIcons.Sofa, contentDescription = null, tint = Color.White, modifier = Modifier.size(iconSize))
            }
        }
    }
}

/** Swatch material (cat/keramik) — produk katalog tidak punya foto. */
@Composable
fun ProductSwatch(product: Product, modifier: Modifier = Modifier) {
    MaterialSwatch(
        colorHex = product.colorHex,
        texturePattern = product.texturePattern,
        isTile = product.tileDimensionWidthCm != null,
        modifier = modifier
    )
}

/**
 * Swatch warna + tekstur. Pola "Marble" memakai tekstur Figma (tex_marble_white) yang diwarnai
 * tipis dengan [colorHex]; keramik diberi garis nat.
 */
@Composable
fun MaterialSwatch(
    colorHex: String,
    texturePattern: String?,
    isTile: Boolean,
    modifier: Modifier = Modifier,
) {
    val base = parseHexColor(colorHex)
    Box(modifier = modifier.fillMaxSize().background(base), contentAlignment = Alignment.Center) {
        val texture = when {
            texturePattern?.contains("marble", ignoreCase = true) == true -> R.drawable.tex_marble_white to 0.85f
            texturePattern?.contains("wood", ignoreCase = true) == true -> R.drawable.tex_oak_plank to 0.9f
            else -> null
        }
        if (texture != null) {
            Image(
                painter = painterResource(texture.first),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = texture.second,
                modifier = Modifier.fillMaxSize()
            )
        }
        if (isTile) TileGridOverlay(Modifier.fillMaxSize(), cells = 2)
    }
}
