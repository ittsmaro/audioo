package com.github.anrimian.musicplayer.ui.ios.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.anrimian.musicplayer.R

/**
 * The single source of type, spacing, radius, colour and motion for the interface.
 * Values follow the Apple text styles and system colours so nothing is picked by eye.
 */
object AudiooType {

    val family = FontFamily(
        Font(R.font.app_regular, FontWeight.Normal),
        Font(R.font.app_medium, FontWeight.Medium),
        Font(R.font.app_semibold, FontWeight.SemiBold),
        Font(R.font.app_bold, FontWeight.Bold)
    )

    private val trim = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.Both
    )

    private fun style(
        size: Int,
        lineHeight: Int,
        weight: FontWeight,
        tracking: Float,
    ) = TextStyle(
        fontFamily = family,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
        fontWeight = weight,
        letterSpacing = tracking.sp,
        lineHeightStyle = trim,
        includeFontPadding = false
    )

    val largeTitle = style(34, 41, FontWeight.Bold, -0.4f)
    val title1 = style(28, 34, FontWeight.Bold, -0.2f)
    val title2 = style(22, 28, FontWeight.Bold, -0.2f)
    val title3 = style(20, 25, FontWeight.SemiBold, -0.1f)
    val headline = style(17, 22, FontWeight.SemiBold, -0.1f)
    val body = style(17, 22, FontWeight.Normal, -0.1f)
    val callout = style(16, 21, FontWeight.Normal, -0.1f)
    val subhead = style(15, 20, FontWeight.Normal, 0f)
    val subheadSemibold = style(15, 20, FontWeight.SemiBold, 0f)
    val footnote = style(13, 18, FontWeight.Normal, 0.1f)
    val caption1 = style(12, 16, FontWeight.Normal, 0.2f)
    val caption2 = style(11, 13, FontWeight.Normal, 0.3f)
}

object AudiooSpacing {
    val xxs = 4.dp
    val xs = 8.dp
    val s = 12.dp
    val m = 16.dp
    val l = 20.dp
    val xl = 24.dp
    val xxl = 32.dp

    /** Minimum touch target and the shortest row height in a list. */
    val rowMin = 44.dp
    val songRow = 56.dp
}

object AudiooRadius {
    val coverSmall = 6.dp
    val coverGrid = 8.dp
    val miniPlayer = 14.dp
    val coverLarge = 12.dp
    val card = 12.dp
    val sheet = 28.dp
    val capsule = 100.dp
}

@Immutable
data class AudiooColors(
    val label: Color,
    val secondaryLabel: Color,
    val tertiaryLabel: Color,
    val quaternaryLabel: Color,
    val separator: Color,
    val background: Color,
    val secondaryBackground: Color,
    val tertiaryBackground: Color,
    val groupedBackground: Color,
    val groupedCell: Color,
    val accent: Color,
    val fill: Color,
    val isDark: Boolean,
) {

    companion object {

        val dark = AudiooColors(
            label = Color(0xFFFFFFFF),
            secondaryLabel = Color(0x99EBEBF5),
            tertiaryLabel = Color(0x4DEBEBF5),
            quaternaryLabel = Color(0x2EEBEBF5),
            separator = Color(0x99545458),
            background = Color(0xFF000000),
            secondaryBackground = Color(0xFF1C1C1E),
            tertiaryBackground = Color(0xFF2C2C2E),
            groupedBackground = Color(0xFF000000),
            groupedCell = Color(0xFF1C1C1E),
            accent = Color(0xFFFF375F),
            fill = Color(0x1FFFFFFF),
            isDark = true
        )

        val light = AudiooColors(
            label = Color(0xFF000000),
            secondaryLabel = Color(0x993C3C43),
            tertiaryLabel = Color(0x4D3C3C43),
            quaternaryLabel = Color(0x2E3C3C43),
            separator = Color(0x4A3C3C43),
            background = Color(0xFFFFFFFF),
            secondaryBackground = Color(0xFFF2F2F7),
            tertiaryBackground = Color(0xFFFFFFFF),
            groupedBackground = Color(0xFFF2F2F7),
            groupedCell = Color(0xFFFFFFFF),
            accent = Color(0xFFFF2D55),
            fill = Color(0x1F000000),
            isDark = false
        )
    }
}

/**
 * Spring based motion, the way the interface is meant to move.
 * Nothing here is linear.
 */
object AudiooMotion {

    fun <T> snappy(): SpringSpec<T> = spring(
        dampingRatio = 0.88f,
        stiffness = 400f
    )

    fun <T> smooth(): SpringSpec<T> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 380f
    )

    fun <T> playerOpen(): SpringSpec<T> = spring(
        dampingRatio = 0.8f,
        stiffness = 320f
    )

    fun <T> small(): SpringSpec<T> = spring(
        dampingRatio = 0.9f,
        stiffness = 500f
    )

    const val PRESSED_ALPHA = 0.55f
    const val TAB_CAPSULE_COLLAPSE_FRACTION = 0.35f
}

val LocalAudiooColors = staticCompositionLocalOf { AudiooColors.dark }
val LocalAudiooIsDark = staticCompositionLocalOf { true }
