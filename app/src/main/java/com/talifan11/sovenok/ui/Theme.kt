package com.talifan11.sovenok.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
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

val Nunito = FontFamily(
    Font(R.font.nunito_regular, FontWeight.Normal),
    Font(R.font.nunito_semibold, FontWeight.SemiBold),
    Font(R.font.nunito_bold, FontWeight.Bold),
    Font(R.font.nunito_extrabold, FontWeight.ExtraBold),
    Font(R.font.nunito_black, FontWeight.Black)
)

object Txt {
    private fun style(size: Float, weight: FontWeight, color: Color, line: Float) = TextStyle(
        fontFamily = Nunito,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = line.sp,
        color = color
    )

    val brand = style(20f, FontWeight.Black, Paper.ink, 22f).copy(letterSpacing = (-0.3).sp)
    val title = style(23f, FontWeight.Black, Paper.ink, 26f).copy(letterSpacing = (-0.4).sp)
    val screen = style(16.5f, FontWeight.Black, Paper.ink, 19f)
    val section = style(14f, FontWeight.Black, Paper.ink, 17f)
    val body = style(12.5f, FontWeight.Bold, Paper.ink, 17f)
    val bodySoft = style(11.5f, FontWeight.Bold, Paper.muted, 16f)
    val small = style(10.5f, FontWeight.Bold, Paper.muted, 14f)
    val micro = style(9f, FontWeight.ExtraBold, Paper.muted, 11f)
    val caps = style(9f, FontWeight.Black, Paper.muted, 11f).copy(letterSpacing = 0.9.sp)
}
