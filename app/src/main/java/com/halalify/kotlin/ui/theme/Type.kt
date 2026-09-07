package com.halalify.kotlin.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.halalify.kotlin.R

/**
 * Outfit — a geometric humanist sans used for headings and prominent labels.
 * Body and small labels stay on the platform default for maximum legibility at
 * small sizes and under Dynamic Type scaling.
 */
private val Outfit = FontFamily(
    Font(R.font.outfit_regular, FontWeight.Normal),
    Font(R.font.outfit_medium, FontWeight.Medium),
    Font(R.font.outfit_semibold, FontWeight.SemiBold),
    Font(R.font.outfit_bold, FontWeight.Bold),
)

private val base = Typography()

/**
 * Halalify type scale. Display/title/large-label roles use Outfit with slightly
 * tightened tracking; text roles keep the default family and inherit MD3 metrics.
 */
internal val HalalifyTypography: Typography = base.copy(
    titleLarge = base.titleLarge.copy(
        fontFamily = Outfit,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.2).sp,
    ),
    titleMedium = base.titleMedium.copy(
        fontFamily = Outfit,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.1).sp,
    ),
    titleSmall = base.titleSmall.copy(
        fontFamily = Outfit,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodyLarge = base.bodyLarge.copy(
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    bodyMedium = base.bodyMedium.copy(
        fontSize = 14.sp,
        lineHeight = 21.sp,
    ),
    bodySmall = base.bodySmall.copy(
        fontSize = 13.sp,
        lineHeight = 19.sp,
    ),
    labelLarge = base.labelLarge.copy(
        fontFamily = Outfit,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.1.sp,
    ),
    labelMedium = base.labelMedium.copy(
        fontFamily = Outfit,
        fontWeight = FontWeight.SemiBold,
    ),
    labelSmall = base.labelSmall.copy(
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.6.sp,
    ),
)

/** Extra style for the hero status headline — not part of the MD3 role set. */
internal val HeroHeadline: TextStyle = TextStyle(
    fontFamily = Outfit,
    fontWeight = FontWeight.Bold,
    fontSize = 24.sp,
    lineHeight = 30.sp,
    letterSpacing = (-0.4).sp,
)
