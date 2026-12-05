package com.tokobangunan.buildcraft.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.tokobangunan.buildcraft.R

// Kedua font adalah variable font (Google Fonts, OFL). minSdk 26 → FontVariation didukung.
@OptIn(ExperimentalTextApi::class)
private fun variableFont(resId: Int, weight: FontWeight) = Font(
    resId = resId,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight))
)

/** Plus Jakarta Sans — teks UI. */
val PlusJakartaSans = FontFamily(
    variableFont(R.font.plus_jakarta_sans, FontWeight.Normal),
    variableFont(R.font.plus_jakarta_sans, FontWeight.Medium),
    variableFont(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    variableFont(R.font.plus_jakarta_sans, FontWeight.Bold),
)

/** Cormorant Garamond — judul display. */
val CormorantGaramond = FontFamily(
    variableFont(R.font.cormorant_garamond, FontWeight.Medium),
    variableFont(R.font.cormorant_garamond, FontWeight.SemiBold),
    variableFont(R.font.cormorant_garamond, FontWeight.Bold),
)

/** letterSpacing Figma dalam px → em relatif terhadap ukuran font. */
private fun tracking(px: Float, sizePx: Float) = (px / sizePx).em

// ---- Text style Figma (nama sama persis dengan style di Figma) ----
object AppText {
    /** Display/XL — Cormorant SemiBold 40/44, -0.5 */
    val DisplayXL = TextStyle(
        fontFamily = CormorantGaramond, fontWeight = FontWeight.SemiBold,
        fontSize = 40.sp, lineHeight = 44.sp, letterSpacing = tracking(-0.5f, 40f)
    )

    /** Display/L — Cormorant SemiBold 30/34, -0.3 */
    val DisplayL = TextStyle(
        fontFamily = CormorantGaramond, fontWeight = FontWeight.SemiBold,
        fontSize = 30.sp, lineHeight = 34.sp, letterSpacing = tracking(-0.3f, 30f)
    )

    /** Display/M — Cormorant Medium 24/28 */
    val DisplayM = TextStyle(
        fontFamily = CormorantGaramond, fontWeight = FontWeight.Medium,
        fontSize = 24.sp, lineHeight = 28.sp
    )

    /** Title/M — Jakarta Bold 17/24, -0.2 */
    val TitleM = TextStyle(
        fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold,
        fontSize = 17.sp, lineHeight = 24.sp, letterSpacing = tracking(-0.2f, 17f)
    )

    /** Title/S — Jakarta SemiBold 15/20, -0.1 */
    val TitleS = TextStyle(
        fontFamily = PlusJakartaSans, fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp, lineHeight = 20.sp, letterSpacing = tracking(-0.1f, 15f)
    )

    /** Label/M — Jakarta SemiBold 13/16 */
    val LabelM = TextStyle(
        fontFamily = PlusJakartaSans, fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp, lineHeight = 16.sp
    )

    /** Body/S — Jakarta Medium 12/16 */
    val BodyS = TextStyle(
        fontFamily = PlusJakartaSans, fontWeight = FontWeight.Medium,
        fontSize = 12.sp, lineHeight = 16.sp
    )

    /** Caption — Jakarta Medium 11/14, +0.2 */
    val Caption = TextStyle(
        fontFamily = PlusJakartaSans, fontWeight = FontWeight.Medium,
        fontSize = 11.sp, lineHeight = 14.sp, letterSpacing = tracking(0.2f, 11f)
    )
}

// Pemetaan ke slot Material 3 supaya komponen M3 bawaan ikut memakai font baru.
val Typography = Typography(
    displayLarge = AppText.DisplayXL,
    displayMedium = AppText.DisplayL,
    displaySmall = AppText.DisplayM,
    headlineLarge = AppText.DisplayL,
    headlineMedium = AppText.DisplayM,
    headlineSmall = AppText.TitleM,
    titleLarge = AppText.TitleM,
    titleMedium = AppText.TitleS,
    titleSmall = AppText.LabelM,
    bodyLarge = AppText.TitleS.copy(fontWeight = FontWeight.Normal),
    bodyMedium = AppText.LabelM.copy(fontWeight = FontWeight.Medium),
    bodySmall = AppText.BodyS,
    labelLarge = AppText.LabelM,
    labelMedium = AppText.BodyS,
    labelSmall = AppText.Caption,
)
