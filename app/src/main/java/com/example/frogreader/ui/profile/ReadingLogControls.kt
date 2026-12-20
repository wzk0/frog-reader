package com.example.frogreader.ui.profile

import com.example.frogreader.ui.components.FlatSortTrigger
import com.example.frogreader.ui.components.FlatSortOption
import com.example.frogreader.ui.components.FlatDropdownMenu
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.frogreader.R
import com.example.frogreader.data.model.ReadingLogEntry
import com.example.frogreader.data.model.ReadingLogStatus
import com.example.frogreader.ui.components.SegmentContentRow
import com.example.frogreader.ui.components.segmentSlots

@Composable
internal fun ReadingLogFilterBar(
    entries: List<ReadingLogEntry>,
    pagerState: PagerState,
    enabled: Boolean,
    onFilter: (ReadingLogFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    val filters = ReadingLogFilter.entries
    val counts = remember(entries) {
        var reading = 0
        var finished = 0
        var abandoned = 0
        entries.forEach { entry ->
            when (entry.status) {
                ReadingLogStatus.IN_PROGRESS -> reading++
                ReadingLogStatus.FINISHED -> finished++
                ReadingLogStatus.ABANDONED -> abandoned++
            }
        }
        mapOf(
            ReadingLogFilter.ALL to entries.size,
            ReadingLogFilter.READING to reading,
            ReadingLogFilter.FINISHED to finished,
            ReadingLogFilter.ABANDONED to abandoned,
        )
    }
    val labels = filters.map { stringResource(readingLogFilterLabel(it)) }
    ProfilePagerTabs(labels, filters.map { counts.getValue(it) }, pagerState, enabled, modifier) {
        onFilter(filters[it])
    }
}

@Composable
internal fun ProfilePagerTabs(
    labels: List<String>,
    counts: List<Int>,
    pagerState: PagerState,
    enabled: Boolean,
    modifier: Modifier,
    onSelect: (Int) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val density = LocalDensity.current
    val largeText = density.fontScale > 1.25f
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val tabGap = 4.dp
    val tabShape = RoundedCornerShape(20.dp)
    val tabHeight = with(density) { maxOf(48.dp, 16.sp.toDp() + 13.sp.toDp() + 10.dp) }
    val tabHeightPx = with(density) { tabHeight.roundToPx() }
    val gapPx = with(density) { tabGap.roundToPx() }
    val radius = with(density) { CornerRadius(20.dp.toPx()) }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = colors.surfaceContainerHigh,
        tonalElevation = 0.dp,
    ) {
        BoxWithConstraints(
            Modifier
                .fillMaxWidth()
                .padding(4.dp)
                .selectableGroup(),
        ) {
            val columns = if (maxWidth < 340.dp && largeText) 2 else labels.size
            val weights = remember(columns) { List(columns) { 1f } }
            val width = constraints.maxWidth
            val bounds = remember(width, weights, gapPx, rtl, tabHeightPx) {
                val slots = segmentSlots(width, weights, gapPx, rtl).associateBy { it.index }
                labels.indices.map { index ->
                    val slot = slots[index % columns]
                    val top = (index / columns * (tabHeightPx + gapPx)).toFloat()
                    Rect(slot?.left ?: 0f, top, slot?.right ?: 0f, top + tabHeightPx)
                }
            }
            fun indicator(): RoundRect {
                // The page index changes halfway through a swipe, but the combined position is continuous.
                val position = (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                    .coerceIn(0f, labels.lastIndex.toFloat())
                val index = position.toInt()
                val next = (index + 1).coerceAtMost(labels.lastIndex)
                return RoundRect(lerp(bounds[index], bounds[next], position - index), radius)
            }

            ProfileTabGrid(labels.size, weights, tabGap, gapPx, rtl, Modifier.fillMaxWidth().drawWithCache {
                val path = Path()
                onDrawWithContent {
                    path.rewind()
                    path.addRoundRect(indicator())
                    drawPath(path, colors.primary)
                    clipPath(path, ClipOp.Difference) { this@onDrawWithContent.drawContent() }
                }
            }) { index ->
                val label = labels[index]
                val count = counts[index]
                ReadingLogFilterLabel(label, count, colors.onSurface, colors.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth().height(tabHeight).clip(tabShape)
                        .selectable(
                            selected = pagerState.settledPage == index,
                            enabled = enabled,
                            role = Role.Tab,
                            onClick = { onSelect(index) },
                        )
                        .semantics { contentDescription = "$label, $count" },
                )
            }

            // Clip the selected text to the same shape as the moving fill so foreground and background
            // stay paired throughout the transition, including in the high-contrast Beige theme.
            ProfileTabGrid(labels.size, weights, tabGap, gapPx, rtl,
                Modifier.matchParentSize().clearAndSetSemantics {}.drawWithCache {
                    val path = Path()
                    onDrawWithContent {
                        path.rewind()
                        path.addRoundRect(indicator())
                        clipPath(path) { this@onDrawWithContent.drawContent() }
                    }
                },
            ) { index ->
                ReadingLogFilterLabel(labels[index], counts[index], colors.onPrimary, colors.onPrimary,
                    modifier = Modifier.fillMaxWidth().height(tabHeight))
            }
        }
    }
}

@Composable
private fun ProfileTabGrid(
    count: Int,
    weights: List<Float>,
    rowGap: Dp,
    columnGapPx: Int,
    rtl: Boolean,
    modifier: Modifier,
    content: @Composable (Int) -> Unit,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(rowGap)) {
        val columns = weights.size
        repeat(count / columns) { row ->
            SegmentContentRow(weights, columnGapPx, rtl, Modifier.fillMaxWidth()) { column ->
                content(row * columns + column)
            }
        }
    }
}

@Composable
private fun ReadingLogFilterLabel(
    label: String,
    count: Int,
    countColor: Color,
    labelColor: Color,
    modifier: Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = count.toString(),
            modifier = Modifier.clearAndSetSemantics {},
            fontSize = 14.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Bold,
            style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum"),
            color = countColor,
            maxLines = 1,
        )
        Text(
            text = label,
            modifier = Modifier.clearAndSetSemantics {},
            fontSize = 10.5.sp,
            lineHeight = 13.sp,
            fontWeight = FontWeight.Medium,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun ReadingLogSortTrigger(
    sort: ReadingLogSort,
    expanded: Boolean,
    enabled: Boolean,
    visuallyEnabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = stringResource(R.string.reading_log_sort)
    val current = stringResource(sortLabel(sort))
    FlatSortTrigger(
        label = stringResource(sortShortLabel(sort)),
        description = title,
        expanded = expanded,
        enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp)
            .graphicsLayer { alpha = if (visuallyEnabled || enabled) 1f else 0.38f }
            .semantics(mergeDescendants = true) { contentDescription = "$title: $current" },
        onClick = onClick,
    )
}

@Composable
internal fun ReadingLogSortDropdown(
    expanded: Boolean,
    sort: ReadingLogSort,
    canReorder: Boolean,
    onDismiss: () -> Unit,
    onSelect: (ReadingLogSort) -> Unit,
) {
    FlatDropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
        Box(Modifier.widthIn(min = 236.dp, max = 280.dp)) {
            ReadingLogSortOptions(sort = sort, canReorder = canReorder, select = onSelect)
        }
    }
}

internal fun readingLogFilterLabel(filter: ReadingLogFilter): Int = when (filter) {
    ReadingLogFilter.ALL -> R.string.reading_log_filter_all
    ReadingLogFilter.READING -> R.string.reading_log_filter_reading
    ReadingLogFilter.FINISHED -> R.string.reading_log_finished
    ReadingLogFilter.ABANDONED -> R.string.reading_log_abandoned
}

internal fun sortShortLabel(sort: ReadingLogSort): Int = when (sort) {
    ReadingLogSort.FINISHED_NEWEST -> R.string.reading_log_sort_short_finished_newest
    ReadingLogSort.FINISHED_OLDEST -> R.string.reading_log_sort_short_finished_oldest
    ReadingLogSort.STARTED_NEWEST -> R.string.reading_log_sort_short_started_newest
    ReadingLogSort.STARTED_OLDEST -> R.string.reading_log_sort_short_started_oldest
    ReadingLogSort.MANUAL -> R.string.reading_log_sort_short_manual
}

@Composable
internal fun ReadingLogSortOptions(sort: ReadingLogSort, canReorder: Boolean, select: (ReadingLogSort) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.selectableGroup()) {
        ReadingLogSort.entries.forEach { option ->
            FlatSortOption(stringResource(sortLabel(option)), sort == option) { select(option) }
        }
        val hintRes = when {
            canReorder && sort == ReadingLogSort.MANUAL -> R.string.reading_log_manual_hint
            canReorder -> R.string.reading_log_partial_order_hint
            sort != ReadingLogSort.MANUAL -> R.string.reading_log_dates_hint
            else -> null
        }
        hintRes?.let {
            HorizontalDivider(
                modifier = Modifier.padding(top = 8.dp, bottom = 8.dp, start = 6.dp, end = 6.dp),
                color = colors.outlineVariant.copy(alpha = 0.7f),
            )
            Text(
                text = stringResource(it),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
    }
}
