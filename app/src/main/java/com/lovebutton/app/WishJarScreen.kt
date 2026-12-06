package com.lovebutton.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.lovebutton.app.data.LocalLoveStore
import com.lovebutton.app.data.WishCategory
import com.lovebutton.app.data.WishFavorite
import com.lovebutton.app.data.WishHistoryEntry
import com.lovebutton.app.data.WishJarRepository
import kotlinx.coroutines.launch

private enum class WishJarPage { COLLECTION, CATEGORY, HISTORY, FAVORITES }

@Composable
fun WishJarScreen(
    palette: LovePalette,
    store: LocalLoveStore,
    onBack: () -> Unit
) {
    var page by remember { mutableStateOf(WishJarPage.COLLECTION) }
    var selectedCategoryId by remember { mutableStateOf("romance") }
    var currentWish by remember { mutableStateOf<String?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var seenKeys by remember { mutableStateOf(store.loadSeenWishKeys()) }
    val history = remember {
        mutableStateListOf<WishHistoryEntry>().apply { addAll(store.loadWishHistory()) }
    }
    val favorites = remember {
        mutableStateListOf<WishFavorite>().apply { addAll(store.loadWishFavorites()) }
    }
    val lastDrawnByCategory = remember { mutableStateMapOf<String, String>() }
    val jarRotation = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    val selectedCategory = WishJarRepository.categories.firstOrNull {
        it.id == selectedCategoryId
    } ?: WishJarRepository.categories.first()

    fun openCategory(category: WishCategory) {
        selectedCategoryId = category.id
        currentWish = null
        statusMessage = null
        page = WishJarPage.CATEGORY
    }

    fun navigateBack() {
        if (page == WishJarPage.COLLECTION) {
            onBack()
        } else {
            page = WishJarPage.COLLECTION
            currentWish = null
            statusMessage = null
        }
    }

    BackHandler(onBack = ::navigateBack)

    fun drawWish() {
        val category = selectedCategory
        val available = category.wishes.filter { wish ->
            val key = category.id + "|" + wish
            key !in seenKeys && wish != lastDrawnByCategory[category.id]
        }
        if (available.isEmpty()) {
            currentWish = null
            statusMessage = "Все записки из этой баночки уже прочитаны. Можно перемешать их снова. ♡"
            return
        }

        val wish = available.random()
        val key = category.id + "|" + wish
        seenKeys = seenKeys + key
        store.saveSeenWishKeys(seenKeys)
        currentWish = wish
        lastDrawnByCategory[category.id] = wish
        statusMessage = null

        val entry = WishHistoryEntry(
            timestampMillis = System.currentTimeMillis(),
            categoryId = category.id,
            wish = wish
        )
        store.appendWishHistory(entry)
        history.add(entry)

        scope.launch {
            jarRotation.snapTo(0f)
            jarRotation.animateTo(-5.5f, animationSpec = tween(90, easing = FastOutSlowInEasing))
            jarRotation.animateTo(5.5f, animationSpec = tween(100, easing = FastOutSlowInEasing))
            jarRotation.animateTo(0f, animationSpec = spring(dampingRatio = 0.42f, stiffness = 420f))
        }
    }

    fun reshuffleCategory() {
        seenKeys = seenKeys.filterNot { it.startsWith(selectedCategory.id + "|") }.toSet()
        store.saveSeenWishKeys(seenKeys)
        currentWish = null
        statusMessage = "Записки перемешаны. В этой баночке снова есть сюрпризы. ♡"
    }

    fun toggleFavorite() {
        val wish = currentWish ?: return
        val favorite = WishFavorite(selectedCategory.id, wish)
        if (favorites.contains(favorite)) {
            favorites.remove(favorite)
            statusMessage = "Убрано из избранного."
        } else {
            favorites.add(favorite)
            statusMessage = "Сохранено в избранное. ♡"
        }
        store.saveWishFavorites(favorites.toList())
    }

    Box(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
        Image(
            painter = painterResource(palette.backgroundRes),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    listOf(
                        palette.backgroundTop.copy(alpha = 0.56f),
                        palette.backgroundMiddle.copy(alpha = 0.65f),
                        palette.backgroundBottom.copy(alpha = 0.76f)
                    )
                )
            )
        )
        Column(
            modifier = Modifier.fillMaxSize()
                .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().height(46.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = ::navigateBack,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Text(
                        if (page == WishJarPage.COLLECTION) "‹ Назад" else "‹ Баночки",
                        color = palette.deepAccent,
                        fontSize = 13.sp
                    )
                }
                Text(
                    when (page) {
                        WishJarPage.COLLECTION -> "Баночки желаний ♡"
                        WishJarPage.CATEGORY -> selectedCategory.title
                        WishJarPage.HISTORY -> "История желаний"
                        WishJarPage.FAVORITES -> "Избранное ♡"
                    },
                    modifier = Modifier.weight(1f),
                    color = palette.deepAccent,
                    fontFamily = FontFamily.Serif,
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
                Spacer(Modifier.width(58.dp))
            }

            when (page) {
                WishJarPage.COLLECTION -> WishJarCollection(
                    palette = palette,
                    onSelect = ::openCategory,
                    onHistory = { page = WishJarPage.HISTORY },
                    onFavorites = { page = WishJarPage.FAVORITES }
                )
                WishJarPage.CATEGORY -> WishJarCategoryScreen(
                    category = selectedCategory,
                    palette = palette,
                    currentWish = currentWish,
                    isExhausted = selectedCategory.wishes.all {
                        selectedCategory.id + "|" + it in seenKeys
                    },
                    isFavorite = currentWish?.let { wish ->
                        favorites.contains(WishFavorite(selectedCategory.id, wish))
                    } == true,
                    jarRotation = jarRotation.value,
                    statusMessage = statusMessage,
                    onDraw = ::drawWish,
                    onReshuffle = ::reshuffleCategory,
                    onFavorite = ::toggleFavorite,
                    onWant = {
                        statusMessage = "Пусть это желание станет вашим следующим маленьким воспоминанием. ♡"
                    },
                    onAnother = ::drawWish
                )
                WishJarPage.HISTORY -> WishHistoryPage(
                    entries = history.toList().asReversed(),
                    palette = palette
                )
                WishJarPage.FAVORITES -> WishFavoritesPage(
                    favorites = favorites.toList(),
                    palette = palette,
                    onRemove = { item ->
                        favorites.remove(item)
                        store.saveWishFavorites(favorites.toList())
                    }
                )
            }
        }
    }
}

@Composable
private fun WishJarCollection(
    palette: LovePalette,
    onSelect: (WishCategory) -> Unit,
    onHistory: () -> Unit,
    onFavorites: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(8.dp))
        Text(
            "Выбери баночку и открой",
            color = palette.text,
            fontFamily = FontFamily.Serif,
            fontSize = 22.sp,
            textAlign = TextAlign.Center
        )
        Text(
            "новые желания для вас двоих",
            color = palette.text.copy(alpha = 0.74f),
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
        Box(
            modifier = Modifier.fillMaxWidth().weight(1f).heightIn(min = 292.dp),
            contentAlignment = Alignment.Center
        ) {
            val categories = WishJarRepository.categories
            val cozy = categories.first { it.id == "cozy" }
            val together = categories.first { it.id == "together" }
            val surprise = categories.first { it.id == "surprise" }
            val romance = categories.first { it.id == "romance" }

            GlassWishJar(
                category = surprise,
                palette = palette,
                modifier = Modifier.align(Alignment.TopCenter)
                    .offset(y = 3.dp).size(width = 142.dp, height = 205.dp).zIndex(0f),
                rotation = 3.5f,
                onClick = { onSelect(surprise) }
            )
            GlassWishJar(
                category = cozy,
                palette = palette,
                modifier = Modifier.align(Alignment.CenterStart)
                    .offset(x = (-3).dp, y = 8.dp).size(width = 148.dp, height = 208.dp).zIndex(1f),
                rotation = -4f,
                onClick = { onSelect(cozy) }
            )
            GlassWishJar(
                category = together,
                palette = palette,
                modifier = Modifier.align(Alignment.CenterEnd)
                    .offset(x = 3.dp, y = 8.dp).size(width = 148.dp, height = 208.dp).zIndex(1f),
                rotation = 4f,
                onClick = { onSelect(together) }
            )
            GlassWishJar(
                category = romance,
                palette = palette,
                featured = true,
                modifier = Modifier.align(Alignment.BottomCenter)
                    .offset(y = 7.dp).size(width = 194.dp, height = 270.dp).zIndex(3f),
                onClick = { onSelect(romance) }
            )
        }
        Text(
            "Коснись любой баночки",
            color = palette.text.copy(alpha = 0.72f),
            fontSize = 12.sp,
            letterSpacing = 0.5.sp
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onHistory,
                modifier = Modifier.weight(1f).height(42.dp),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.card.copy(alpha = 0.88f),
                    contentColor = palette.deepAccent
                )
            ) {
                Text("История", fontSize = 12.sp)
            }
            Button(
                onClick = onFavorites,
                modifier = Modifier.weight(1f).height(42.dp),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accent.copy(alpha = 0.88f),
                    contentColor = Color.White
                )
            ) {
                Text("Избранное ♡", fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(6.dp))
    }
}

private val GlassWishJarBodyShape = GenericShape { size, _ ->
    moveTo(size.width * 0.27f, size.height * 0.09f)
    cubicTo(size.width * 0.20f, size.height * 0.12f, size.width * 0.13f, size.height * 0.21f, size.width * 0.12f, size.height * 0.31f)
    lineTo(size.width * 0.08f, size.height * 0.82f)
    cubicTo(size.width * 0.07f, size.height * 0.94f, size.width * 0.15f, size.height * 0.985f, size.width * 0.27f, size.height * 0.985f)
    lineTo(size.width * 0.73f, size.height * 0.985f)
    cubicTo(size.width * 0.85f, size.height * 0.985f, size.width * 0.93f, size.height * 0.94f, size.width * 0.92f, size.height * 0.82f)
    lineTo(size.width * 0.88f, size.height * 0.31f)
    cubicTo(size.width * 0.87f, size.height * 0.21f, size.width * 0.80f, size.height * 0.12f, size.width * 0.73f, size.height * 0.09f)
    close()
}

@Composable
private fun GlassWishJar(
    category: WishCategory,
    palette: LovePalette,
    modifier: Modifier = Modifier,
    featured: Boolean = false,
    rotation: Float = 0f,
    onClick: (() -> Unit)? = null
) {
    val metal = when (palette) {
        LovePalette.ROSE -> Color(0xFFDCA7B8)
        LovePalette.NIGHT -> Color(0xFFD7C6D9)
        LovePalette.PEACH -> Color(0xFFE5B66F)
    }
    val ribbon = when (palette) {
        LovePalette.ROSE -> Color(0xFFB94E78)
        LovePalette.NIGHT -> Color(0xFF54162F)
        LovePalette.PEACH -> Color(0xFF8F1839)
    }
    val jarFill = when (palette) {
        LovePalette.ROSE -> Color(0xFFFFD8E5)
        LovePalette.NIGHT -> Color(0xFF7D385A)
        LovePalette.PEACH -> Color(0xFFB52D4E)
    }
    val jarHeight = if (featured) 0.84f else 0.83f

    Box(
        modifier = modifier.graphicsLayer { rotationZ = rotation }
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        // Стеклянный корпус с округлыми плечиками и тяжёлым донышком.
        Box(
            modifier = Modifier.align(Alignment.BottomCenter)
                .fillMaxWidth(0.91f)
                .fillMaxHeight(jarHeight)
                .shadow(
                    elevation = if (featured) 16.dp else 9.dp,
                    shape = GlassWishJarBodyShape,
                    ambientColor = palette.accent.copy(alpha = 0.25f),
                    spotColor = palette.accent.copy(alpha = 0.28f)
                )
                .clip(GlassWishJarBodyShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0.52f),
                            jarFill.copy(alpha = if (palette == LovePalette.NIGHT) 0.34f else 0.25f),
                            palette.backgroundMiddle.copy(alpha = 0.42f),
                            Color.White.copy(alpha = 0.20f)
                        )
                    )
                )
                .border(
                    1.5.dp,
                    Brush.linearGradient(
                        listOf(Color.White.copy(alpha = 0.96f), metal.copy(alpha = 0.95f), Color.White.copy(alpha = 0.55f))
                    ),
                    GlassWishJarBodyShape
                )
        ) {
            // Отражения на стекле.
            Box(
                modifier = Modifier.align(Alignment.CenterStart)
                    .padding(start = 11.dp, top = 28.dp, bottom = 23.dp)
                    .width(if (featured) 7.dp else 5.dp).fillMaxHeight(0.72f)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.05f), Color.White.copy(alpha = 0.72f), Color.White.copy(alpha = 0.08f))))
            )
            Box(
                modifier = Modifier.align(Alignment.CenterEnd)
                    .padding(end = 10.dp, top = 38.dp, bottom = 32.dp)
                    .width(3.dp).fillMaxHeight(0.48f)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.05f), Color.White.copy(alpha = 0.46f), Color.White.copy(alpha = 0.04f))))
            )

            // Внутри видны свёрнутые записки с тонкими лентами.
            Row(
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = if (featured) 17.dp else 12.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                repeat(3) { index ->
                    Box(
                        modifier = Modifier.width(if (featured) 23.dp else 16.dp)
                            .height(if (index == 1) (if (featured) 27.dp else 21.dp) else (if (featured) 20.dp else 16.dp))
                            .graphicsLayer { rotationZ = (index - 1) * 13f }
                            .shadow(2.dp, RoundedCornerShape(7.dp))
                            .clip(RoundedCornerShape(7.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xFFFFF4E4), Color(0xFFE8C5A8))))
                            .border(0.8.dp, metal.copy(alpha = 0.75f), RoundedCornerShape(7.dp))
                    )
                }
            }
        }

        // Металлическое горлышко, крышка и огранённый камень.
        Box(
            modifier = Modifier.align(Alignment.TopCenter).offset(y = if (featured) 9.dp else 7.dp)
                .fillMaxWidth(0.65f).height(if (featured) 24.dp else 18.dp)
                .shadow(7.dp, RoundedCornerShape(9.dp))
                .clip(RoundedCornerShape(9.dp))
                .background(Brush.verticalGradient(listOf(Color.White, metal, ribbon.copy(alpha = 0.94f), metal)))
                .border(1.dp, Color.White.copy(alpha = 0.88f), RoundedCornerShape(9.dp))
        )
        Box(
            modifier = Modifier.align(Alignment.TopCenter).offset(y = if (featured) 1.dp else 0.dp)
                .size(if (featured) 21.dp else 16.dp)
                .graphicsLayer { rotationZ = 45f }
                .shadow(5.dp, RoundedCornerShape(4.dp))
                .clip(RoundedCornerShape(4.dp))
                .background(Brush.linearGradient(listOf(Color.White, palette.accent, ribbon)))
                .border(1.dp, Color.White.copy(alpha = 0.9f), RoundedCornerShape(4.dp))
        )

        // Атласный бант поверх плечиков.
        Row(
            modifier = Modifier.align(Alignment.TopCenter).offset(y = if (featured) 24.dp else 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                Modifier.size(if (featured) 39.dp else 29.dp, if (featured) 26.dp else 19.dp)
                    .graphicsLayer { rotationZ = -22f }
                    .shadow(4.dp, RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .background(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.65f), ribbon, ribbon.copy(alpha = 0.8f))))
                    .border(0.8.dp, metal.copy(alpha = 0.9f), RoundedCornerShape(50))
            )
            Box(
                Modifier.size(if (featured) 39.dp else 29.dp, if (featured) 26.dp else 19.dp)
                    .graphicsLayer { rotationZ = 22f }
                    .shadow(4.dp, RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .background(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.65f), ribbon, ribbon.copy(alpha = 0.8f))))
                    .border(0.8.dp, metal.copy(alpha = 0.9f), RoundedCornerShape(50))
            )
            Box(
                Modifier.size(if (featured) 17.dp else 13.dp)
                    .shadow(3.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Color.White, palette.accent, ribbon)))
                    .border(0.8.dp, Color.White, CircleShape)
            )
        }

        // Подвеска-сердце на банте.
        Text(
            text = "♥",
            color = if (palette == LovePalette.NIGHT) Color(0xFFFFD1E0) else palette.deepAccent,
            fontSize = if (featured) 24.sp else 17.sp,
            modifier = Modifier.align(Alignment.TopCenter).offset(y = if (featured) 49.dp else 41.dp)
                .shadow(3.dp, CircleShape)
        )

        // Табличка с категорией — выглядит как отдельная эмалированная вставка.
        Column(
            modifier = Modifier.align(Alignment.Center)
                .offset(y = if (featured) 17.dp else 13.dp)
                .fillMaxWidth(0.70f)
                .height(if (featured) 79.dp else 60.dp)
                .shadow(5.dp, RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFFFF6E8), Color(0xFFEBD4C4), Color(0xFFFFF0E1))
                    )
                )
                .border(1.5.dp, Brush.linearGradient(listOf(Color.White, metal, Color.White)), RoundedCornerShape(16.dp))
                .padding(horizontal = 5.dp, vertical = if (featured) 7.dp else 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = category.symbol,
                color = ribbon,
                fontSize = if (featured) 17.sp else 12.sp,
                lineHeight = if (featured) 18.sp else 13.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = category.title,
                color = Color(0xFF4F2836),
                fontFamily = FontFamily.Serif,
                fontSize = if (featured) 12.sp else 9.sp,
                lineHeight = if (featured) 14.sp else 10.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }

        // Световые блики вокруг сосуда подчёркивают стекло, не перегружая композицию.
        Text(
            text = "✧",
            color = metal.copy(alpha = 0.92f),
            fontSize = if (featured) 15.sp else 11.sp,
            modifier = Modifier.align(Alignment.CenterStart).offset(x = if (featured) 11.dp else 8.dp, y = 8.dp)
        )
        Text(
            text = "✧",
            color = metal.copy(alpha = 0.78f),
            fontSize = if (featured) 13.sp else 10.sp,
            modifier = Modifier.align(Alignment.CenterEnd).offset(x = if (featured) (-10).dp else (-7).dp, y = 34.dp)
        )
    }
}

@Composable
private fun WishJarCategoryScreen(
    category: WishCategory,
    palette: LovePalette,
    currentWish: String?,
    isExhausted: Boolean,
    isFavorite: Boolean,
    jarRotation: Float,
    statusMessage: String?,
    onDraw: () -> Unit,
    onReshuffle: () -> Unit,
    onFavorite: () -> Unit,
    onWant: () -> Unit,
    onAnother: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(6.dp))
        Text(
            category.subtitle,
            color = palette.text.copy(alpha = 0.78f),
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
        GlassWishJar(
            category = category,
            palette = palette,
            featured = true,
            rotation = jarRotation,
            modifier = Modifier.padding(top = 5.dp).size(width = 226.dp, height = 272.dp)
        )
        Button(
            onClick = if (isExhausted && currentWish == null) onReshuffle else onDraw,
            modifier = Modifier.fillMaxWidth(0.84f).height(50.dp),
            shape = RoundedCornerShape(30.dp),
            colors = ButtonDefaults.buttonColors(containerColor = palette.accent)
        ) {
            Text(
                if (isExhausted && currentWish == null) "Перемешать записки ↻"
                else "Достать желание  ♡",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        AnimatedVisibility(
            visible = currentWish != null,
            enter = fadeIn(tween(300)) + scaleIn(initialScale = 0.88f, animationSpec = spring(dampingRatio = 0.55f)),
            exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.92f)
        ) {
            WishNoteCard(
                wish = currentWish.orEmpty(),
                palette = palette,
                isFavorite = isFavorite,
                onWant = onWant,
                onAnother = onAnother,
                onFavorite = onFavorite
            )
        }

        if (currentWish == null) {
            Spacer(Modifier.height(15.dp))
            Text(
                if (isExhausted) "В этой баночке пока не осталось новых записок."
                else "Одна записка уже ждёт, когда ты её достанешь. ✨",
                color = palette.text,
                fontFamily = FontFamily.Serif,
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(0.88f)
            )
        }
        statusMessage?.let {
            Text(
                it,
                color = palette.deepAccent,
                fontFamily = FontFamily.Serif,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 14.dp)
            )
        }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun WishNoteCard(
    wish: String,
    palette: LovePalette,
    isFavorite: Boolean,
    onWant: () -> Unit,
    onAnother: () -> Unit,
    onFavorite: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 15.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEED8)),
        elevation = CardDefaults.cardElevation(defaultElevation = 9.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 17.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "ВАШЕ МАЛЕНЬКОЕ ЖЕЛАНИЕ",
                color = Color(0xFF946477),
                fontSize = 9.sp,
                letterSpacing = 1.6.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(10.dp))
            Text(
                wish,
                color = Color(0xFF573F43),
                fontFamily = FontFamily.Serif,
                fontSize = 18.sp,
                lineHeight = 25.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = Color(0xFFB88A78).copy(alpha = 0.38f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onWant) {
                    Text("♡ Хочу!", color = palette.deepAccent, fontSize = 11.sp)
                }
                TextButton(onClick = onAnother) {
                    Text("↻ Другое", color = palette.deepAccent, fontSize = 11.sp)
                }
                TextButton(onClick = onFavorite) {
                    Text(
                        if (isFavorite) "★ Сохранено" else "☆ В избранное",
                        color = palette.deepAccent,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun WishHistoryPage(
    entries: List<WishHistoryEntry>,
    palette: LovePalette
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (entries.isEmpty()) {
            WishEmptyMessage("Здесь появятся желания, которые вы достали из баночек.", palette)
        } else {
            entries.forEach { entry ->
                WishListCard(
                    categoryTitle = WishJarRepository.categories.firstOrNull { it.id == entry.categoryId }?.title ?: "Желание",
                    wish = entry.wish,
                    palette = palette,
                    trailing = null
                )
            }
        }
    }
}

@Composable
private fun WishFavoritesPage(
    favorites: List<WishFavorite>,
    palette: LovePalette,
    onRemove: (WishFavorite) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (favorites.isEmpty()) {
            WishEmptyMessage("Сохраняйте понравившиеся желания — они будут ждать здесь. ♡", palette)
        } else {
            favorites.forEach { item ->
                WishListCard(
                    categoryTitle = WishJarRepository.categories.firstOrNull { it.id == item.categoryId }?.title ?: "Желание",
                    wish = item.wish,
                    palette = palette,
                    trailing = { onRemove(item) }
                )
            }
        }
    }
}

@Composable
private fun WishListCard(
    categoryTitle: String,
    wish: String,
    palette: LovePalette,
    trailing: (() -> Unit)?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.card.copy(alpha = 0.88f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    categoryTitle.uppercase(),
                    color = palette.accent,
                    fontSize = 9.sp,
                    letterSpacing = 1.1.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    wish,
                    color = palette.text,
                    fontFamily = FontFamily.Serif,
                    fontSize = 15.sp,
                    lineHeight = 21.sp
                )
            }
            trailing?.let {
                TextButton(onClick = it) {
                    Text("×", color = palette.accent, fontSize = 22.sp)
                }
            }
        }
    }
}

@Composable
private fun WishEmptyMessage(message: String, palette: LovePalette) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(top = 25.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = palette.card.copy(alpha = 0.86f))
    ) {
        Text(
            message,
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            color = palette.text,
            fontFamily = FontFamily.Serif,
            fontSize = 16.sp,
            lineHeight = 23.sp,
            textAlign = TextAlign.Center
        )
    }
}
