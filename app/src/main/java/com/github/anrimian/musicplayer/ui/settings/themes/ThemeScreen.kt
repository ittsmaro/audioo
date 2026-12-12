package com.github.anrimian.musicplayer.ui.settings.themes

import androidx.compose.foundation.background
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.github.anrimian.musicplayer.R
import com.github.anrimian.musicplayer.ui.common.compose.Dimens
import com.github.anrimian.musicplayer.ui.common.theme.AccentMap
import com.github.anrimian.musicplayer.ui.common.theme.DarkShade
import com.github.anrimian.musicplayer.ui.common.theme.ThemeMode
import com.github.anrimian.musicplayer.ui.settings.common.SettingsDivider

/**
 * Light / dark, follow-system and the cover shape. The accent colour section is added separately.
 */
@Composable
fun ThemeScreen(
    modifier: Modifier = Modifier,
    mode: ThemeMode,
    followSystem: Boolean,
    isCircleShape: Boolean,
    darkShade: DarkShade,
    accentColor: Int,
    onModeSelected: (ThemeMode) -> Unit,
    onFollowSystemChanged: (Boolean) -> Unit,
    onCircleShapeChanged: (Boolean) -> Unit,
    onDarkShadeSelected: (DarkShade) -> Unit,
    onAccentSelected: (Int) -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        ThemeSectionTitle(stringResource(R.string.theme_mode))
        ModeSelector(
            mode = mode,
            enabled = !followSystem,
            onModeSelected = onModeSelected
        )
        SwitchRow(
            title = stringResource(R.string.follow_system),
            description = stringResource(R.string.follow_system_description),
            checked = followSystem,
            onCheckedChange = onFollowSystemChanged
        )

        val isDarkActive = mode == ThemeMode.DARK ||
            (mode == ThemeMode.SYSTEM && isSystemInDarkTheme())
        if (isDarkActive) {
            Spacer(Modifier.height(Dimens.contentVerticalMargin))
            ThemeSectionTitle(stringResource(R.string.dark_mode_depth))
            ShadeSelector(darkShade, onDarkShadeSelected)
        }

        Spacer(Modifier.height(Dimens.contentVerticalMargin))
        ThemeSectionTitle(stringResource(R.string.accent_color))
        AccentSelector(accentColor, onAccentSelected)

        Spacer(Modifier.height(Dimens.contentVerticalMargin))
        ThemeSectionTitle(stringResource(R.string.cover_shape))
        CoverShapeSelector(isCircleShape = isCircleShape, onCircleShapeChanged = onCircleShapeChanged)
        Spacer(Modifier.height(Dimens.contentVerticalMargin))
    }
}

@Composable
private fun ThemeSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(
            start = Dimens.contentHorizontalMargin,
            end = Dimens.contentHorizontalMargin,
            top = Dimens.contentVerticalMargin,
            bottom = Dimens.contentSpacingVerticalMargin
        )
    )
}

@Composable
private fun ModeSelector(
    mode: ThemeMode,
    enabled: Boolean,
    onModeSelected: (ThemeMode) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.contentHorizontalMargin)
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ModeHalf(
            text = stringResource(R.string.theme_light),
            iconRes = R.drawable.ic_light_mode,
            selected = mode == ThemeMode.LIGHT,
            enabled = enabled,
            modifier = Modifier.weight(1f)
        ) { onModeSelected(ThemeMode.LIGHT) }
        ModeHalf(
            text = stringResource(R.string.theme_dark),
            iconRes = R.drawable.ic_dark_mode,
            selected = mode == ThemeMode.DARK,
            enabled = enabled,
            modifier = Modifier.weight(1f)
        ) { onModeSelected(ThemeMode.DARK) }
    }
}

@Composable
private fun ModeHalf(
    text: String,
    iconRes: Int,
    selected: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val background = when {
        selected -> MaterialTheme.colorScheme.primary
        else -> Color.Transparent
    }
    val content = when {
        selected -> MaterialTheme.colorScheme.onPrimary
        enabled -> MaterialTheme.colorScheme.onSurface
        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(background)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = content,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = content
        )
    }
}

@Composable
private fun SwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    SettingsDivider()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(
                horizontal = Dimens.contentHorizontalMargin,
                vertical = Dimens.contentVerticalMargin
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
    SettingsDivider()
}

@Composable
private fun CoverShapeSelector(
    isCircleShape: Boolean,
    onCircleShapeChanged: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.contentHorizontalMargin),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ShapeOption(
            text = stringResource(R.string.cover_shape_round),
            selected = isCircleShape,
            shape = RoundedCornerShape(percent = 50),
            modifier = Modifier.weight(1f)
        ) { onCircleShapeChanged(true) }
        ShapeOption(
            text = stringResource(R.string.cover_shape_rounded),
            selected = !isCircleShape,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f)
        ) { onCircleShapeChanged(false) }
    }
}

@Composable
private fun ShapeOption(
    text: String,
    selected: Boolean,
    shape: RoundedCornerShape,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(shape)
                .background(
                    if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceVariant
                )
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurface
        )
    }
}




@Composable
private fun ShadeSelector(shade: DarkShade, onShadeSelected: (DarkShade) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.contentHorizontalMargin),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        DarkShade.entries.forEach { item ->
            val selected = item == shade
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant
                    )
                    .clickable { onShadeSelected(item) }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(item.titleRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (selected) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun AccentSelector(selectedColor: Int, onAccentSelected: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.contentHorizontalMargin),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AccentMap.presets.forEach { color ->
            AccentCircle(
                color = color,
                selected = color == selectedColor,
                onClick = { onAccentSelected(color) }
            )
        }
    }
}

@Composable
private fun AccentCircle(color: Int, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(percent = 50))
            .background(Color(color))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Icon(
                painter = painterResource(R.drawable.ic_check),
                contentDescription = null,
                tint = Color.White
            )
        }
    }
}



