package com.lovebutton.app

import androidx.compose.ui.graphics.Color

/**
 * Сохранённые ключи ROSE/NIGHT/PEACH оставлены прежними,
 * чтобы обновление не сбросило выбранное оформление у существующих пользователей.
 */
enum class LovePalette(
    val title: String,
    val subtitle: String,
    val backgroundRes: Int,
    val heartRes: Int,
    val jarRes: Int,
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
        "Нежность",
        "Цветы, мягкий свет и спокойствие",
        R.drawable.bg_gentle_art,
        R.drawable.heart_gentle_ornate,
        R.drawable.jar_rose,
        Color(0xFFFFE9F0), Color(0xFFF7D3E1), Color(0xFFEFB8CD),
        Color(0xFFD85C87), Color(0xFF8F3F62), Color(0xFF60364A),
        Color(0xDDFDF5F8), Color(0xFFF5A8C2)
    ),
    NIGHT(
        "Готика",
        "Лунный свет, бархат и тайны",
        R.drawable.bg_gothic,
        R.drawable.heart_gothic_ornate,
        R.drawable.jar_gothic,
        Color(0xFF090B17), Color(0xFF191426), Color(0xFF2C1427),
        Color(0xFFD65A78), Color(0xFFF0C3D2), Color(0xFFFFF0F5),
        Color(0xE51A1424), Color(0xFF70405A)
    ),
    PEACH(
        "Любовь",
        "Рубиновое сияние и тёплые чувства",
        R.drawable.bg_love,
        R.drawable.heart_love_ornate,
        R.drawable.jar_love,
        Color(0xFF310B1C), Color(0xFF64152B), Color(0xFF3B1024),
        Color(0xFFF08A82), Color(0xFFFFD8C8), Color(0xFFFFF1E9),
        Color(0xE5251422), Color(0xFFB63F56)
    );

    companion object {
        fun fromKey(key: String): LovePalette =
            values().firstOrNull { it.name == key } ?: ROSE
    }
}
