package com.github.anrimian.musicplayer.ui.settings.themes

import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.clickable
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
import com.github.anrimian.musicplayer.ui.common.theme.AccentState
import com.github.anrimian.musicplayer.ui.common.theme.AccentSurface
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
    accentState: AccentState,
    onModeSelected: (ThemeMode) -> Unit,
    onFollowSystemChanged: (Boolean) -> Unit,
    onCircleShapeChanged: (Boolean) -> Unit,
    onDarkShadeSelected: (DarkShade) -> Unit,
    onAccentSelected: (Int) -> Unit,
    onAccentSurfaceChanged: (AccentSurface, Boolean) -> Unit,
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

        Spacer(Modifier.height(Dimens.contentVerticalMargin))
        ThemeSectionTitle(stringResource(R.string.dark_mode_depth))
        ShadeSelector(darkShade, onDarkShadeSelected)

        Spacer(Modifier.height(Dimens.contentVerticalMargin))
        ThemeSectionTitle(stringResource(R.string.accent_color))
        AccentSelector(accentState.color, onAccentSelected)

        Spacer(Modifier.height(Dimens.contentVerticalMargin))
        ThemeSectionTitle(stringResource(R.string.accent_surfaces))
        AccentSurface.entries.forEach { surface ->
            SwitchRow(
                title = stringResource(surface.titleRes()),
                description = stringResource(surface.descriptionRes()),
                checked = accentState.isEnabled(surface),
                onCheckedChange = { onAccentSurfaceChanged(surface, it) }
            )
        }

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

private fun AccentSurface.titleRes(): Int = when (this) {
    AccentSurface.TOOLBAR -> R.string.accent_surface_toolbar
    AccentSurface.STATUS_BAR -> R.string.accent_surface_status_bar
    AccentSurface.NAVIGATION_BAR -> R.string.accent_surface_navigation_bar
    AccentSurface.PLAY_CONTROLS -> R.string.accent_surface_play_controls
    AccentSurface.SELECTED_ITEM -> R.string.accent_surface_selected_item
    AccentSurface.SETTINGS_ICONS -> R.string.accent_surface_settings_icons
}

private fun AccentSurface.descriptionRes(): Int = when (this) {
    AccentSurface.TOOLBAR -> R.string.accent_surface_toolbar_description
    AccentSurface.STATUS_BAR -> R.string.accent_surface_status_bar_description
    AccentSurface.NAVIGATION_BAR -> R.string.accent_surface_navigation_bar_description
    AccentSurface.PLAY_CONTROLS -> R.string.accent_surface_play_controls_description
    AccentSurface.SELECTED_ITEM -> R.string.accent_surface_selected_item_description
    AccentSurface.SETTINGS_ICONS -> R.string.accent_surface_settings_icons_description
}


private val ACCENT_PRESETS = listOf(
    0xFF03A9F5.toInt(),
    0xFF009688.toInt(),
    0xFFF57C00.toInt(),
    0xFFE53935.toInt()
)

@Composable
private fun AccentSelector(selectedColor: Int, onAccentSelected: (Int) -> Unit) {
    var showPicker by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.contentHorizontalMargin),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ACCENT_PRESETS.forEach { color ->
            AccentCircle(
                color = color,
                selected = color == selectedColor,
                onClick = { onAccentSelected(color) }
            )
        }
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(percent = 50))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable { showPicker = true },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_palette),
                contentDescription = stringResource(R.string.accent_custom),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (showPicker) {
        AccentPickerDialog(
            initialColor = selectedColor,
            onDismiss = { showPicker = false },
            onColorSelected = {
                showPicker = false
                onAccentSelected(it)
            }
        )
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

@Composable
private fun AccentPickerDialog(
    initialColor: Int,
    onDismiss: () -> Unit,
    onColorSelected: (Int) -> Unit,
) {
    var color by remember { mutableIntStateOf(initialColor) }
    var hexText by remember { mutableStateOf(String.format("%06X", 0xFFFFFF and initialColor)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.accent_custom)) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                ColorWheel(
                    color = color,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                ) { newColor ->
                    color = newColor
                    hexText = String.format("%06X", 0xFFFFFF and newColor)
                }
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = hexText,
                    onValueChange = { value ->
                        hexText = value.take(6)
                        hexText.toIntOrNull(16)?.let { color = 0xFF000000.toInt() or it }
                    },
                    singleLine = true,
                    prefix = { Text("#") },
                    label = { Text("HEX") }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onColorSelected(color) }) {
                Text(stringResource(R.string.apply))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

/**
 * Hue around the circle, saturation towards the rim.
 */
@Composable
private fun ColorWheel(color: Int, modifier: Modifier = Modifier, onColorChange: (Int) -> Unit) {
    Canvas(
        modifier = modifier
            .pointerInput(Unit) {
                detectTapGestures { offset -> onColorChange(colorAt(offset, size.width, size.height)) }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    onColorChange(colorAt(change.position, size.width, size.height))
                }
            }
    ) {
        val radius = minOf(size.width, size.height) / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(
            brush = Brush.sweepGradient(
                listOf(
                    Color.Red, Color.Magenta, Color.Blue, Color.Cyan,
                    Color.Green, Color.Yellow, Color.Red
                )
            ),
            radius = radius,
            center = center
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, Color.Transparent),
                center = center,
                radius = radius
            ),
            radius = radius,
            center = center
        )
    }
}

private fun colorAt(offset: Offset, width: Int, height: Int): Int {
    val dx = offset.x - width / 2f
    val dy = offset.y - height / 2f
    val radius = minOf(width, height) / 2f
    val saturation = (kotlin.math.hypot(dx, dy) / radius).coerceIn(0f, 1f)
    var degrees = Math.toDegrees(kotlin.math.atan2(dy.toDouble(), dx.toDouble())).toFloat()
    if (degrees < 0) degrees += 360f
    return Color.hsv(degrees, saturation, 1f).toArgb()
}
