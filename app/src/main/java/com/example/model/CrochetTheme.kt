package com.example.model

import androidx.compose.ui.graphics.Color

enum class CrochetTheme(
    val displayName: String,
    val mainColor: Color,
    val deepColor: Color,
    val shadowColor: Color,
    val subBgColor: Color,
    val btnShadowColor: Color,
    val panelBgColor: Color,
    val cardBorderColor: Color
) {
    PINK(
        displayName = "Pink",
        mainColor = Color(0xFFFF85B3),
        deepColor = Color(0xFFFF3385),
        shadowColor = Color(0xFFFFB8E7),
        subBgColor = Color(0xFFFFF0F6),
        btnShadowColor = Color(0xFFCC0052),
        panelBgColor = Color(0xFFFFF5F8),
        cardBorderColor = Color(0xFFFF85B3)
    ),
    LILAC(
        displayName = "Lilac",
        mainColor = Color(0xFFC085FF),
        deepColor = Color(0xFF8E33FF),
        shadowColor = Color(0xFFD4A5FF),
        subBgColor = Color(0xFFF6F0FF),
        btnShadowColor = Color(0xFF5E00CC),
        panelBgColor = Color(0xFFF8F5FF),
        cardBorderColor = Color(0xFFC085FF)
    ),
    MINT(
        displayName = "Mint",
        mainColor = Color(0xFF5CE0B8),
        deepColor = Color(0xFF00B380),
        shadowColor = Color(0xFFA8F0DF),
        subBgColor = Color(0xFFEAFDF7),
        btnShadowColor = Color(0xFF00805B),
        panelBgColor = Color(0xFFF5FFFA),
        cardBorderColor = Color(0xFF5CE0B8)
    ),
    BLUE(
        displayName = "Blue",
        mainColor = Color(0xFF61C0FF),
        deepColor = Color(0xFF0088E6),
        shadowColor = Color(0xFFB5E2FF),
        subBgColor = Color(0xFFF0F8FF),
        btnShadowColor = Color(0xFF005F99),
        panelBgColor = Color(0xFFF5FAFF),
        cardBorderColor = Color(0xFF61C0FF)
    ),
    CHICK(
        displayName = "Chick",
        mainColor = Color(0xFFFFD54F),
        deepColor = Color(0xFFFFA000),
        shadowColor = Color(0xFFFFECB3),
        subBgColor = Color(0xFFFFFDE7),
        btnShadowColor = Color(0xFFC67100),
        panelBgColor = Color(0xFFFFFDF0),
        cardBorderColor = Color(0xFFFFD54F)
    );

    companion object {
        fun fromName(name: String): CrochetTheme {
            return entries.find { it.name.equals(name, ignoreCase = true) } ?: PINK
        }
    }
}
