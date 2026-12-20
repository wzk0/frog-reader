package com.example.frogreader.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.dismiss
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.frogreader.R
import kotlinx.coroutines.delay

/** One themed presentation for transient messages, including Undo, throughout the app. */
@Composable
fun FrogSnackbarHost(hostState: SnackbarHostState, modifier: Modifier = Modifier) {
    val current = hostState.currentSnackbarData
    val accessibility = LocalAccessibilityManager.current
    val title = stringResource(R.string.notification_pane_title)
    val lift = with(LocalDensity.current) { 24.dp.roundToPx() }
    // Keep Material's queue/result contract and accessible reading time. Animation uses
    // Compose's duration scale, so disabling system animations also disables this motion.
    LaunchedEffect(current, accessibility) {
        if (current != null) {
            val duration = frogSnackbarDurationMillis(current.visuals.duration)
            val timeout = accessibility?.calculateRecommendedTimeoutMillis(
                originalTimeoutMillis = duration,
                containsIcons = true,
                containsText = true,
                containsControls = current.visuals.actionLabel != null || current.visuals.withDismissAction,
            ) ?: duration
            delay(timeout)
            current.dismiss()
        }
    }
    AnimatedContent(
        targetState = current,
        modifier = modifier.widthIn(max = 560.dp).fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter,
        transitionSpec = {
            // Finish most of an outgoing message before bringing in its successor.
            val enterDelay = if (initialState != null && targetState != null) 120 else 0
            ((fadeIn(tween(240, enterDelay)) +
                slideInVertically(tween(280, enterDelay, LinearOutSlowInEasing)) { lift } +
                scaleIn(tween(280, enterDelay, LinearOutSlowInEasing), initialScale = .98f)) togetherWith
                (fadeOut(tween(180)) +
                    slideOutVertically(tween(200, easing = FastOutSlowInEasing)) { lift / 2 } +
                    scaleOut(tween(200), targetScale = .98f))).using(null)
        },
        label = "frogSnackbar",
    ) { data ->
        if (data != null) {
            val active = data == current
            FrogSnackbar(
                data = data,
                enabled = active,
                modifier = if (active) Modifier.semantics {
                    liveRegion = LiveRegionMode.Polite
                    paneTitle = title
                    dismiss { data.dismiss(); true }
                } else Modifier.clearAndSetSemantics { },
            )
        }
    }
}

internal fun frogSnackbarDurationMillis(duration: SnackbarDuration): Long = when (duration) {
    SnackbarDuration.Short -> 4_000L
    SnackbarDuration.Long -> 10_000L
    SnackbarDuration.Indefinite -> Long.MAX_VALUE
}

/** Separate from the queue so previews can exercise actions without a timer. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun FrogSnackbar(data: SnackbarData, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.large
    val action = data.visuals.actionLabel
    BoxWithConstraints(modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        val separateAction = maxWidth < 320.dp || LocalDensity.current.fontScale > 1.3f ||
            (action?.length ?: 0) > 5
        Snackbar(
            // Material's Snackbar owns its elevation. Clip outside its Surface to
            // keep the native layout and inverse colors without the cast shadow.
            modifier = Modifier.fillMaxWidth().clip(shape),
            shape = shape,
            actionOnNewLine = action != null && separateAction,
            action = action?.let { label ->
                {
                    Button(
                        onClick = data::performAction,
                        enabled = enabled,
                        shapes = ButtonDefaults.shapes(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primaryContainer,
                            contentColor = colors.onPrimaryContainer,
                        ),
                        contentPadding = ButtonDefaults.ExtraSmallContentPadding,
                        elevation = null,
                    ) { Text(label, style = MaterialTheme.typography.labelLarge) }
                }
            },
            dismissAction = if (data.visuals.withDismissAction) {
                {
                    IconButton(onClick = data::dismiss, enabled = enabled) {
                        Icon(Icons.Rounded.Close, stringResource(R.string.notification_dismiss))
                    }
                }
            } else null,
        ) {
            Text(data.visuals.message, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
