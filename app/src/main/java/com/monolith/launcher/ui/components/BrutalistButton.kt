package com.monolith.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.monolith.launcher.ui.theme.MonolithDimens
import com.monolith.launcher.ui.theme.MonolithTheme

/**
 * Primary neo-brutalist tactile button with hard offset shadow, press-down mechanics,
 * and optional tiny accent indicator square.
 */
@Composable
fun BrutalistButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = MonolithTheme.typography.monoBodyBold,
    inverted: Boolean = false,
    showAccentPip: Boolean = false,
    borderWidth: Dp = MonolithDimens.BorderThick,
    shadowOffset: Dp = MonolithDimens.ShadowOffset,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    leadingGlyph: (@Composable (Color) -> Unit)? = null,
    trailingGlyph: (@Composable (Color) -> Unit)? = null,
    accessibilityLabel: String = text
) {
    val colors = MonolithTheme.colors

    BrutalistBox(
        modifier = modifier.semantics {
            role = Role.Button
            contentDescription = accessibilityLabel
        },
        borderWidth = borderWidth,
        shadowOffset = shadowOffset,
        inverted = inverted,
        onClick = onClick
    ) { isInvertedVisual ->
        val fg = if (isInvertedVisual) colors.onInk else colors.ink
        Row(
            modifier = Modifier
                .defaultMinSize(minHeight = 44.dp)
                .padding(contentPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (showAccentPip) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(colors.accent)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            if (leadingGlyph != null) {
                leadingGlyph(fg)
                Spacer(modifier = Modifier.width(8.dp))
            }
            BasicText(
                text = text.uppercase(),
                style = textStyle.copy(color = fg),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (trailingGlyph != null) {
                Spacer(modifier = Modifier.width(8.dp))
                trailingGlyph(fg)
            }
        }
    }
}
