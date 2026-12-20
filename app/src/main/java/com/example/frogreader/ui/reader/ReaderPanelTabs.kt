package com.example.frogreader.ui.reader

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.frogreader.ui.components.FrogSegmentedControl
import com.example.frogreader.ui.components.FrogTabs
import kotlin.math.roundToInt

@Composable
internal fun ReaderPanelTabs(
    labels: List<Int>,
    selectedTab: Int,
    colors: ReaderColors,
    modifier: Modifier = Modifier,
    pagerProgress: (() -> Float)? = null,
    onSelect: (Int) -> Unit,
) {
    val titles = labels.map { stringResource(it) }
    val style = MaterialTheme.typography.labelLarge
    val measurer = rememberTextMeasurer()
    val widest = titles.maxOf { measurer.measure(it, style, maxLines = 1).size.width }
    val itemWidth = with(LocalDensity.current) { widest.toDp() } + 16.dp
    val minimumWidth = itemWidth * labels.size + FrogTabs.gap * (labels.size - 1) + FrogTabs.padding * 2
    val scroll = rememberScrollState()

    BoxWithConstraints(modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        // On narrow panels let the strip scroll instead of competing with indicator dragging.
        val overflow = minimumWidth > maxWidth
        val width = maxOf(minimumWidth, maxWidth)
        val viewport = constraints.maxWidth
        val density = LocalDensity.current
        val stride = with(density) { (itemWidth + FrogTabs.gap).toPx() }
        LaunchedEffect(selectedTab, viewport, stride, overflow) {
            if (overflow) {
                val center = (selectedTab + 0.5f) * stride + with(density) {
                    (FrogTabs.padding - FrogTabs.gap / 2).toPx()
                }
                scroll.animateScrollTo((center - viewport / 2f).roundToInt().coerceAtLeast(0))
            }
        }
        FrogSegmentedControl(
            count = labels.size,
            selectedIndex = selectedTab,
            onSelect = onSelect,
            itemRole = Role.Tab,
            pagerProgress = pagerProgress,
            containerColor = colors.control,
            indicatorColor = colors.selectedControl,
            contentColor = colors.onChromeVariant,
            selectedContentColor = colors.onSelectedControl,
            modifier = Modifier.horizontalScroll(scroll, enabled = overflow).width(width),
            padding = FrogTabs.padding,
            gap = FrogTabs.gap,
            containerRadius = FrogTabs.containerRadius,
            indicatorRadius = FrogTabs.indicatorRadius,
            minItemHeight = FrogTabs.itemHeight,
            dragSelectionEnabled = !overflow,
        ) { index, _, color ->
            Text(
                text = titles[index],
                color = color,
                style = style,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}
