package com.github.anrimian.musicplayer.ui.settings.themes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.github.anrimian.musicplayer.R
import com.github.anrimian.musicplayer.ui.common.compose.Dimens
import com.github.anrimian.musicplayer.ui.common.compose.caption
import com.github.anrimian.musicplayer.ui.common.compose.settingsItemTitle
import com.github.anrimian.musicplayer.ui.common.theme.ThemeMode
import com.github.anrimian.musicplayer.ui.settings.common.SettingsDivider
import com.github.anrimian.musicplayer.ui.settings.common.SettingsTextItem
import com.github.anrimian.musicplayer.ui.utils.compose.components.swipe.SwipeToCloseContainer
import com.github.anrimian.musicplayer.ui.utils.compose.components.swipe.SwipeToCloseReporter
import com.github.anrimian.musicplayer.ui.utils.compose.navigationBarPaddingCompat

@Composable
fun ThemeSettingsScreen(
    mode: ThemeMode,
    isCircleShape: Boolean,
    onModeSelected: (ThemeMode) -> Unit,
    onShapeClicked: () -> Unit,
    swipeToCloseReporter: SwipeToCloseReporter
) {
    SwipeToCloseContainer(
        modifier = Modifier.navigationBarPaddingCompat(),
        onDismiss = swipeToCloseReporter::onDismiss,
        onDragProgress = swipeToCloseReporter::onDragProgress
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
        ) {
            SectionLabel(stringResource(R.string.appearance))

            ThemeModeRow(
                title = stringResource(R.string.theme_auto),
                isSelected = mode == ThemeMode.AUTO,
                onClick = { onModeSelected(ThemeMode.AUTO) }
            )
            SettingsDivider()
            ThemeModeRow(
                title = stringResource(R.string.theme_light),
                isSelected = mode == ThemeMode.LIGHT,
                onClick = { onModeSelected(ThemeMode.LIGHT) }
            )
            SettingsDivider()
            ThemeModeRow(
                title = stringResource(R.string.theme_dark),
                isSelected = mode == ThemeMode.DARK,
                onClick = { onModeSelected(ThemeMode.DARK) }
            )

            SectionLabel(stringResource(R.string.covers))

            SettingsTextItem(
                title = stringResource(R.string.covers_shape),
                description = if (isCircleShape) {
                    stringResource(R.string.shape_circle)
                } else {
                    stringResource(R.string.shape_rounded_rectangle)
                },
                onClick = onShapeClicked
            )

            Spacer(Modifier.height(Dimens.contentVerticalMargin))
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        modifier = Modifier.padding(
            start = Dimens.contentHorizontalMargin,
            end = Dimens.contentHorizontalMargin,
            top = Dimens.contentSpacingVerticalMarginLarge,
            bottom = Dimens.contentVerticalMarginSmall
        ),
        text = text,
        style = MaterialTheme.typography.caption
    )
}

@Composable
private fun ThemeModeRow(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(
                horizontal = Dimens.contentHorizontalMargin,
                vertical = Dimens.contentVerticalMargin
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            modifier = Modifier
                .size(24.dp)
                .padding(end = Dimens.contentSpacingHorizontalMargin),
            painter = painterResource(R.drawable.ic_check),
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = if (isSelected) 1f else 0f),
            contentDescription = null
        )
        Text(
            text = title,
            style = MaterialTheme.typography.settingsItemTitle,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
