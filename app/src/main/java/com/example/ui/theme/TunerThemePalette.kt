package com.example.ui.theme

import androidx.compose.ui.graphics.Color

data class TunerPalette(
    val key: String,
    val name: String,
    val description: String,
    val primaryNeedleColor: Color,
    val inTuneColor: Color,
    val fftTopColor: Color,
    val fftBottomColor: Color,
    val arcTrackColor: Color,
    val backgroundColor: Color
)

object TunerThemePalettes {
    val CYBER_NEON = TunerPalette(
        key = "CYBER_NEON",
        name = "Cyber Neon Cyan",
        description = "High-tech electric cyan and emerald glow",
        primaryNeedleColor = Color(0xFF00E5FF),
        inTuneColor = Color(0xFF00E676),
        fftTopColor = Color(0xFF00E5FF),
        fftBottomColor = Color(0xFF132F3C),
        arcTrackColor = Color(0xFF18222D),
        backgroundColor = Color(0xFF090C10)
    )

    val MATRIX_GREEN = TunerPalette(
        key = "MATRIX_GREEN",
        name = "Matrix Emerald",
        description = "Monochrome high-contrast cyber green",
        primaryNeedleColor = Color(0xFF00FF66),
        inTuneColor = Color(0xFF66FFA6),
        fftTopColor = Color(0xFF00FF66),
        fftBottomColor = Color(0xFF003816),
        arcTrackColor = Color(0xFF00220D),
        backgroundColor = Color(0xFF041208)
    )

    val VINTAGE_AMBER = TunerPalette(
        key = "VINTAGE_AMBER",
        name = "Vintage Amber CRT",
        description = "Retro analog warm amber tube phosphor glow",
        primaryNeedleColor = Color(0xFFFFB300),
        inTuneColor = Color(0xFFFFD54F),
        fftTopColor = Color(0xFFFFB300),
        fftBottomColor = Color(0xFF3E2723),
        arcTrackColor = Color(0xFF21150F),
        backgroundColor = Color(0xFF0F0A06)
    )

    val SOLAR_GOLD = TunerPalette(
        key = "SOLAR_GOLD",
        name = "Solar High-Contrast Gold",
        description = "Maximum visibility solar gold on OLED black",
        primaryNeedleColor = Color(0xFFFFD700),
        inTuneColor = Color(0xFF00FFFF),
        fftTopColor = Color(0xFFFFD700),
        fftBottomColor = Color(0xFF3D3200),
        arcTrackColor = Color(0xFF1E1900),
        backgroundColor = Color(0xFF000000)
    )

    val PAPER_CLEAN = TunerPalette(
        key = "PAPER_CLEAN",
        name = "Paper Clean Light",
        description = "Crisp deep cobalt & green on bright light canvas",
        primaryNeedleColor = Color(0xFF0D47A1),
        inTuneColor = Color(0xFF2E7D32),
        fftTopColor = Color(0xFF1976D2),
        fftBottomColor = Color(0xFFBBDEFB),
        arcTrackColor = Color(0xFFE0E0E0),
        backgroundColor = Color(0xFFF8F9FA)
    )

    val ALL_PALETTES = listOf(CYBER_NEON, MATRIX_GREEN, VINTAGE_AMBER, SOLAR_GOLD, PAPER_CLEAN)

    fun getPalette(key: String): TunerPalette {
        return ALL_PALETTES.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: CYBER_NEON
    }
}
