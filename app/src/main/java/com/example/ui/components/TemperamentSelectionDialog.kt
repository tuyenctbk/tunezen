package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.audio.MusicUtils
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldInTune
import com.example.ui.theme.OledBackground
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardVariant
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

data class TemperamentInfo(
    val id: String,
    val name: String,
    val shortName: String,
    val category: String,
    val description: String,
    val idealFor: String
)

val ALL_TEMPERAMENTS = listOf(
    TemperamentInfo(
        id = "STANDARD",
        name = "12-Tone Equal Temperament (12-TET)",
        shortName = "12-TET",
        category = "Modern Standard",
        description = "Standard modern tuning. All 12 semitones are spaced with an identical logarithmic frequency ratio (2^(1/12)). Allows playing in any key seamlessly.",
        idealFor = "Guitars, modern pianos, electronic keyboards, pop/rock music."
    ),
    TemperamentInfo(
        id = "JUST",
        name = "Just Intonation (Pure Harmonic Ratios)",
        shortName = "Just",
        category = "Harmonic Pure",
        description = "Based on pure whole-number harmonic ratios (3:2 fifths, 5:4 major thirds). Eliminates acoustic beating for resonant, crystalline chord harmony.",
        idealFor = "Vocal choirs, brass ensembles, acoustic string quartets, woodwinds."
    ),
    TemperamentInfo(
        id = "PYTHAGOREAN",
        name = "Pythagorean Tuning (Pure Fifths)",
        shortName = "Pythagorean",
        category = "Historical Pure",
        description = "Constructed by stacking mathematically pure 3:2 fifths. Yields extremely resonant fifths and bright major thirds.",
        idealFor = "Medieval, Celtic, acoustic string solos, melodic lead instruments."
    ),
    TemperamentInfo(
        id = "MEANTONE",
        name = "1/4-Comma Meantone",
        shortName = "Meantone",
        category = "Baroque / Renaissance",
        description = "Tempers fifths slightly to achieve perfectly pure 5:4 major thirds. Characteristic warm sound in central musical keys.",
        idealFor = "Renaissance lute, Baroque organ, harpsichord, classical compositions."
    ),
    TemperamentInfo(
        id = "CHROMATIC",
        name = "Auto Chromatic Scale",
        shortName = "Chromatic",
        category = "Universal",
        description = "Automatic pitch lock across all 12 chromatic pitches without requiring fixed string targeting.",
        idealFor = "Freeform vocal practice, non-standard instruments, experimental tuning."
    )
)

@Composable
fun TemperamentSelectionDialog(
    selectedTemperament: String,
    onSelectTemperament: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var tempSelection by remember { mutableStateOf(selectedTemperament) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(CyanAccent.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = "Temperaments",
                            tint = CyanAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.custom_temperaments_title),
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.temperament_dialog_desc),
                    fontSize = 12.sp,
                    color = TextSecondary
                )

                ALL_TEMPERAMENTS.forEach { info ->
                    val isSelected = tempSelection == info.id
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) CyanAccent.copy(alpha = 0.15f) else SurfaceCardVariant)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) CyanAccent else SurfaceBorder,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { tempSelection = info.id }
                            .padding(12.dp)
                            .testTag("temperament_dialog_item_${info.id}")
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f).padding(end = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = info.name,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) CyanAccent else TextPrimary,
                                        maxLines = 1
                                    )
                                }

                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .background(CyanAccent, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Selected",
                                            tint = OledBackground,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = info.description,
                                fontSize = 11.sp,
                                color = TextSecondary,
                                lineHeight = 15.sp
                            )

                            Spacer(modifier = Modifier.height(2.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "Ideal for",
                                    tint = TextMuted,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = stringResource(R.string.ideal_for_format, info.idealFor),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSelectTemperament(tempSelection)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyanAccent,
                    contentColor = OledBackground
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.apply_temperament),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}
