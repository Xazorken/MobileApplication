package com.tokobangunan.buildcraft.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tokobangunan.buildcraft.R
import com.tokobangunan.buildcraft.data.model.FurnitureItem
import com.tokobangunan.buildcraft.data.model.Product
import com.tokobangunan.buildcraft.presentation.theme.Sage50

/**
 * Foto Figma per jenis perabotan (data IKEA tidak punya gambar).
 * null = tidak ada foto yang cocok → tampilkan swatch warna.
 */
@DrawableRes
fun furniturePhotoRes(item: FurnitureItem): Int? {
    val t = item.type.lowercase()
    return when {
        "sofa" in t -> R.drawable.img_sofa_grey
        "chair" in t || "kursi" in t -> R.drawable.img_armchair_boucle
        "table" in t || "meja" in t || "desk" in t -> R.drawable.img_coffee_table_oak
        else -> null
    }
}

/** Bagian tipe dalam bahasa Indonesia: "Wing chair (Kursi Berlengan)" → "Kursi Berlengan". */
fun FurnitureItem.typeLabel(): String =
    Regex("\\(([^)]+)\\)").find(type)?.groupValues?.get(1) ?: type

/** Nama tampilan perabotan: "STRANDMON" → "Strandmon". */
fun FurnitureItem.displayName(): String =
    name.lowercase().replaceFirstChar { it.uppercase() }

@Composable
fun FurnitureImage(item: FurnitureItem, modifier: Modifier = Modifier, iconSize: Dp = 40.dp) {
    val res = furniturePhotoRes(item)
    if (res != null) {
        Image(
            painter = painterResource(res),
            contentDescription = item.displayName(),
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
    } else {
        Box(
            modifier = modifier.fillMaxSize().background(Sage50),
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
