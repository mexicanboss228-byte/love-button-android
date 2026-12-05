package com.lovebutton.app

import androidx.compose.ui.graphics.Color

enum class LovePalette(
    val title: String,
    val backgroundTop: Color,
    val backgroundMiddle: Color,
    val backgroundBottom: Color,
    val accent: Color,
    val deepAccent: Color,
    val text: Color,
    val card: Color,
    val softAccent: Color
) {
    ROSE(
        "Нежно-розовая",
        Color(0xFFFFF8F5), Color(0xFFFFEEF1), Color(0xFFFFE5ED),
        Color(0xFFD85C87), Color(0xFF9F4265), Color(0xFF66384A),
        Color(0xD1FFFFFF), Color(0xFFF2A7C0)
    ),
    NIGHT(
        "Звёздная ночь",
        Color(0xFF211A3A), Color(0xFF34264F), Color(0xFF503653),
        Color(0xFFE99ABA), Color(0xFFF2C4D7), Color(0xFFFFF2F7),
        Color(0xD92B203E), Color(0xFFB88BCB)
    ),
    PEACH(
        "Персиковая",
        Color(0xFFFFF6E9), Color(0xFFFFEBD9), Color(0xFFFFDCCB),
        Color(0xFFE58A72), Color(0xFF9D594C), Color(0xFF68413B),
        Color(0xD1FFFFFF), Color(0xFFF4B49C)
    );

    companion object {
        fun fromKey(key: String): LovePalette =
            values().firstOrNull { it.name == key } ?: ROSE
    }
}
