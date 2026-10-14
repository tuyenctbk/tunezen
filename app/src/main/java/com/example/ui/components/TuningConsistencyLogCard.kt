package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tunezen.R
import com.example.data.TuningHistoryEntity
import com.example.ui.theme.TunerThemePalettes
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardVariant
import kotlin.math.abs

@Composable
fun TuningConsistencyLogCard(
    recentPitches: List<TuningHistoryEntity>,
    paletteKey: String = "CYBER_NEON",
    modifier: Modifier = Modifier
) {
    val palette = TunerThemePalettes.getPalette(paletteKey)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, SurfaceBorder, RoundedCornerShape(16.dp))
            .testTag("tuning_consistency_log_card"),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header with Smart Consistency Rating
            val avgCentsOffset = if (recentPitches.isNotEmpty()) {
                recentPitches.map { abs(it.centsOffset) }.average()
            } else {
                0.0
            }

            val consistencyRating = when {
                recentPitches.isEmpty() -> "No tuning history yet"
                avgCentsOffset < 1.0 -> "Professional (±${String.format("%.1f", avgCentsOffset)} Cents)"
                avgCentsOffset < 2.5 -> "Studio Quality (±${String.format("%.1f", avgCentsOffset)} Cents)"
                avgCentsOffset < 5.0 -> "In-Tune (±${String.format("%.1f", avgCentsOffset)} Cents)"
                else -> "Developing Consistency"
            }

            val consistencyColor = when {
                recentPitches.isEmpty() -> TextMuted
                avgCentsOffset < 2.5 -> palette.inTuneColor
                avgCentsOffset < 5.0 -> palette.primaryNeedleColor
                else -> TextSecondary
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.track_consistency_title),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMuted,
                        letterSpacing = 1.1.sp
                    )
                    Text(
                        text = consistencyRating,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = consistencyColor
                    )
                }

                Box(
                    modifier = Modifier
                        .background(consistencyColor.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = stringResource(R.string.last_n_logs_format, recentPitches.size),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = consistencyColor
                    )
                }
            }

            if (recentPitches.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .background(SurfaceCardVariant, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.track_consistency_empty),
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                }
            } else {
                // Display list of 10 compact logs
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    recentPitches.take(10).forEach { log ->
                        val isOffsetFlat = log.centsOffset < 0
                        val isOffsetZero = abs(log.centsOffset) < 0.1
                        val badgeColor = if (log.inTune) {
                            palette.inTuneColor
                        } else if (isOffsetFlat) {
                            palette.primaryNeedleColor
                        } else {
                            palette.primaryNeedleColor
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SurfaceCardVariant, RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Target Note Circle Badge
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(badgeColor.copy(alpha = 0.15f), RoundedCornerShape(50.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = log.targetNote,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = badgeColor
                                    )
                                }

                                Column {
                                    Text(
                                        text = log.instrumentName,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "${String.format("%.1f", log.detectedFrequency)} Hz",
                                        fontSize = 10.sp,
                                        color = TextSecondary,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }

                            val offsetText = when {
                                isOffsetZero -> "In-Tune"
                                isOffsetFlat -> String.format("%.1f Cents Flat", log.centsOffset)
                                else -> String.format("+%.1f Cents Sharp", log.centsOffset)
                            }

                            Text(
                                text = offsetText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = badgeColor
                            )
                        }
                    }
                }
            }
        }
    }
}
