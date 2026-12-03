package com.talifan11.sovenok.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.talifan11.sovenok.R

object Paper {
    val bg = Color(0xFFF7EFDF)
    val paper = Color(0xFFFFFAF0)
    val card = Color(0xFFFFFDF6)
    val line = Color(0xFFEADFC9)
    val line2 = Color(0xFFF0E5D2)
    val ink = Color(0xFF33271F)
    val ink2 = Color(0xFF4A3A2B)
    val muted = Color(0xFF887863)
    val muted2 = Color(0xFF9B8A73)
    val green = Color(0xFF4F6F52)
    val greenDark = Color(0xFF3D5A40)
    val moss = Color(0xFF7C956B)
    val sage = Color(0xFFE9F2E3)
    val gold = Color(0xFFF2B33D)
    val goldDark = Color(0xFFD99522)
    val amber = Color(0xFFF8E9C9)
    val orange = Color(0xFFE0763C)
    val clay = Color(0xFFB4553A)
    val clayBg = Color(0xFFF7E3D9)
    val dark = Color(0xFF28211B)
    val hintBg = Color(0xFFFDF5E5)
    val dim = Color(0xFF8F806B)
}

@OptIn(ExperimentalTextApi::class)
private fun variableFont(res: Int, weight: Int, axis: Int = weight) = Font(
    resId = res,
    weight = FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(axis))
)

val Comfortaa = FontFamily(
    variableFont(R.font.comfortaa, 400),
    variableFont(R.font.comfortaa, 500),
    variableFont(R.font.comfortaa, 600),
    variableFont(R.font.comfortaa, 700),
    variableFont(R.font.comfortaa, 800, 700),
    variableFont(R.font.comfortaa, 900, 700)
)

val GolosText = FontFamily(
    variableFont(R.font.golos_text, 400),
    variableFont(R.font.golos_text, 500),
    variableFont(R.font.golos_text, 600),
    variableFont(R.font.golos_text, 700),
    variableFont(R.font.golos_text, 800),
    variableFont(R.font.golos_text, 900)
)

object Txt {
    private fun display(size: Float, weight: FontWeight, color: Color, line: Float) = TextStyle(
        fontFamily = Comfortaa,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = line.sp,
        color = color
    )

    private fun text(size: Float, weight: FontWeight, color: Color, line: Float) = TextStyle(
        fontFamily = GolosText,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = line.sp,
        color = color
    )

    val brand = display(20f, FontWeight.Black, Paper.ink, 23f).copy(letterSpacing = (-0.2).sp)
    val title = display(23f, FontWeight.Black, Paper.ink, 27f).copy(letterSpacing = (-0.3).sp)
    val screen = display(16.5f, FontWeight.Black, Paper.ink, 20f)
    val section = display(14f, FontWeight.Black, Paper.ink, 18f)
    val body = text(12.5f, FontWeight.SemiBold, Paper.ink, 17f)
    val bodySoft = text(11.5f, FontWeight.Medium, Paper.muted, 16f)
    val small = text(10.5f, FontWeight.Medium, Paper.muted, 14f)
    val micro = text(9f, FontWeight.SemiBold, Paper.muted, 11f)
    val caps = text(9f, FontWeight.Bold, Paper.muted, 11f).copy(letterSpacing = 0.9.sp)
}
