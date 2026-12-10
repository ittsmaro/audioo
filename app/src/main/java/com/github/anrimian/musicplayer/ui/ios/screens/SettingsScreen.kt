package com.github.anrimian.musicplayer.ui.ios.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.anrimian.musicplayer.ui.ios.theme.AudiooRadius
import com.github.anrimian.musicplayer.ui.ios.theme.AudiooSpacing
import com.github.anrimian.musicplayer.ui.ios.theme.AudiooType
import com.github.anrimian.musicplayer.ui.ios.theme.LocalAudiooColors
import com.github.anrimian.musicplayer.ui.ios.theme.continuousShape

/**
 * Settings in the inset grouped style: cards of rows on the grouped background.
 */
@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    val colors = LocalAudiooColors.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = AudiooSpacing.m)
    ) {
        Spacer(Modifier.height(AudiooSpacing.xs))
        androidx.compose.material3.Text(
            text = "Settings",
            style = AudiooType.largeTitle,
            color = colors.label
        )
        Spacer(Modifier.height(AudiooSpacing.m))

        Group(title = "Appearance") {
            RowItem(title = "Theme", value = "Auto")
            RowItem(title = "Font", value = "IOS 15")
        }

        Spacer(Modifier.height(AudiooSpacing.xxl))
    }
}

@Composable
private fun Group(title: String, content: @Composable () -> Unit) {
    val colors = LocalAudiooColors.current
    Column {
        androidx.compose.material3.Text(
            text = title.uppercase(),
            style = AudiooType.footnote,
            color = colors.secondaryLabel,
            modifier = Modifier.padding(start = AudiooSpacing.xs, bottom = AudiooSpacing.xs)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.groupedCell, continuousShape(AudiooRadius.card))
        ) {
            content()
        }
    }
}

@Composable
private fun RowItem(title: String, value: String?) {
    val colors = LocalAudiooColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(AudiooSpacing.rowMin)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { }
            .padding(horizontal = AudiooSpacing.m),
        verticalAlignment = Alignment.CenterVertically
    ) {
        androidx.compose.material3.Text(
            text = title,
            style = AudiooType.body,
            color = colors.label,
            modifier = Modifier.weight(1f)
        )
        if (value != null) {
            androidx.compose.material3.Text(
                text = value,
                style = AudiooType.body,
                color = colors.secondaryLabel
            )
        }
        Spacer(Modifier.size(AudiooSpacing.xs))
        Chevron(color = colors.tertiaryLabel)
    }
}

@Composable
private fun Chevron(color: androidx.compose.ui.graphics.Color) {
    androidx.compose.foundation.Canvas(modifier = Modifier.size(8.dp)) {
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(size.width * 0.15f, 0f)
            lineTo(size.width, size.height / 2f)
            lineTo(size.width * 0.15f, size.height)
        }
        drawPath(
            path = path,
            color = color,
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = size.width * 0.18f,
                cap = androidx.compose.ui.graphics.StrokeCap.Round,
                join = androidx.compose.ui.graphics.StrokeJoin.Round
            )
        )
    }
}
