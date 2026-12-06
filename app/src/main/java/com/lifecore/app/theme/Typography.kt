package com.lifecore.app.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * The platform sans-serif on Android resolves to a Persian-capable font on
 * supported OEM images. No network fonts are used, keeping the app fully offline.
 */
fun lifeCoreTypography(): Typography {
    val base = FontFamily.SansSerif
    val display = TextStyle(
        fontFamily = base,
        fontWeight = FontWeight.Light,
        fontSize = 40.sp,
        lineHeight = 52.sp,
    )
    val headline = TextStyle(
        fontFamily = base,
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp,
        lineHeight = 36.sp,
    )
    val title = TextStyle(
        fontFamily = base,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 28.sp,
    )
    val body = TextStyle(
        fontFamily = base,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 25.sp,
    )
    val label = TextStyle(
        fontFamily = base,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 20.sp,
    )
    return Typography(
        displayLarge = display,
        displayMedium = display.copy(fontSize = 32.sp, lineHeight = 44.sp),
        displaySmall = display.copy(fontSize = 28.sp, lineHeight = 38.sp),
        headlineLarge = headline,
        headlineMedium = headline.copy(fontSize = 23.sp),
        headlineSmall = headline.copy(fontSize = 20.sp),
        titleLarge = title.copy(fontSize = 20.sp),
        titleMedium = title,
        titleSmall = title.copy(fontSize = 16.sp),
        bodyLarge = body.copy(fontSize = 16.sp),
        bodyMedium = body,
        bodySmall = body.copy(fontSize = 13.sp, lineHeight = 21.sp),
        labelLarge = label.copy(fontSize = 14.sp),
        labelMedium = label,
        labelSmall = label.copy(fontSize = 11.sp),
    )
}