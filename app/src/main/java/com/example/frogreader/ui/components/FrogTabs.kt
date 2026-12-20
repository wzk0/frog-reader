package com.example.frogreader.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

internal object FrogTabs {
    val padding = 4.dp
    val gap = 4.dp
    val itemHeight = 48.dp
    val indicatorRadius = 20.dp
    val containerRadius = indicatorRadius + padding
    val height = itemHeight + padding * 2

    // Shared by tab taps and Back. Direct drags retain the pager's native fling.
    val switchAnimation = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow,
        visibilityThreshold = 0.25f,
    )
}

// The moving indicator is the feedback. A ripple would paint another pill at the destination.
internal fun Modifier.frogTab(selected: Boolean, enabled: Boolean, onClick: () -> Unit) =
    selectable(
        selected = selected,
        enabled = enabled,
        role = Role.Tab,
        interactionSource = null,
        indication = null,
        onClick = onClick,
    )
