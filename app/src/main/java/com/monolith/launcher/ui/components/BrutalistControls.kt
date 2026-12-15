package com.monolith.launcher.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.monolith.launcher.ui.theme.MonolithDimens
import com.monolith.launcher.ui.theme.MonolithTheme
import com.monolith.launcher.util.Haptics

@Composable
fun BrutalistDivider(
    modifier: Modifier = Modifier,
    thickness: Dp = MonolithDimens.BorderMedium
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(thickness)
            .background(MonolithTheme.colors.ink)
    )
}

/**
 * Custom square neo-brutalist toggle switch with hard-edged mechanical sliding thumb.
 */
@Composable
fun BrutalistToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null
) {
    val colors = MonolithTheme.colors
    val motion = MonolithTheme.motion
    val hapticsEnabled = MonolithTheme.hapticsEnabled
    val view = LocalView.current
    val density = LocalDensity.current

    val trackWidth = 52.dp
    val trackHeight = 28.dp
    val thumbSize = 20.dp
    val travelPx = with(density) { (trackWidth - thumbSize - 8.dp).toPx() }

    val progress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = motion.mechanicalSpring(),
        label = "toggle_slide"
    )

    Box(
        modifier = modifier
            .size(width = trackWidth, height = trackHeight)
            .background(if (checked) colors.ink else colors.surface, RectangleShape)
            .border(MonolithDimens.BorderMedium, colors.ink, RectangleShape)
            .semantics {
                role = Role.Switch
                if (label != null) contentDescription = label
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                Haptics.tick(view, hapticsEnabled)
                onCheckedChange(!checked)
            }
            .padding(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(thumbSize)
                .graphicsLayer { translationX = travelPx * progress }
                .background(if (checked) colors.onInk else colors.ink, RectangleShape),
            contentAlignment = Alignment.Center
        ) {
            if (checked && colors.hasAccent) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(colors.accent)
                )
            }
        }
    }
}

/**
 * Custom square segmented radio group. Active cell is inverted with thick divider rules.
 */
@Composable
fun <T> BrutalistRadioGroup(
    options: List<T>,
    selected: T,
    labelFor: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MonolithTheme.colors
    val typography = MonolithTheme.typography
    val hapticsEnabled = MonolithTheme.hapticsEnabled
    val view = LocalView.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .border(MonolithDimens.BorderMedium, colors.ink, RectangleShape)
    ) {
        options.forEachIndexed { index, option ->
            val isSelected = option == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .background(if (isSelected) colors.ink else colors.surface, RectangleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        if (!isSelected) {
                            Haptics.tick(view, hapticsEnabled)
                            onSelect(option)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                BasicText(
                    text = labelFor(option).uppercase(),
                    style = typography.monoLabel.copy(
                        color = if (isSelected) colors.onInk else colors.ink
                    ),
                    maxLines = 1
                )
            }
            if (index < options.lastIndex) {
                Box(
                    modifier = Modifier
                        .width(MonolithDimens.BorderMedium)
                        .height(44.dp)
                        .background(colors.ink)
                )
            }
        }
    }
}

/**
 * Custom discrete segmented block slider for settings such as refresh intervals.
 */
@Composable
fun <T> BrutalistStepSlider(
    steps: List<T>,
    selected: T,
    labelFor: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MonolithTheme.colors
    val typography = MonolithTheme.typography
    val hapticsEnabled = MonolithTheme.hapticsEnabled
    val view = LocalView.current
    val selectedIndex = steps.indexOf(selected).coerceAtLeast(0)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
                .border(MonolithDimens.BorderMedium, colors.ink, RectangleShape)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            steps.forEachIndexed { index, step ->
                val filled = index <= selectedIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(
                            if (filled) colors.ink else colors.surfaceAlt,
                            RectangleShape
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            if (step != selected) {
                                Haptics.tick(view, hapticsEnabled)
                                onSelect(step)
                            }
                        }
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            steps.forEachIndexed { index, step ->
                val active = index == selectedIndex
                BasicText(
                    text = labelFor(step).uppercase(),
                    style = typography.monoCaption.copy(
                        color = if (active) colors.ink else colors.mutedText
                    ),
                    modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        if (step != selected) {
                            Haptics.tick(view, hapticsEnabled)
                            onSelect(step)
                        }
                    }
                )
            }
        }
    }
}

/**
 * Custom sharp-edged inline expanding dropdown with animated hard-edge reveal.
 */
@Composable
fun <T> BrutalistDropdown(
    options: List<T>,
    selected: T,
    labelFor: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MonolithTheme.colors
    val typography = MonolithTheme.typography
    val motion = MonolithTheme.motion
    val hapticsEnabled = MonolithTheme.hapticsEnabled
    val view = LocalView.current
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .border(MonolithDimens.BorderMedium, colors.ink, RectangleShape)
            .background(colors.surface, RectangleShape)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    Haptics.tick(view, hapticsEnabled)
                    expanded = !expanded
                }
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            BasicText(
                text = labelFor(selected).uppercase(),
                style = typography.monoBodyBold.copy(color = colors.ink)
            )
            BrutalistChevronGlyph(color = colors.ink, pointUp = expanded)
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(animationSpec = motion.microTween()),
            exit = shrinkVertically(animationSpec = motion.microTween())
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                options.forEach { option ->
                    BrutalistDivider(thickness = MonolithDimens.BorderMedium)
                    val isSelected = option == selected
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .background(if (isSelected) colors.ink else colors.surfaceAlt)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                Haptics.tick(view, hapticsEnabled)
                                onSelect(option)
                                expanded = false
                            }
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        BasicText(
                            text = labelFor(option).uppercase(),
                            style = typography.monoBody.copy(
                                color = if (isSelected) colors.onInk else colors.ink
                            )
                        )
                        if (isSelected && colors.hasAccent) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(colors.accent)
                            )
                        }
                    }
                }
            }
        }
    }
}
