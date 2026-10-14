package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tunezen.R
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldInTune
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardVariant
import com.example.ui.theme.TextMuted

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

import com.example.ui.theme.TunerThemePalettes

@Composable
fun AudioFFTVisualizer(
    fftMagnitude: FloatArray,
    isPitchDetected: Boolean,
    paletteKey: String = "CYBER_NEON",
    modifier: Modifier = Modifier
) {
    val palette = TunerThemePalettes.getPalette(paletteKey)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(SurfaceCard, RoundedCornerShape(14.dp))
            .border(1.dp, SurfaceBorder, RoundedCornerShape(14.dp))
            .padding(12.dp)
            .testTag("audio_fft_visualizer_box")
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.fft_visualizer_title),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMuted,
                    letterSpacing = 1.sp
                )

                val activeColor = if (isPitchDetected) palette.inTuneColor else palette.primaryNeedleColor
                Text(
                    text = if (isPitchDetected) stringResource(R.string.signal_locked) else stringResource(R.string.signal_monitoring),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = activeColor,
                    fontFamily = FontFamily.Monospace
                )
            }

            val barTopColor = if (isPitchDetected) palette.inTuneColor else palette.fftTopColor
            val barBottomColor = palette.fftBottomColor

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(65.dp)
            ) {
                val width = size.width
                val height = size.height
                val binCount = fftMagnitude.size.coerceAtLeast(1)
                val barGap = 2.dp.toPx()
                val totalGap = barGap * (binCount - 1)
                val barWidth = ((width - totalGap) / binCount).coerceAtLeast(1f)

                val gradientBrush = Brush.verticalGradient(
                    colors = listOf(
                        barTopColor,
                        barBottomColor
                    )
                )

                for (i in 0 until binCount) {
                    val mag = fftMagnitude[i].coerceIn(0f, 1f)
                    val barHeight = (mag * height).coerceAtLeast(2.dp.toPx())

                    val x = i * (barWidth + barGap)
                    val y = height - barHeight

                    drawRoundRect(
                        brush = gradientBrush,
                        topLeft = Offset(x, y),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )

                    // Draw peak hold accent line
                    if (mag > 0.05f) {
                        val peakY = (height - (mag * height) - 3.dp.toPx()).coerceAtLeast(0f)
                        drawLine(
                            color = barTopColor.copy(alpha = 0.8f),
                            start = Offset(x, peakY),
                            end = Offset(x + barWidth, peakY),
                            strokeWidth = 1.5.dp.toPx()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Frequency Logarithmic Axis Labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("60Hz", "250Hz", "1kHz", "4kHz", "12kHz").forEach { label ->
                    Text(
                        text = label,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextMuted,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}
