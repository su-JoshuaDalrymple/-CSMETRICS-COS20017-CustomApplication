package com.example.csmetrics.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.csmetrics.R

val StratumFontFamily = FontFamily(
    Font(resId = R.font.stratumno2_light, weight = FontWeight.Light),
    Font(resId = R.font.stratumno2_regular, weight = FontWeight.Normal),
    Font(resId = R.font.stratumno2_bold, weight = FontWeight.Bold)
)

val Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = StratumFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 64.sp
    ),

    headlineLarge = TextStyle(
        fontFamily = StratumFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 48.sp
    ),

    titleLarge = TextStyle(
        fontFamily = StratumFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 38.sp
    ),

    bodyLarge = TextStyle(
        fontFamily = StratumFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.5.sp
    ),

    bodyMedium = TextStyle(
        fontFamily = StratumFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),

    labelLarge = TextStyle(
        fontFamily = StratumFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp
    )
)