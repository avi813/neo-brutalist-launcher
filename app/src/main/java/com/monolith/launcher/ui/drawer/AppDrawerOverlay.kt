package com.monolith.launcher.ui.drawer

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.monolith.launcher.data.model.AppInfo
import com.monolith.launcher.data.model.LauncherSettings
import com.monolith.launcher.ui.components.BrutalistBox
import com.monolith.launcher.ui.components.BrutalistButton
import com.monolith.launcher.ui.components.BrutalistCloseGlyph
import com.monolith.launcher.ui.components.BrutalistDialog
import com.monolith.launcher.ui.components.BrutalistDivider
import com.monolith.launcher.ui.components.PaperGrainBackground
import com.monolith.launcher.ui.theme.MonolithDimens
import com.monolith.launcher.ui.theme.MonolithMotion
import com.monolith.launcher.ui.theme.MonolithTheme
import com.monolith.launcher.util.Haptics
import com.monolith.launcher.util.LauncherUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Full-screen neo-brutalist App Drawer overlay.
 * Opens ONLY via the APPS button with a hard geometric rectangular clip-path reveal
 * originating from the button's screen bounds, plus a staggered cascade of app names.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppDrawerOverlay(
    visible: Boolean,
    originBounds: Rect?,
    drawerState: DrawerUiState,
    searchQuery: String,
    settings: LauncherSettings,
    onSearchChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    onHideApp: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MonolithTheme.colors
    val typography = MonolithTheme.typography
    val motion = MonolithTheme.motion
    val hapticsEnabled = MonolithTheme.hapticsEnabled
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()

    var keepComposed by remember { mutableStateOf(visible) }
    val revealProgress = remember { Animatable(if (visible) 1f else 0f) }

    // Blocky app-launch expand state
    var launchingRect by remember { mutableStateOf<Rect?>(null) }
    val launchExpand = remember { Animatable(0f) }

    // Long-press app menu state
    var menuApp by remember { mutableStateOf<AppInfo?>(null) }

    // Active A-Z rail scrubbing letter
    var scrubbedLetter by remember { mutableStateOf<Char?>(null) }

    val listState = rememberLazyListState()

    LaunchedEffect(visible) {
        if (visible) {
            keepComposed = true
            listState.scrollToItem(0)
            if (motion.isEnabled) {
                revealProgress.snapTo(0f)
                revealProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = motion.transitionMs,
                        easing = MonolithMotion.CrispEaseOut
                    )
                )
            } else {
                revealProgress.snapTo(1f)
            }
        } else if (keepComposed) {
            menuApp = null
            scrubbedLetter = null
            if (motion.isEnabled) {
                revealProgress.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(
                        durationMillis = (motion.transitionMs * 0.85f).toInt(),
                        easing = MonolithMotion.CrispEaseOut
                    )
                )
            } else {
                revealProgress.snapTo(0f)
            }
            onClearSearch()
            keepComposed = false
        }
    }

    if (!keepComposed) return

    BackHandler(enabled = visible && menuApp == null) {
        onDismiss()
    }

    fun triggerAppLaunch(app: AppInfo, rowBounds: Rect?) {
        Haptics.press(view, hapticsEnabled)
        scope.launch {
            if (motion.isEnabled && rowBounds != null) {
                launchingRect = rowBounds
                launchExpand.snapTo(0f)
                launchExpand.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = 180,
                        easing = MonolithMotion.CrispEaseOut
                    )
                )
            }
            val androidRect = rowBounds?.let {
                android.graphics.Rect(
                    it.left.toInt(),
                    it.top.toInt(),
                    it.right.toInt(),
                    it.bottom.toInt()
                )
            }
            LauncherUtils.launchApp(context, app, androidRect)
            delay(60)
            launchingRect = null
            launchExpand.snapTo(0f)
            onDismiss()
        }
    }

    // Hard rectangular clip-path expanding from the APPS button's exact screen rect
    val progress = revealProgress.value
    val clipShape = remember(progress, originBounds) {
        GenericShape { size, _ ->
            val src = originBounds ?: Rect(
                left = size.width * 0.1f,
                top = size.height - 120f,
                right = size.width * 0.75f,
                bottom = size.height - 40f
            )
            val l = lerp(src.left, 0f, progress)
            val t = lerp(src.top, 0f, progress)
            val r = lerp(src.right, size.width, progress)
            val b = lerp(src.bottom, size.height, progress)
            addRect(Rect(l, t, r, b))
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                clip = true
                shape = clipShape
            }
    ) {
        PaperGrainBackground(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .imePadding()
                    .padding(horizontal = MonolithDimens.Grid2, vertical = MonolithDimens.Grid)
            ) {
                // Header: APPS count + CLOSE button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BasicText(
                            text = "APPS",
                            style = typography.displayMedium.copy(color = colors.ink)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        BasicText(
                            text = "[${drawerState.totalVisibleCount}]",
                            style = typography.monoLabel.copy(color = colors.mutedText)
                        )
                    }

                    BrutalistButton(
                        text = "CLOSE",
                        onClick = onDismiss,
                        borderWidth = MonolithDimens.BorderMedium,
                        shadowOffset = 3.dp,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        textStyle = typography.monoLabel,
                        trailingGlyph = { fg -> BrutalistCloseGlyph(color = fg, size = 12.dp) }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Sharp-boxed monospace Search Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .background(colors.surface, RectangleShape)
                        .border(MonolithDimens.BorderThick, colors.ink, RectangleShape)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BasicText(
                        text = ">",
                        style = typography.monoBodyBold.copy(color = colors.accent)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            BasicText(
                                text = "SEARCH",
                                style = typography.monoBody.copy(color = colors.mutedText)
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onSearchChange,
                            singleLine = true,
                            textStyle = typography.monoBodyBold.copy(color = colors.ink),
                            cursorBrush = SolidColor(colors.ink),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                            keyboardActions = KeyboardActions(
                                onGo = {
                                    if (settings.searchAutoLaunch) {
                                        drawerState.singleMatch?.let { sole ->
                                            triggerAppLaunch(sole, null)
                                        }
                                    }
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .semantics { contentDescription = "Search apps" }
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    Haptics.tick(view, hapticsEnabled)
                                    onClearSearch()
                                }
                                .padding(6.dp)
                        ) {
                            BrutalistCloseGlyph(color = colors.ink, size = 14.dp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                BrutalistDivider(thickness = MonolithDimens.BorderThick)

                // List + optional A-Z Index Rail
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    if (drawerState.items.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            BasicText(
                                text = if (searchQuery.isNotEmpty()) "NO MATCHES" else "NO APPS",
                                style = typography.monoLabel.copy(color = colors.mutedText)
                            )
                        }
                    } else {
                        Row(modifier = Modifier.fillMaxSize()) {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                contentPadding = PaddingValues(bottom = 24.dp)
                            ) {
                                itemsIndexed(
                                    items = drawerState.items,
                                    key = { _, item -> item.key }
                                ) { index, item ->
                                    // Short staggered cascade for initial visible rows on drawer open
                                    val cascadeOffset = if (motion.isFull && index < 12) {
                                        val rowStart = (index * 0.045f).coerceAtMost(0.5f)
                                        val local = ((progress - rowStart) / (1f - rowStart)).coerceIn(0f, 1f)
                                        (1f - local) * 28f
                                    } else {
                                        0f
                                    }

                                    when (item) {
                                        is DrawerItem.SectionHeader -> {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .animateItem(
                                                        fadeInSpec = motion.microTween(),
                                                        fadeOutSpec = motion.microTween(),
                                                        placementSpec = motion.mechanicalSpring()
                                                    )
                                                    .graphicsLayer { translationY = cascadeOffset }
                                                    .padding(top = 12.dp, bottom = 4.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .background(colors.ink, RectangleShape)
                                                        .padding(horizontal = 10.dp, vertical = 2.dp)
                                                ) {
                                                    BasicText(
                                                        text = item.letter.toString(),
                                                        style = typography.monoLabel.copy(color = colors.onInk)
                                                    )
                                                }
                                            }
                                        }

                                        is DrawerItem.AppEntry -> {
                                            DrawerAppRow(
                                                app = item.app,
                                                query = searchQuery,
                                                onTap = { bounds -> triggerAppLaunch(item.app, bounds) },
                                                onLongPress = {
                                                    Haptics.longPress(view, hapticsEnabled)
                                                    menuApp = item.app
                                                },
                                                modifier = Modifier
                                                    .animateItem(
                                                        fadeInSpec = motion.microTween(),
                                                        fadeOutSpec = motion.microTween(),
                                                        placementSpec = motion.mechanicalSpring()
                                                    )
                                                    .graphicsLayer { translationY = cascadeOffset }
                                            )
                                        }
                                    }
                                }
                            }

                            if (settings.showAzRail &&
                                searchQuery.isEmpty() &&
                                drawerState.availableLetters.size > 1
                            ) {
                                AzIndexRail(
                                    letters = drawerState.availableLetters,
                                    activeLetter = scrubbedLetter,
                                    onLetterSelected = { letter ->
                                        if (scrubbedLetter != letter) {
                                            scrubbedLetter = letter
                                            Haptics.tick(view, hapticsEnabled)
                                            drawerState.letterIndexMap[letter]?.let { idx ->
                                                scope.launch {
                                                    listState.scrollToItem(idx)
                                                }
                                            }
                                        }
                                    },
                                    onScrubEnd = { scrubbedLetter = null }
                                )
                            }
                        }
                    }

                    // Animated inverted Letter-Preview Block during A-Z rail scrubbing
                    androidx.compose.animation.AnimatedVisibility(
                        visible = scrubbedLetter != null,
                        enter = fadeIn(tween(motion.microMs)),
                        exit = fadeOut(tween(motion.microMs)),
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 44.dp)
                    ) {
                        BrutalistBox(
                            inverted = true,
                            borderWidth = MonolithDimens.BorderThick,
                            shadowOffset = MonolithDimens.ShadowOffset
                        ) {
                            Box(
                                modifier = Modifier.size(64.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                BasicText(
                                    text = (scrubbedLetter ?: ' ').toString(),
                                    style = typography.displayLarge.copy(color = colors.onInk)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Blocky expand overlay transition on app launch
        val expandRect = launchingRect
        if (expandRect != null) {
            val t = launchExpand.value
            val expandShape = remember(t, expandRect) {
                GenericShape { size, _ ->
                    addRect(
                        Rect(
                            left = lerp(expandRect.left, 0f, t),
                            top = lerp(expandRect.top, 0f, t),
                            right = lerp(expandRect.right, size.width, t),
                            bottom = lerp(expandRect.bottom, size.height, t)
                        )
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        clip = true
                        shape = expandShape
                    }
                    .background(colors.ink)
            )
        }

        // Long-press app actions popup (App Info, Hide, Uninstall)
        val activeMenuApp = menuApp
        BrutalistDialog(
            visible = activeMenuApp != null,
            title = activeMenuApp?.uppercaseLabel ?: "",
            onDismiss = { menuApp = null }
        ) {
            if (activeMenuApp != null) {
                BrutalistButton(
                    text = "APP INFO",
                    onClick = {
                        menuApp = null
                        LauncherUtils.openAppInfo(context, activeMenuApp)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                BrutalistButton(
                    text = "HIDE",
                    onClick = {
                        menuApp = null
                        onHideApp(activeMenuApp.id)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                BrutalistButton(
                    text = "UNINSTALL",
                    onClick = {
                        menuApp = null
                        LauncherUtils.uninstallApp(context, activeMenuApp)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    inverted = true
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerAppRow(
    app: AppInfo,
    query: String,
    onTap: (Rect?) -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MonolithTheme.colors
    val typography = MonolithTheme.typography
    val motion = MonolithTheme.motion

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var rowBounds by remember { mutableStateOf<Rect?>(null) }

    val shiftX by animateFloatAsState(
        targetValue = if (isPressed) 6f else 0f,
        animationSpec = motion.microTween(),
        label = "app_row_shift"
    )

    val displayString: AnnotatedString = remember(app.uppercaseLabel, query, isPressed, colors) {
        buildHighlightedLabel(
            text = app.uppercaseLabel,
            query = query.trim(),
            isRowInverted = isPressed,
            ink = colors.ink,
            onInk = colors.onInk
        )
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { coords -> rowBounds = coords.boundsInRoot() }
                .background(if (isPressed) colors.ink else colors.surface)
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = { onTap(rowBounds) },
                    onLongClick = onLongPress
                )
                .padding(horizontal = 6.dp, vertical = 12.dp)
                .graphicsLayer { translationX = shiftX },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            BasicText(
                text = displayString,
                style = typography.displaySmall.copy(
                    color = if (isPressed) colors.onInk else colors.ink
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (app.isWorkProfile) {
                Spacer(modifier = Modifier.width(8.dp))
                BasicText(
                    text = "[W]",
                    style = typography.monoCaption.copy(
                        color = if (isPressed) colors.onInk else colors.mutedText
                    )
                )
            }
        }
        BrutalistDivider(thickness = MonolithDimens.BorderMedium)
    }
}

@Composable
private fun AzIndexRail(
    letters: List<Char>,
    activeLetter: Char?,
    onLetterSelected: (Char) -> Unit,
    onScrubEnd: () -> Unit
) {
    val colors = MonolithTheme.colors
    val typography = MonolithTheme.typography
    var railHeightPx by remember { mutableStateOf(1f) }

    fun letterAtY(y: Float): Char? {
        if (letters.isEmpty() || railHeightPx <= 0f) return null
        val index = ((y / railHeightPx) * letters.size).toInt().coerceIn(0, letters.lastIndex)
        return letters[index]
    }

    Column(
        modifier = Modifier
            .padding(start = 8.dp, top = 8.dp, bottom = 16.dp)
            .width(26.dp)
            .fillMaxHeight()
            .border(MonolithDimens.BorderMedium, colors.ink, RectangleShape)
            .background(colors.surface, RectangleShape)
            .onGloballyPositioned { railHeightPx = it.size.height.toFloat().coerceAtLeast(1f) }
            .pointerInput(letters) {
                detectTapGestures(
                    onPress = { offset ->
                        letterAtY(offset.y)?.let(onLetterSelected)
                        tryAwaitRelease()
                        onScrubEnd()
                    }
                )
            }
            .pointerInput(letters) {
                detectVerticalDragGestures(
                    onDragStart = { offset -> letterAtY(offset.y)?.let(onLetterSelected) },
                    onVerticalDrag = { change, _ ->
                        change.consume()
                        letterAtY(change.position.y)?.let(onLetterSelected)
                    },
                    onDragEnd = onScrubEnd,
                    onDragCancel = onScrubEnd
                )
            }
            .semantics { contentDescription = "A to Z index rail" },
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        letters.forEach { letter ->
            val isActive = letter == activeLetter
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (isActive) colors.accent else androidx.compose.ui.graphics.Color.Transparent),
                contentAlignment = Alignment.Center
            ) {
                BasicText(
                    text = letter.toString(),
                    style = typography.monoCaption.copy(
                        color = if (isActive) colors.onAccent else colors.ink
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

private fun buildHighlightedLabel(
    text: String,
    query: String,
    isRowInverted: Boolean,
    ink: androidx.compose.ui.graphics.Color,
    onInk: androidx.compose.ui.graphics.Color
): AnnotatedString {
    if (query.isEmpty()) return AnnotatedString(text)
    val upperQuery = query.uppercase()
    val startIndex = text.indexOf(upperQuery)
    if (startIndex < 0) return AnnotatedString(text)
    val endIndex = (startIndex + upperQuery.length).coerceAtMost(text.length)

    return buildAnnotatedString {
        append(text)
        addStyle(
            style = SpanStyle(
                background = if (isRowInverted) onInk else ink,
                color = if (isRowInverted) ink else onInk
            ),
            start = startIndex,
            end = endIndex
        )
    }
}
