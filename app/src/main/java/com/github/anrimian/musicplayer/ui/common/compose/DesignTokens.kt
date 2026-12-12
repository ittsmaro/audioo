package com.github.anrimian.musicplayer.ui.common.compose

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import com.github.anrimian.musicplayer.R

/**
 * The design tokens, read from `res/values/design_tokens.xml`, so Compose and XML take spacing,
 * corner radii, type sizes and the default accent from the same file instead of each keeping its
 * own numbers. Additive: screens that already have their own values keep them.
 */
@Immutable
data class DesignTokens(
    val spaceXs: Dp,
    val spaceS: Dp,
    val spaceM: Dp,
    val spaceL: Dp,
    val spaceXl: Dp,
    val radiusS: Dp,
    val radiusM: Dp,
    val radiusPill: Dp,
    val textCaption: TextUnit,
    val textBody: TextUnit,
    val textTitle: TextUnit,
    val accent: Color,
) {
    val shapePill: RoundedCornerShape get() = RoundedCornerShape(radiusPill)
    val shapeCard: RoundedCornerShape get() = RoundedCornerShape(radiusM)
}

val LocalDesignTokens = staticCompositionLocalOf<DesignTokens> {
    error("DesignTokens are provided by BaseAppTheme")
}

val MaterialTheme.designTokens: DesignTokens
    @Composable
    @ReadOnlyComposable
    get() = LocalDesignTokens.current

@Composable
fun calculateDesignTokens(): DesignTokens {
    val context = LocalContext.current
    val density = LocalDensity.current
    fun text(resId: Int): TextUnit {
        val size = dimensionResource(resId)
        return with(density) { size.toSp() }
    }
    return DesignTokens(
        spaceXs = dimensionResource(R.dimen.token_space_xs),
        spaceS = dimensionResource(R.dimen.token_space_s),
        spaceM = dimensionResource(R.dimen.token_space_m),
        spaceL = dimensionResource(R.dimen.token_space_l),
        spaceXl = dimensionResource(R.dimen.token_space_xl),
        radiusS = dimensionResource(R.dimen.token_radius_s),
        radiusM = dimensionResource(R.dimen.token_radius_m),
        radiusPill = dimensionResource(R.dimen.token_radius_pill),
        textCaption = text(R.dimen.token_text_caption),
        textBody = text(R.dimen.token_text_body),
        textTitle = text(R.dimen.token_text_title),
        accent = colorResource(R.color.token_accent_default),
    )
}
