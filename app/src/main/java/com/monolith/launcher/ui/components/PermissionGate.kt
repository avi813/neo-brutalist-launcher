package com.monolith.launcher.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.monolith.launcher.ui.theme.MonolithDimens
import com.monolith.launcher.ui.theme.MonolithTheme

/**
 * Compact in-style runtime permission block for modules requiring OS permissions.
 * Strictly functional labels only.
 */
@Composable
fun PermissionGate(
    permissionLabel: String,
    onRequestPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MonolithTheme.colors
    val typography = MonolithTheme.typography

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BasicText(
            text = permissionLabel.uppercase(),
            style = typography.monoCaption.copy(color = colors.mutedText)
        )
        BrutalistButton(
            text = "GRANT",
            onClick = onRequestPermission,
            borderWidth = MonolithDimens.BorderMedium,
            shadowOffset = 3.dp,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            textStyle = typography.monoLabel
        )
    }
}
