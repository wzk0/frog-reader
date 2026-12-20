package com.example.frogreader.ui.reader

import androidx.compose.material.icons.rounded.SwapHoriz
import com.example.frogreader.ui.components.SpaceBeforeHeading
import com.example.frogreader.ui.components.SpaceAfterHeading
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import com.example.frogreader.ui.components.connectedCardShape
import com.example.frogreader.ui.components.connectedCard
import com.example.frogreader.ui.components.ConnectedCardGap
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DensityLarge
import androidx.compose.material.icons.rounded.DensitySmall
import androidx.compose.material.icons.rounded.FormatAlignJustify
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.InvertColors
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Superscript
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.UnfoldLess
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.frogreader.R
import com.example.frogreader.ui.components.FrogSegmentedControl
import com.example.frogreader.data.AppSettings
import com.example.frogreader.data.model.ReaderChromeStyle
import com.example.frogreader.data.AppTheme
import com.example.frogreader.data.CustomFontGroup
import com.example.frogreader.data.ReaderFont
import com.example.frogreader.data.groupCustomFonts
import com.example.frogreader.data.storeBookFontFamily
import com.example.frogreader.ui.theme.customFontPreviewFamily
import com.example.frogreader.data.selectCustomFont
import com.example.frogreader.data.selectCustomFontFamily
import com.example.frogreader.data.refreshCustomFontFamily
import com.example.frogreader.data.removeCustomFontFiles
import com.example.frogreader.data.model.Book
import com.example.frogreader.data.model.BookFormat
import com.example.frogreader.data.model.PublisherStyle
import com.example.frogreader.data.model.Quote
import com.example.frogreader.ui.theme.customFontFamily
import com.example.frogreader.ui.theme.bundledFontFamilyForCss
import com.example.frogreader.ui.theme.publisherFontFamily
import com.example.frogreader.data.ReaderSettings
import com.example.frogreader.data.ReadingMode
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Contents / bookmarks / quotes tabs, shown inside the pull-up panel of the
 * bottom bar (same surface as the reader settings — no modal sheet).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderPanelsContent(
    colorScheme: ColorScheme,
    ready: ReaderState.Ready,
    book: Book?,
    currentChapter: Int,
    chapterStartPages: List<Int>?,
    /** Optional styling for the fixed tab header. */
    modifier: Modifier = Modifier,
    onChapterClick: (ReaderNavigationTarget) -> Unit,
    onBookmarkClick: (Int) -> Unit,
    onRemoveBookmark: (String) -> Unit,
    onCopyQuote: (String) -> Unit,
    onQuoteClick: (Quote) -> Unit,
    onRemoveQuote: (String) -> Unit,
    /** Whether the page being read is bookmarked, and its toggle. */
    bookmarked: Boolean = false,
    onToggleBookmark: () -> Unit = {},
    /** Exact nav anchor when one spine chapter contains several subchapters. */
    currentNavigationIndex: Int? = null,
    /** Changes when the Contents button opens the panel again. */
    openRequest: Int = 0,
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(openRequest) { tab = 0 }

    // Match the reader surface even while the app-wide theme is transitioning.
    MaterialTheme(colorScheme = colorScheme) {
        Column(Modifier.fillMaxSize()) {
            val tabs: @Composable () -> Unit = {
                listOf(R.string.reader_contents, R.string.reader_bookmarks, R.string.reader_quotes)
                    .forEachIndexed { index, label ->
                        Tab(
                            selected = tab == index,
                            onClick = { tab = index },
                            unselectedContentColor = colorScheme.onSurfaceVariant,
                            text = { Text(stringResource(label), maxLines = 1) },
                        )
                    }
            }
            val fontScale = LocalDensity.current.fontScale
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                if (maxWidth < 280.dp || fontScale > 1.25f) {
                    PrimaryScrollableTabRow(
                        selectedTabIndex = tab,
                        containerColor = colorScheme.surfaceContainerLow,
                        contentColor = colorScheme.primary,
                        edgePadding = 0.dp,
                        divider = {},
                        modifier = modifier.clip(RoundedCornerShape(16.dp)),
                        tabs = tabs,
                    )
                } else {
                    PrimaryTabRow(
                        selectedTabIndex = tab,
                        containerColor = colorScheme.surfaceContainerLow,
                        contentColor = colorScheme.primary,
                        divider = {},
                        modifier = modifier.clip(RoundedCornerShape(16.dp)),
                        tabs = tabs,
                    )
                }
            }

            Box(Modifier.weight(1f)) {
                when (tab) {
                    0 -> ContentsTab(ready, currentChapter, chapterStartPages, onChapterClick, currentNavigationIndex, openRequest)
                    1 -> BookmarksTab(
                        ready, book, bookmarked, onToggleBookmark,
                        onBookmarkClick, onRemoveBookmark,
                    )
                    else -> QuotesTab(ready, book, onCopyQuote, onQuoteClick, onRemoveQuote)
                }
            }
        }
    }
}

/**
 * The table of contents as a collapsible tree: parts contain books contain
 * chapters (chapter depths come from the file's own hierarchy). Group rows
 * expand/collapse their subtree with the chevron; every row still jumps to
 * its chapter, and the right edge shows the page it starts on.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ContentsTab(
    ready: ReaderState.Ready,
    currentChapter: Int,
    chapterStartPages: List<Int>?,
    onChapterClick: (ReaderNavigationTarget) -> Unit,
    currentNavigationIndex: Int?,
    openRequest: Int,
) {
    val entries = ready.navigation
    val tree = remember(entries) { ReaderContentsTree(entries.map { it.depth }) }
    val currentEntryIndex = remember(entries, currentChapter, currentNavigationIndex) {
        currentNavigationIndex?.takeIf { it in entries.indices } ?: entries.indexOfFirst { entry ->
            (entry.target as? ReaderNavigationTarget.ReadingOrder)?.chapterIndex == currentChapter
        }.takeIf { it >= 0 }
    }
    val collapsed = remember(tree) {
        val expanded = currentEntryIndex?.let { tree.ancestorsOf(it) + it }.orEmpty().toSet()
        mutableStateMapOf<Int, Boolean>().apply {
            tree.isGroup.indices.forEach { index ->
                if (tree.isGroup[index]) put(index, index !in expanded)
            }
        }
    }
    val visibleIndices by remember(tree, collapsed) {
        derivedStateOf { tree.visibleIndices { collapsed[it] == true } }
    }
    val haptics = LocalHapticFeedback.current
    val scheme = MaterialTheme.colorScheme
    val followCurrentEntry = ready.book.format != BookFormat.MD
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = tree.visiblePositionOf(currentEntryIndex, visibleIndices),
    )
    var previousOpenRequest by remember(tree) { mutableIntStateOf(Int.MIN_VALUE) }
    LaunchedEffect(tree, currentEntryIndex, openRequest, followCurrentEntry) {
        val opening = previousOpenRequest != openRequest
        // Keep the Markdown outline anchored while navigating its headings.
        if (!opening && !followCurrentEntry) return@LaunchedEffect
        var revealedRows = false
        currentEntryIndex?.let { current ->
            (tree.ancestorsOf(current) + current).forEach { index ->
                if (tree.isGroup[index] && collapsed[index] != false) {
                    collapsed[index] = false
                    revealedRows = true
                }
            }
        }
        if (revealedRows) withFrameNanos { }
        val visible = tree.visibleIndices { collapsed[it] == true }
        if (visible.isEmpty()) return@LaunchedEffect
        val target = tree.visiblePositionOf(currentEntryIndex, visible)
        previousOpenRequest = openRequest
        if (opening) {
            listState.scrollToItem(target)
        } else if (listState.layoutInfo.visibleItemsInfo.none { it.index == target }) {
            // A tapped row stays under the finger. Only bring the current row
            // into view if navigation elsewhere moved it outside this viewport.
            listState.animateScrollToItem(target)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
    ) {
        if (!ready.globalCoordinatesReady) Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LoadingIndicator(Modifier.size(24.dp), color = scheme.primary)
            Spacer(Modifier.width(10.dp))
            Text(
                text = stringResource(R.string.reader_loading_chapters),
                style = MaterialTheme.typography.labelLarge,
                color = scheme.onSurfaceVariant,
            )
        }
        LazyColumn(
            state = listState,
            contentPadding = ReaderListPadding,
            modifier = Modifier.fillMaxWidth().weight(1f),
        ) {
            itemsIndexed(
                items = visibleIndices,
                key = { _, index -> index },
                contentType = { _, index -> if (tree.isGroup[index]) "group" else "chapter" },
            ) { visibleIndex, index ->
                val entry = entries[index]
                val group = tree.isGroup[index]
                val isCurrent = index == currentEntryIndex
                val previous = visibleIndices.getOrNull(visibleIndex - 1)
                val startsSection = group || previous != null && tree.parent[previous] != tree.parent[index]
                val title = entry.title ?: stringResource(R.string.reader_chapter_n, index + 1)
                val titleParts = remember(title, group) {
                    if (group) contentsGroupTitle(title) else null to title.replace('\n', ' ')
                }
                val rowBackground = animateColorAsState(
                    contentsRowBackground(scheme, current = isCurrent, group = group),
                    animationSpec = readerChapterSwitchSpec(),
                    label = "contentsCurrentRow",
                )
                val next = visibleIndices.getOrNull(visibleIndex + 1)
                val endsSection = group || next == null || tree.isGroup[next] || tree.parent[next] != tree.parent[index]
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = 14.dp * tree.depth[index].coerceAtMost(4),
                            top = when {
                                visibleIndex == 0 -> 0.dp
                                startsSection -> 10.dp
                                else -> ConnectedCardGap
                            },
                        )
                        .animateItem()
                        .connectedCard(scheme, connectedCardShape(first = visibleIndex == 0 || startsSection, last = endsSection))
                        .background(rowBackground.value)
                        .semantics { selected = isCurrent }
                        .clickable { onChapterClick(entry.target) }
                        .heightIn(min = 48.dp)
                        .padding(start = 14.dp, end = if (group) 2.dp else 14.dp),
                ) {
                    Column(Modifier.weight(1f).padding(vertical = if (group) 14.dp else 12.dp)) {
                        titleParts.first?.let { prefix ->
                            Text(
                                text = prefix,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = scheme.primary,
                            )
                            Spacer(Modifier.height(4.dp))
                        }
                        Text(
                            text = titleParts.second,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (group || isCurrent && followCurrentEntry) {
                                FontWeight.SemiBold
                            } else {
                                FontWeight.Normal
                            },
                            color = scheme.onSurface,
                        )
                    }
                    val page = (entry.target as? ReaderNavigationTarget.ReadingOrder)
                        ?.chapterIndex?.let { chapterStartPages?.getOrNull(it) }
                        ?.takeIf { it >= 0 }
                    if (page != null) {
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "${page + 1}",
                            style = MaterialTheme.typography.labelMedium,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                    if (group) {
                        val isCollapsed = collapsed[index] == true
                        val rotation = animateFloatAsState(if (isCollapsed) 0f else 180f, label = "contentsChevron")
                        IconButton(onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                            collapsed[index] = !isCollapsed
                        }) {
                            Icon(
                                Icons.Rounded.ExpandMore,
                                contentDescription = stringResource(
                                    if (isCollapsed) R.string.reader_expand_section else R.string.reader_collapse_section,
                                ),
                                tint = scheme.primary,
                                modifier = Modifier.graphicsLayer { rotationZ = rotation.value },
                            )
                        }
                    }
                }
            }
        }
    }
}

private val ReaderListPadding = PaddingValues(top = 8.dp, bottom = 16.dp)
// Trailing icon buttons already provide their own inset around each glyph.
private val ReaderAnnotationPadding = PaddingValues(start = 18.dp, end = 10.dp, top = 16.dp, bottom = 16.dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BookmarksTab(
    ready: ReaderState.Ready,
    book: Book?,
    bookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onBookmarkClick: (Int) -> Unit,
    onRemoveBookmark: (String) -> Unit,
) {
    val bookmarks = book?.bookmarks.orEmpty()
    Column(Modifier.fillMaxSize()) {
        // Bookmarking the page being read lives here now that the top bar
        // hosts search instead of the bookmark toggle.
        Surface(
            onClick = onToggleBookmark,
            color = MaterialTheme.colorScheme.primary.copy(alpha = if (bookmarked) 0.14f else 0.08f),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Icon(
                    imageVector = if (bookmarked) {
                        Icons.Rounded.Bookmark
                    } else {
                        Icons.Rounded.BookmarkBorder
                    },
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = stringResource(
                        if (bookmarked) {
                            R.string.reader_bookmark_remove_here
                        } else {
                            R.string.reader_bookmark_here
                        },
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        if (bookmarks.isEmpty()) {
            EmptyTabHint(stringResource(R.string.reader_bookmarks_empty))
            return@Column
        }
        BookmarkList(ready, bookmarks, onBookmarkClick, onRemoveBookmark)
    }
}

@Composable
private fun BookmarkList(
    ready: ReaderState.Ready,
    bookmarks: List<com.example.frogreader.data.model.Bookmark>,
    onBookmarkClick: (Int) -> Unit,
    onRemoveBookmark: (String) -> Unit,
) {
    LazyColumn(
        contentPadding = ReaderListPadding,
        verticalArrangement = Arrangement.spacedBy(ConnectedCardGap),
    ) {
        itemsIndexed(bookmarks, key = { _, item -> item.id }) { index, bookmark ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .animateItem()
                    .connectedCard(MaterialTheme.colorScheme, connectedCardShape(index, bookmarks.size))
                    // A bookmark whose passage is not in this file cannot be
                    // jumped to. Better to say so than to seek to whatever
                    // happens to sit at the old index now.
                    .clickable(enabled = !bookmark.orphaned) {
                        onBookmarkClick(bookmark.flatIndex)
                    }
                    .padding(ReaderAnnotationPadding),
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = if (bookmark.orphaned) {
                            stringResource(R.string.reader_bookmark_orphaned)
                        } else {
                            ready.chapterTitles.getOrNull(bookmark.chapterIndex)
                                ?: stringResource(R.string.reader_chapter_n, bookmark.chapterIndex + 1)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (bookmark.orphaned) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = bookmark.preview,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (bookmark.orphaned) {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(onClick = { onRemoveBookmark(bookmark.id) }) {
                    Icon(
                        Icons.Rounded.Delete,
                        contentDescription = stringResource(R.string.reader_remove),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
internal fun QuotesTab(
    ready: ReaderState.Ready,
    book: Book?,
    onCopyQuote: (String) -> Unit,
    onQuoteClick: (Quote) -> Unit,
    onRemoveQuote: (String) -> Unit,
) {
    val quotes = book?.quotes.orEmpty()
    if (quotes.isEmpty()) {
        EmptyTabHint(stringResource(R.string.reader_quotes_empty))
        return
    }
    LazyColumn(
        contentPadding = ReaderListPadding,
        verticalArrangement = Arrangement.spacedBy(ConnectedCardGap),
    ) {
        itemsIndexed(quotes, key = { _, item -> item.id }) { index, quote ->
            // A quote saved before anchors existed, or one whose book file was
            // replaced under it, has nowhere to jump to — it still copies.
            val anchored = quote.startItem >= 0
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier
                    .fillMaxWidth()
                    .animateItem()
                    .connectedCard(MaterialTheme.colorScheme, connectedCardShape(index, quotes.size))
                    .then(
                        if (anchored) {
                            Modifier.clickable { onQuoteClick(quote) }
                        } else {
                            Modifier
                        },
                    )
                    .padding(ReaderAnnotationPadding),
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = ready.chapterTitles.getOrNull(quote.chapterIndex)
                            ?: stringResource(R.string.reader_chapter_n, quote.chapterIndex + 1),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "“${quote.text}”",
                        style = MaterialTheme.typography.bodyMedium,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                    )
                }
                IconButton(onClick = { onCopyQuote(quote.text) }) {
                    Icon(
                        Icons.Rounded.ContentCopy,
                        contentDescription = stringResource(R.string.selection_copy),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = { onRemoveQuote(quote.id) }) {
                    Icon(
                        Icons.Rounded.Delete,
                        contentDescription = stringResource(R.string.reader_remove),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyTabHint(text: String) {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 48.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }
}

/**
 * Reader sheets stay this much shorter than the window on purpose: when a
 * sheet grows to full height in this material3 alpha, expanding it misaligns
 * the sheet's hit targets and its controls stop responding to taps. Keeping
 * the sheet below the status bar avoids that regime entirely; anything that
 * doesn't fit scrolls inside the sheet.
 */
@Composable
internal fun sheetMaxContentHeight(): Dp =
    with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() - 140.dp }.coerceAtLeast(0.dp)

/**
 * The reader settings controls, shown inside the pull-up panel of the bottom
 * bar. Everything applies instantly so the page behind previews the change.
 */
@Composable
fun ReaderSettingsControls(
    settings: ReaderSettings,
    appSettings: AppSettings,
    colors: ReaderColors,
    brightness: Float?,
    onUpdate: ((ReaderSettings) -> ReaderSettings) -> Unit,
    onUpdateApp: ((AppSettings) -> AppSettings) -> Unit,
    onBrightnessChange: (Float?) -> Unit,
    /** Reports the content height (px) up to the margins/mode row. */
    onPeekHeight: ((Int) -> Unit)? = null,
    /** What the open book's own formatting asks for, when it asks at all. */
    publisherStyle: PublisherStyle? = null,
    /** Live book page numbers for page counter preview cards. */
    pageCounterInfo: PageCounterInfo? = null,
    defaults: ReaderSettings = ReaderSettings(),
) {
    val scheme = MaterialTheme.colorScheme
    val panelColors = remember(colors, scheme) { colors.forSettings(scheme) }
    val haptics = LocalHapticFeedback.current
    val context = LocalContext.current
    val settingsScope = rememberCoroutineScope()
    val currentOnUpdate by rememberUpdatedState(onUpdate)

    // In publisher's formatting the book overrules the reader — the controls
    // below show the book's answer so the mode's effect is visible.
    val book = publisherStyle?.takeIf { settings.bookStyles }
    val shownJustify = book?.justify ?: settings.justify
    val shownHyphenation = book?.hyphenation ?: settings.hyphenation
    val shownLineHeight = book?.lineHeight ?: settings.lineHeight
    val shownDropCaps = settings.dropCaps || book?.dropCaps == true
    val bookFontFamily = remember(book?.fontPath, book?.fontCss, book?.fontFaces) {
        book?.fontPath?.let { publisherFontFamily(book.fontFaces) ?: customFontFamily(it) }
            ?: book?.fontCss?.let { css -> bundledFontFamilyForCss(css) ?: when (css) {
                "serif" -> androidx.compose.ui.text.font.FontFamily.Serif
                "sans-serif" -> androidx.compose.ui.text.font.FontFamily.SansSerif
                "monospace" -> androidx.compose.ui.text.font.FontFamily.Monospace
                "cursive" -> androidx.compose.ui.text.font.FontFamily.Cursive
                else -> null
            } }
    }
    var bakedFontCopy by remember(book?.fontPath, book?.fontFaces) {
        mutableStateOf<Deferred<CustomFontGroup?>?>(null)
    }

    /**
     * Changing something the book itself chose steps out of publisher's
     * formatting — the mode is a starting point, not a cage. What it had
     * already given is kept: the book's choices are written into the
     * reader's own settings first, and the edit lands on top of them, so
     * only the one thing the reader touched actually changes.
     *
     * [keepFont] is false when the edit IS the font — no point copying the
     * book's face into the library just to replace it in the same breath.
     */
    fun bakeBookTransform(
        dictated: Boolean,
        keepFont: Boolean = false,
        storedBookFamily: CustomFontGroup? = null,
    ): (ReaderSettings) -> ReaderSettings {
        val style = book?.takeIf { dictated } ?: return { it }
        // Keep a book's generic category when leaving publisher formatting.
        // Sans adopts the reader's bundled IBM Plex Sans default.
        val genericFont = style.fontCss
            ?.takeIf { keepFont && style.fontPath == null }
            ?.let {
                val bundled = bundledFontFamilyForCss(it)
                when {
                    bundled === com.example.frogreader.ui.theme.LiterataFamily -> ReaderFont.LITERATA
                    bundled === com.example.frogreader.ui.theme.IBMPlexSansFamily -> ReaderFont.SANS
                    it == "serif" -> ReaderFont.SERIF
                    it == "sans-serif" -> ReaderFont.SANS
                    else -> null // monospace/cursive have no reader equivalent
                }
            }
        return { current ->
            // Rapid held steps build on the latest edit even before the
            // composition has observed that publisher formatting was left.
            if (!current.bookStyles) current else {
                var out = current.copy(bookStyles = false)
                style.justify?.let { out = out.copy(justify = it) }
                style.lineHeight?.let { out = out.copy(lineHeight = it) }
                style.hyphenation?.let { out = out.copy(hyphenation = it) }
                if (style.dropCaps) out = out.copy(dropCaps = true)
                when {
                    storedBookFamily != null -> out = out.selectCustomFontFamily(storedBookFamily)
                        .copy(customFontAxes = style.fontTypography?.variationAxes.orEmpty())

                    genericFont != null -> out = out.copy(font = genericFont)
                }
                out
            }
        }
    }

    fun updateWithBake(
        dictated: Boolean,
        keepFont: Boolean = true,
        edit: (ReaderSettings) -> ReaderSettings,
    ) {
        val style = book?.takeIf { dictated }
        val path = style?.fontPath?.takeIf { keepFont }
        if (style == null || path == null) {
            val bake = bakeBookTransform(dictated, keepFont = keepFont)
            onUpdate { edit(bake(it)) }
            return
        }
        // Copy the book's font family off the main thread once, sharing the
        // in-flight job across rapid held stepper ticks.
        val faces = style.fontFaces
        val fontsDir = java.io.File(context.filesDir, "fonts")
        val deferred = bakedFontCopy ?: settingsScope.async(Dispatchers.IO) {
            groupCustomFonts((faces.map { java.io.File(it.path) } + java.io.File(path)).distinct())
                .firstOrNull { it.contains(path) }
                ?.let { storeBookFontFamily(fontsDir, it) }
        }.also { bakedFontCopy = it }
        settingsScope.launch {
            val storedBookFamily = deferred.await()
            val bake = bakeBookTransform(
                dictated = true,
                keepFont = true,
                storedBookFamily = storedBookFamily,
            )
            currentOnUpdate { edit(bake(it)) }
        }
    }

    Column {
        Spacer(Modifier.height(8.dp))

        // Theme
        val themes = AppTheme.entries
        val themeLabels = listOf(
            stringResource(R.string.theme_light),
            stringResource(R.string.theme_beige),
            stringResource(R.string.theme_midnight),
        )
        val themeSwatch: @Composable (Int) -> Unit = { index ->
            Box(
                Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(readerColors(themes[index]).background)
                    .border(1.dp, panelColors.onChrome.copy(alpha = 0.25f), CircleShape),
            )
        }
        val fontScale = LocalDensity.current.fontScale
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (maxWidth < 280.dp || fontScale > 1.25f) {
                Column(
                    Modifier.clip(RoundedCornerShape(26.dp)).background(panelColors.control),
                ) {
                    themes.forEachIndexed { index, theme ->
                        ChipRow(
                            options = listOf(themeLabels[index]),
                            selectedIndex = if (theme == appSettings.theme) 0 else -1,
                            colors = panelColors,
                            onSelect = {
                                onUpdateApp { it.copy(theme = theme, followSystemTheme = false) }
                            },
                            leading = { themeSwatch(index) },
                        )
                    }
                }
            } else {
                ChipRow(
                    options = themeLabels,
                    selectedIndex = themes.indexOf(appSettings.theme),
                    colors = panelColors,
                    onSelect = { index ->
                        onUpdateApp { it.copy(theme = themes[index], followSystemTheme = false) }
                    },
                    leading = themeSwatch,
                )
            }
        }

        Spacer(Modifier.height(SpaceBeforeHeading))

        // Brightness: manual override, or "Auto" = the system level (which
        // keeps the phone's adaptive brightness in charge). While on Auto the
        // slider tracks the live system value and looks dimmed.
        val autoBrightness = brightness == null
        fun readSystemBrightness(): Float = runCatching {
            android.provider.Settings.System.getInt(
                context.contentResolver,
                android.provider.Settings.System.SCREEN_BRIGHTNESS,
            ) / 255f
        }.getOrDefault(0.5f)
        var systemBrightness by remember(context) { mutableFloatStateOf(0.5f) }
        LaunchedEffect(context) {
            systemBrightness = withContext(Dispatchers.IO) { readSystemBrightness() }
        }
        DisposableEffect(context) {
            val observer = object : android.database.ContentObserver(
                android.os.Handler(android.os.Looper.getMainLooper()),
            ) {
                override fun onChange(selfChange: Boolean) {
                    settingsScope.launch {
                        systemBrightness = withContext(Dispatchers.IO) { readSystemBrightness() }
                    }
                }
            }
            val registered = runCatching {
                context.contentResolver.registerContentObserver(
                    android.provider.Settings.System.getUriFor(
                        android.provider.Settings.System.SCREEN_BRIGHTNESS,
                    ),
                    false,
                    observer,
                )
            }.isSuccess
            onDispose { if (registered) context.contentResolver.unregisterContentObserver(observer) }
        }
        PanelSectionLabel(stringResource(R.string.reader_brightness), panelColors)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Rounded.WbSunny,
                contentDescription = null,
                tint = panelColors.onChromeVariant,
                modifier = Modifier.size(16.dp),
            )
            SettingSlider(
                value = brightnessPosition(brightness ?: systemBrightness),
                onChange = { position -> onBrightnessChange(brightnessFromPosition(position)) },
                colors = panelColors,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
            )
            Icon(
                Icons.Rounded.WbSunny,
                contentDescription = null,
                tint = panelColors.onChrome,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(10.dp))
            // Auto shares the selected-setting face; manual remains an outline.
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        if (autoBrightness) panelColors.selectedControl else Color.Transparent,
                    )
                    .border(
                        width = 1.dp,
                        color = if (autoBrightness) {
                            panelColors.selectedControlBorder
                        } else {
                            panelColors.onChrome.copy(alpha = 0.3f)
                        },
                        shape = RoundedCornerShape(20.dp),
                    )
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.ToggleOn)
                        onBrightnessChange(null)
                    }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Icon(
                    Icons.Rounded.BrightnessAuto,
                    contentDescription = null,
                    tint = if (autoBrightness) panelColors.onSelectedControl else panelColors.onChromeVariant,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    stringResource(R.string.reader_brightness_auto),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (autoBrightness) FontWeight.Bold else FontWeight.Medium,
                    color = if (autoBrightness) panelColors.onSelectedControl else panelColors.onChromeVariant,
                )
            }
        }
        Spacer(Modifier.height(SpaceBeforeHeading))

        // Line spacing and font size: compact steppers, side by side.
        ReaderControlPair(
            first = {
                PanelSectionLabel(stringResource(R.string.reader_line_height), panelColors)
                StepperGroup(
                    value = "×%.1f".format(shownLineHeight),
                    colors = panelColors,
                    decreaseEnabled = shownLineHeight > 1.2f,
                    increaseEnabled = shownLineHeight < 2.0f,
                    decreaseDescription = stringResource(R.string.reader_decrease_line_spacing),
                    increaseDescription = stringResource(R.string.reader_increase_line_spacing),
                    resetLabel = stringResource(R.string.reader_reset_typography, stringResource(R.string.reader_line_height)),
                    onReset = { updateWithBake(book?.lineHeight != null) { it.copy(lineHeight = defaults.lineHeight) } },
                    onDecrease = {
                        updateWithBake(book?.lineHeight != null) { current ->
                            current.copy(
                                lineHeight = (((current.lineHeight - 0.1f) * 10).roundToInt() / 10f)
                                    .coerceAtLeast(1.2f),
                            )
                        }
                    },
                    onIncrease = {
                        updateWithBake(book?.lineHeight != null) { current ->
                            current.copy(
                                lineHeight = (((current.lineHeight + 0.1f) * 10).roundToInt() / 10f)
                                    .coerceAtMost(2.0f),
                            )
                        }
                    },
                    decrease = {
                        Icon(
                            Icons.Rounded.DensitySmall,
                            contentDescription = null,
                            tint = panelColors.onChrome,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    increase = {
                        Icon(
                            Icons.Rounded.DensityLarge,
                            contentDescription = null,
                            tint = panelColors.onChrome,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                )
            },
            second = {
                PanelSectionLabel(stringResource(R.string.reader_font_size), panelColors)
                StepperGroup(
                    value = stringResource(
                        R.string.reader_font_size_pt,
                        settings.fontSizeSp.roundToInt(),
                    ),
                    colors = panelColors,
                    decreaseEnabled = settings.fontSizeSp > 12f,
                    increaseEnabled = settings.fontSizeSp < 32f,
                    decreaseDescription = stringResource(R.string.reader_decrease_font_size),
                    increaseDescription = stringResource(R.string.reader_increase_font_size),
                    resetLabel = stringResource(R.string.reader_reset_typography, stringResource(R.string.reader_font_size)),
                    onReset = { onUpdate { it.copy(fontSizeSp = defaults.fontSizeSp) } },
                    onDecrease = {
                        onUpdate { it.copy(fontSizeSp = (it.fontSizeSp - 1f).coerceAtLeast(12f)) }
                    },
                    onIncrease = {
                        onUpdate { it.copy(fontSizeSp = (it.fontSizeSp + 1f).coerceAtMost(32f)) }
                    },
                    decrease = {
                        Text(
                            "A−",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = panelColors.accent,
                        )
                    },
                    increase = {
                        Text(
                            "A+",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = panelColors.accent,
                        )
                    },
                )
            },
        )

        Spacer(Modifier.height(SpaceBeforeHeading))

        ReaderControlPair(
            first = {
                TypographyStepper(
                    label = stringResource(R.string.reader_font_weight),
                    value = settings.fontWeight.coerceIn(100, 900).toString(),
                    colors = panelColors,
                    canDecrease = settings.fontWeight > 100,
                    canIncrease = settings.fontWeight < 900,
                    onReset = { onUpdate { it.copy(fontWeight = defaults.fontWeight) } },
                    onChange = { step -> onUpdate { it.copy(fontWeight = (it.fontWeight + step * 100).coerceIn(100, 900)) } },
                )
            },
            second = {
                TypographyStepper(
                    label = stringResource(R.string.reader_letter_spacing),
                    value = stringResource(R.string.reader_letter_spacing_value, settings.letterSpacingPercent.coerceIn(-5, 20)),
                    colors = panelColors,
                    canDecrease = settings.letterSpacingPercent > -5,
                    canIncrease = settings.letterSpacingPercent < 20,
                    onReset = { onUpdate { it.copy(letterSpacingPercent = defaults.letterSpacingPercent) } },
                    onChange = { step -> onUpdate {
                        it.copy(letterSpacingPercent = (it.letterSpacingPercent + step).coerceIn(-5, 20))
                    } },
                )
            },
        )

        Spacer(Modifier.height(SpaceBeforeHeading))

        // Side margins and reading mode, side by side. The bottom of this
        // row is the "peek" height the half-open panel snaps to.
        ReaderControlPair(
            modifier = Modifier.onPlaced { coords ->
                onPeekHeight?.invoke(
                    (coords.positionInParent().y + coords.size.height).roundToInt(),
                )
            },
            first = {
                PanelSectionLabel(stringResource(R.string.reader_section_margins), panelColors)
                StepperGroup(
                    value = stringResource(R.string.reader_margins_dp, settings.sideMarginDp),
                    colors = panelColors,
                    repeatOnHold = true,
                    decreaseEnabled = settings.sideMarginDp > ReaderSettings.MIN_SIDE_MARGIN_DP,
                    increaseEnabled = settings.sideMarginDp < ReaderSettings.MAX_SIDE_MARGIN_DP,
                    decreaseDescription = stringResource(R.string.reader_decrease_side_margins),
                    increaseDescription = stringResource(R.string.reader_increase_side_margins),
                    resetLabel = stringResource(R.string.reader_reset_typography, stringResource(R.string.reader_section_margins)),
                    onReset = { onUpdate { it.copy(pageMargins = defaults.pageMargins, pageMarginDp = defaults.pageMarginDp) } },
                    onDecrease = {
                        onUpdate {
                            it.copy(
                                pageMarginDp = (it.sideMarginDp - ReaderSettings.SIDE_MARGIN_STEP_DP)
                                    .coerceAtLeast(ReaderSettings.MIN_SIDE_MARGIN_DP),
                            )
                        }
                    },
                    onIncrease = {
                        onUpdate {
                            it.copy(
                                pageMarginDp = (it.sideMarginDp + ReaderSettings.SIDE_MARGIN_STEP_DP)
                                    .coerceAtMost(ReaderSettings.MAX_SIDE_MARGIN_DP),
                            )
                        }
                    },
                    decrease = {
                        Icon(
                            Icons.Rounded.UnfoldMore,
                            contentDescription = null,
                            tint = panelColors.onChrome,
                            modifier = Modifier.size(20.dp).rotate(90f),
                        )
                    },
                    increase = {
                        Icon(
                            Icons.Rounded.UnfoldLess,
                            contentDescription = null,
                            tint = panelColors.onChrome,
                            modifier = Modifier.size(20.dp).rotate(90f),
                        )
                    },
                )
            },
            second = {
                PanelSectionLabel(stringResource(R.string.reader_mode), panelColors)
                val modes = ReadingMode.entries
                ChipRow(
                    options = listOf(
                        stringResource(R.string.reader_mode_scroll),
                        stringResource(R.string.reader_mode_pages),
                    ),
                    selectedIndex = modes.indexOf(settings.readingMode),
                    colors = panelColors,
                    onSelect = { index -> onUpdate { it.copy(readingMode = modes[index]) } },
                )
            },
        )

        // Page-turn animation only applies to paged mode.
        if (settings.readingMode == ReadingMode.PAGES) {
            Column {
                Spacer(Modifier.height(SpaceBeforeHeading))
                PanelSectionLabel(stringResource(R.string.reader_section_page_anim), panelColors)
                ReaderPageTurnPicker(
                    selected = settings.pageTurnAnimation,
                    colors = panelColors,
                    onSelected = { animation -> onUpdate { it.copy(pageTurnAnimation = animation) } },
                )
                Spacer(Modifier.height(SpaceAfterHeading))
                SettingToggleRow(
                    icon = Icons.Rounded.SwapHoriz,
                    title = stringResource(R.string.reader_reverse_page_tap),
                    subtitle = stringResource(R.string.reader_reverse_page_tap_hint),
                    colors = panelColors,
                    checked = settings.reversePageTap,
                    onCheckedChange = { enabled -> onUpdate { it.copy(reversePageTap = enabled) } },
                )
            }
        }

        Spacer(Modifier.height(SpaceBeforeHeading))

        // Font family: bundled faces rendered in themselves, plus the
        // user's own font library behind the Custom chip.
        PanelSectionLabel(stringResource(R.string.reader_font), panelColors)
        var showFontDialog by remember { mutableStateOf(false) }
        var fontsVersion by remember { mutableIntStateOf(0) }
        val fontScope = rememberCoroutineScope()
        val fontsDir = remember { java.io.File(context.filesDir, "fonts") }
        // Which preset is being fetched, and how far along. One at a time: the
        // files are megabytes each and the list is short enough that a queue
        // would only hide which one is failing.
        var installingPreset by remember { mutableStateOf<String?>(null) }
        var presetProgress by remember { mutableFloatStateOf(0f) }
        // Recomputed whenever the library changes, so a font the user imported
        // from their own files is not offered again as a download.
        var installedPresets by remember(fontsVersion) {
            mutableStateOf(PresetFonts.filter { java.io.File(fontsDir, it.fileName).isFile }.map { it.id }.toSet())
        }
        val fontPicker = androidx.activity.compose.rememberLauncherForActivityResult(
            androidx.activity.result.contract.ActivityResultContracts.OpenMultipleDocuments(),
        ) { uris ->
            if (uris.isNotEmpty()) {
                fontScope.launch {
                    val imported = withContext(Dispatchers.IO) {
                        uris.mapNotNull { storeCustomFont(context, it) }
                    }
                    if (imported.isNotEmpty()) {
                        com.example.frogreader.ui.theme.forgetCustomFontFiles(imported)
                        val groups = withContext(Dispatchers.IO) {
                            groupCustomFonts(java.io.File(context.filesDir, "fonts").listFiles().orEmpty().toList())
                        }
                        onUpdate { it.refreshCustomFontFamily(groups) }
                        fontsVersion++
                        showFontDialog = true
                    }
                    if (imported.size < uris.size) {
                        android.widget.Toast.makeText(
                            context,
                            R.string.reader_fonts_import_failed,
                            android.widget.Toast.LENGTH_SHORT,
                        ).show()
                    }
                }
            }
        }
        val bookFontName = book?.fontName
        ReaderFontPicker(
            settings = settings,
            colors = panelColors,
            bookFontName = bookFontName,
            bookFontPath = book?.fontPath,
            bookFontFamily = bookFontFamily,
            onSelect = { index ->
                val bake = bakeBookTransform(bookFontName != null, keepFont = false)
                when (index) {
                    0 -> onUpdate { bake(it).copy(font = ReaderFont.LITERATA) }
                    1 -> onUpdate { bake(it).copy(font = ReaderFont.SANS) }
                    else -> showFontDialog = true
                }
            },
        )
        if (bookFontName != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.reader_font_from_book),
                style = MaterialTheme.typography.bodySmall,
                color = panelColors.accent,
                modifier = Modifier.padding(start = 4.dp),
            )
        }
        if (showFontDialog) {
            CustomFontsDialog(
                colors = panelColors,
                bookFonts = publisherStyle?.embeddedFonts.orEmpty(),
                bodyFontPath = book?.fontPath,
                bodyFontAuto = book?.fontPath != null,
                onPickBookFont = { font ->
                    val bake = bakeBookTransform(bookFontName != null, keepFont = false)
                    fontScope.launch {
                        val adopted = withContext(Dispatchers.IO) {
                            val group = groupCustomFonts(publisherStyle?.embeddedFonts.orEmpty().map { java.io.File(it.path) })
                                .firstOrNull { it.contains(font.path) }
                            group?.let {
                                val index = it.faces.indexOfFirst { face -> face.key == font.key }
                                storeBookFontFamily(java.io.File(context.filesDir, "fonts"), it)?.let { stored ->
                                    stored.faces.getOrNull(index)?.let { selected -> selected to stored }
                                }
                            }
                        }
                        if (adopted != null) {
                            onUpdate {
                                bake(it).selectCustomFont(adopted.first).refreshCustomFontFamily(listOf(adopted.second))
                            }
                            fontsVersion++
                            showFontDialog = false
                        }
                    }
                },
                onPickBookFamily = { group ->
                    val bake = bakeBookTransform(bookFontName != null, keepFont = false)
                    fontScope.launch {
                        val adopted = withContext(Dispatchers.IO) {
                            storeBookFontFamily(java.io.File(context.filesDir, "fonts"), group)
                        }
                        if (adopted != null) {
                            onUpdate { bake(it).selectCustomFontFamily(adopted) }
                            fontsVersion++
                            showFontDialog = false
                        }
                    }
                },
                selectedPath = settings.customFontPath
                    ?.takeIf { settings.font == ReaderFont.CUSTOM && bookFontName == null },
                selectedAxes = settings.customFontAxes,
                selectedAuto = settings.customFontAuto,
                fontsVersion = fontsVersion,
                onAdd = {
                    fontPicker.launch(
                        arrayOf(
                            "font/ttf",
                            "font/otf",
                            "font/*",
                            "application/x-font-ttf",
                            "application/octet-stream",
                        ),
                    )
                },
                onPick = { face ->
                    val bake = bakeBookTransform(bookFontName != null, keepFont = false)
                    fontScope.launch {
                        val groups = withContext(Dispatchers.IO) {
                            groupCustomFonts(java.io.File(context.filesDir, "fonts").listFiles().orEmpty().toList())
                        }
                        onUpdate { bake(it).selectCustomFont(face).refreshCustomFontFamily(groups) }
                        showFontDialog = false
                    }
                },
                onPickAuto = { group ->
                    val bake = bakeBookTransform(bookFontName != null, keepFont = false)
                    onUpdate { bake(it).selectCustomFontFamily(group) }
                    showFontDialog = false
                },
                onDelete = { paths ->
                    fontScope.launch {
                        val deleted = withContext(Dispatchers.IO) {
                            paths.filter { java.io.File(it).delete() }
                        }
                        com.example.frogreader.ui.theme.forgetCustomFontFiles(deleted)
                        fontsVersion++
                        currentOnUpdate { it.removeCustomFontFiles(deleted) }
                    }
                },
                presets = PresetFonts,
                installingPreset = installingPreset,
                presetProgress = presetProgress,
                installedPresets = installedPresets,
                onDownloadPreset = { preset ->
                    if (installingPreset == null) {
                        fontScope.launch {
                            installingPreset = preset.id
                            presetProgress = 0f
                            try {
                                val path = com.example.frogreader.data.downloadFontFile(
                                    cacheDir = context.cacheDir,
                                    fontsDir = fontsDir,
                                    url = preset.url,
                                    fileName = preset.fileName,
                                    // Progress arrives on the IO thread; hop back
                                    // before touching snapshot state.
                                    onProgress = { fraction ->
                                        fontScope.launch { presetProgress = fraction }
                                    },
                                )
                                if (path == null) {
                                    android.widget.Toast.makeText(
                                        context,
                                        R.string.reader_fonts_download_failed,
                                        android.widget.Toast.LENGTH_LONG,
                                    ).show()
                                    return@launch
                                }
                                com.example.frogreader.ui.theme.forgetCustomFontFiles(listOf(path))
                                val groups = withContext(Dispatchers.IO) {
                                    groupCustomFonts(fontsDir.listFiles().orEmpty().toList())
                                }
                                val family = groups.firstOrNull { it.contains(path) }
                                val bake = bakeBookTransform(bookFontName != null, keepFont = false)
                                // Apply it on arrival: a font the user asked for
                                // by name should already be the one on the page.
                                onUpdate { settings ->
                                    val applied = if (family != null) {
                                        bake(settings).selectCustomFontFamily(family)
                                    } else {
                                        bake(settings)
                                    }
                                    applied.refreshCustomFontFamily(groups)
                                }
                                installedPresets = installedPresets + preset.id
                                fontsVersion++
                            } finally {
                                installingPreset = null
                            }
                        }
                    }
                },
                onUsePreset = { preset ->
                    fontScope.launch {
                        val groups = withContext(Dispatchers.IO) {
                            groupCustomFonts(fontsDir.listFiles().orEmpty().toList())
                        }
                        val expected = java.io.File(fontsDir, preset.fileName).absolutePath
                        // The stored name carries a suffix when the same font was
                        // imported from a file first, so fall back to the base name.
                        val base = preset.fileName.substringBeforeLast('.')
                        val family = groups.firstOrNull { it.contains(expected) }
                            ?: groups.firstOrNull { group ->
                                group.faces.any { java.io.File(it.path).nameWithoutExtension.startsWith(base) }
                            }
                        if (family == null) {
                            // The file is gone; put the row back to "download".
                            installedPresets = installedPresets - preset.id
                            return@launch
                        }
                        val bake = bakeBookTransform(bookFontName != null, keepFont = false)
                        onUpdate { bake(it).selectCustomFontFamily(family) }
                        showFontDialog = false
                    }
                },
                onDismiss = { showFontDialog = false },
            )
        }

        Spacer(Modifier.height(SpaceBeforeHeading))

        // The book's own design — one switch that moves the controls below.
        PanelSectionLabel(
            stringResource(R.string.reader_section_book_design),
            panelColors,
            icon = Icons.Rounded.AutoFixHigh,
        )
        SettingsGroup {
            SettingToggleRow(
                icon = Icons.Rounded.AutoFixHigh,
                title = stringResource(R.string.reader_book_styles),
                subtitle = stringResource(R.string.reader_book_styles_subtitle),
                colors = panelColors,
                checked = settings.bookStyles,
                onCheckedChange = { onUpdate { s -> s.copy(bookStyles = it) } },
            )
        }

        Spacer(Modifier.height(SpaceBeforeHeading))

        // Text & layout
        PanelSectionLabel(
            stringResource(R.string.reader_section_text_layout),
            panelColors,
            icon = Icons.Rounded.TextFields,
        )
        SettingsGroup {
            SettingToggleRow(
                shape = connectedCardShape(0, 4),
                icon = Icons.Rounded.FormatAlignJustify,
                title = stringResource(R.string.reader_justify),
                colors = panelColors,
                checked = shownJustify,
                fromBook = book?.justify != null,
                onCheckedChange = { value ->
                    updateWithBake(book?.justify != null) { s -> s.copy(justify = value) }
                },
            )
            SettingToggleRow(
                shape = connectedCardShape(1, 4),
                icon = Icons.Rounded.Remove,
                title = stringResource(R.string.reader_hyphenation),
                colors = panelColors,
                checked = shownHyphenation,
                fromBook = book?.hyphenation != null,
                onCheckedChange = { value ->
                    updateWithBake(book?.hyphenation != null) { s -> s.copy(hyphenation = value) }
                },
            )
            SettingToggleRow(
                shape = connectedCardShape(2, 4),
                icon = Icons.Rounded.FormatSize,
                title = stringResource(R.string.reader_drop_caps),
                subtitle = stringResource(R.string.reader_drop_caps_subtitle),
                colors = panelColors,
                checked = shownDropCaps,
                fromBook = book?.dropCaps == true,
                onCheckedChange = { value ->
                    updateWithBake(book?.dropCaps == true) { s -> s.copy(dropCaps = value) }
                },
            )
            SettingToggleRow(
                shape = connectedCardShape(3, 4),
                icon = Icons.Rounded.InvertColors,
                title = stringResource(R.string.reader_invert_images),
                subtitle = stringResource(R.string.reader_invert_images_subtitle),
                colors = panelColors,
                checked = appSettings.autoInvertImages,
                onCheckedChange = { value ->
                    onUpdateApp { s -> s.copy(autoInvertImages = value) }
                },
            )
        }

        Spacer(Modifier.height(SpaceBeforeHeading))

        // Pages & navigation
        val isPagedMode = settings.readingMode == ReadingMode.PAGES
        PanelSectionLabel(
            stringResource(R.string.reader_section_pages_nav),
            panelColors,
            icon = Icons.AutoMirrored.Rounded.MenuBook,
        )
        SettingsGroup {
            SettingToggleRow(
                shape = connectedCardShape(0, 2),
                icon = Icons.AutoMirrored.Rounded.MenuBook,
                title = stringResource(R.string.reader_chapter_new_page),
                colors = panelColors,
                checked = settings.startChaptersOnNewPage,
                enabled = isPagedMode,
                onCheckedChange = { onUpdate { s -> s.copy(startChaptersOnNewPage = it) } },
            )
            SettingToggleRow(
                shape = connectedCardShape(1, 2),
                icon = Icons.Rounded.Superscript,
                title = stringResource(R.string.reader_hide_footnotes),
                subtitle = stringResource(R.string.reader_hide_footnotes_subtitle),
                colors = panelColors,
                checked = settings.hideFootnotes,
                onCheckedChange = { onUpdate { s -> s.copy(hideFootnotes = it) } },
            )
        }

        Spacer(Modifier.height(12.dp))
        ReaderPageCounterSettings(settings, panelColors, pageCounterInfo, onUpdate)

        Spacer(Modifier.height(SpaceBeforeHeading))

        // Device
        PanelSectionLabel(
            stringResource(R.string.reader_section_device),
            panelColors,
            icon = Icons.Rounded.Smartphone,
        )
        SettingsGroup {
            SettingToggleRow(
                shape = connectedCardShape(0, 3),
                icon = Icons.Rounded.Lightbulb,
                title = stringResource(R.string.settings_keep_screen_on),
                colors = panelColors,
                checked = appSettings.keepScreenOn,
                onCheckedChange = { onUpdateApp { s -> s.copy(keepScreenOn = it) } },
            )
            SettingToggleRow(
                shape = connectedCardShape(1, 3),
                icon = Icons.Rounded.Vibration,
                title = stringResource(R.string.reader_haptics),
                colors = panelColors,
                checked = appSettings.haptics,
                onCheckedChange = { onUpdateApp { s -> s.copy(haptics = it) } },
            )
            SettingToggleRow(
                shape = connectedCardShape(2, 3),
                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                title = stringResource(R.string.reader_volume_keys),
                colors = panelColors,
                checked = appSettings.volumeKeyPaging,
                onCheckedChange = { onUpdateApp { s -> s.copy(volumeKeyPaging = it) } },
            )
        }

        Spacer(Modifier.height(SpaceBeforeHeading))

        ReaderChromeStyleSetting(
            style = appSettings.readerChromeStyle,
            colors = colors,
            onSelect = { style -> onUpdateApp { it.copy(readerChromeStyle = style) } },
        )

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
internal fun ReaderChromeStyleSetting(
    style: ReaderChromeStyle,
    colors: ReaderColors,
    onSelect: (ReaderChromeStyle) -> Unit,
) {
    PanelSectionLabel(stringResource(R.string.settings_reader_chrome_title), colors)
    ChipRow(
        options = listOf(
            stringResource(R.string.reader_chrome_floating),
            stringResource(R.string.reader_chrome_classic),
        ),
        selectedIndex = ReaderChromeStyle.entries.indexOf(style),
        colors = colors,
        onSelect = { index -> onSelect(ReaderChromeStyle.entries[index]) },
    )
}

/** Preview the real regular face without adding selection weight to the typeface. */
@Composable
internal fun ReaderFontPicker(
    settings: ReaderSettings,
    colors: ReaderColors,
    bookFontName: String? = null,
    bookFontPath: String? = null,
    bookFontFamily: androidx.compose.ui.text.font.FontFamily? = null,
    onSelect: (Int) -> Unit,
) {
    val labelFamily by produceState(
        initialValue = bookFontFamily,
        bookFontPath,
        bookFontName,
        bookFontFamily,
    ) {
        value = if (bookFontPath != null && bookFontName != null) {
            withContext(Dispatchers.IO) {
                customFontPreviewFamily(bookFontPath, 400, false, previewText = bookFontName)
            } ?: bookFontFamily
        } else bookFontFamily
    }
    ChipRow(
        options = listOf(
            stringResource(R.string.reader_font_literata),
            stringResource(R.string.reader_font_sans),
            bookFontName ?: stringResource(R.string.reader_font_custom),
        ),
        optionFontFamilies = listOf(
            com.example.frogreader.ui.theme.LiterataFamily,
            com.example.frogreader.ui.theme.IBMPlexSansFamily,
            labelFamily,
        ),
        labelMaxLines = 2,
        selectedIndex = when {
            bookFontName != null -> 2
            settings.font == ReaderFont.SANS -> 1
            settings.font == ReaderFont.CUSTOM -> 2
            else -> 0
        },
        colors = colors,
        onSelect = onSelect,
    )
}

/** Copy selected files into the library; family names come from their OpenType metadata. */
private fun storeCustomFont(context: android.content.Context, uri: android.net.Uri): String? =
    runCatching {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: return null
        val displayName = runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),
                null, null, null,
            )?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
        }.getOrNull() ?: uri.lastPathSegment?.substringAfterLast('/') ?: "font"
        com.example.frogreader.data.storeFontFile(
            java.io.File(context.filesDir, "fonts"), bytes, displayName,
        )
    }.getOrNull()

/** Keep the paired controls compact until text or window width needs a full row. */
@Composable
private fun ReaderControlPair(
    modifier: Modifier = Modifier,
    first: @Composable ColumnScope.() -> Unit,
    second: @Composable ColumnScope.() -> Unit,
) {
    val fontScale = LocalDensity.current.fontScale
    BoxWithConstraints(modifier.fillMaxWidth()) {
        if (maxWidth < 280.dp * fontScale.coerceAtLeast(1f) || fontScale > 1.25f) {
            Column {
                Column(Modifier.fillMaxWidth(), content = first)
                Spacer(Modifier.height(18.dp))
                Column(Modifier.fillMaxWidth(), content = second)
            }
        } else {
            Row {
                Column(Modifier.weight(1f), content = first)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f), content = second)
            }
        }
    }
}

/** A compact stepper: named buttons around a bold value, with real disabled bounds. */
@Composable
private fun StepperGroup(
    value: String,
    colors: ReaderColors,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    decrease: @Composable () -> Unit,
    increase: @Composable () -> Unit,
    decreaseEnabled: Boolean = true,
    increaseEnabled: Boolean = true,
    decreaseDescription: String? = null,
    increaseDescription: String? = null,
    repeatOnHold: Boolean = true,
    resetLabel: String,
    onReset: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(colors.control)
            .padding(5.dp),
    ) {
        ReaderStepperButton(
            colors = colors,
            enabled = decreaseEnabled,
            description = decreaseDescription,
            repeatOnHold = repeatOnHold,
            onStep = onDecrease,
            content = decrease,
        )
        Box(
            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 40.dp)
                .clip(RoundedCornerShape(12.dp))
                .combinedClickable(onLongClickLabel = resetLabel, onLongClick = onReset, onClick = {}),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onChrome,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                maxLines = 1,
            )
        }
        ReaderStepperButton(
            colors = colors,
            enabled = increaseEnabled,
            description = increaseDescription,
            repeatOnHold = repeatOnHold,
            onStep = onIncrease,
            content = increase,
        )
    }
}

/** Pill of equal chips; the selected one fills with the accent color. */
@Composable
internal fun ChipRow(
    options: List<String>,
    selectedIndex: Int,
    colors: ReaderColors,
    onSelect: (Int) -> Unit,
    leading: (@Composable (Int) -> Unit)? = null,
    /** Per-option font families (a font chip previews its own face). */
    optionFontFamilies: List<androidx.compose.ui.text.font.FontFamily?>? = null,
    /** Longer font names wrap without changing the other settings rows. */
    labelMaxLines: Int = 1,
    enabled: Boolean = true,
    equalWeights: Boolean = true,
    customWeights: List<Float>? = null,
) {
    val haptics = LocalHapticFeedback.current
    FrogSegmentedControl(
        count = options.size,
        selectedIndex = selectedIndex,
        enabled = enabled,
        weights = options.mapIndexed { index, label ->
            customWeights?.getOrNull(index) ?: if (equalWeights) 1f else label.length.coerceAtLeast(4).toFloat()
        },
        containerColor = colors.control,
        indicatorColor = colors.selectedControl,
        contentColor = colors.onChrome,
        selectedContentColor = colors.onSelectedControl,
        containerRadius = 30.dp,
        indicatorRadius = 26.dp,
        minItemHeight = 0.dp,
        onSelect = { index ->
            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
            onSelect(index)
        },
    ) { index, selected, foreground ->
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
        ) {
            if (leading != null) {
                leading(index)
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = options[index],
                style = if (optionFontFamilies != null) MaterialTheme.typography.labelLarge.copy(fontSynthesis = FontSynthesis.None)
                    else MaterialTheme.typography.labelLarge,
                fontFamily = optionFontFamilies?.getOrNull(index),
                fontWeight = if (optionFontFamilies != null) FontWeight.Normal
                    else if (selected) FontWeight.Bold else FontWeight.Medium,
                fontStyle = FontStyle.Normal,
                color = foreground,
                maxLines = labelMaxLines,
                overflow = TextOverflow.Ellipsis,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }
    }
}

/**
 * The window brightness override is LINEAR backlight power, but the system
 * slider is perceptual — a γ-curve maps between the two so our slider feels
 * like the system one and can dim to the real minimum (a linear floor of 3%
 * looked like ~20% brightness).
 */
internal fun brightnessPosition(value: Float): Float = value.coerceIn(0f, 1f).pow(1f / 2.2f)

internal fun brightnessFromPosition(position: Float): Float =
    position.coerceIn(0f, 1f).pow(2.2f)

/** Full-width slider with the reader's pill thumb; reports values in 0..1. */
@Composable
internal fun SettingSlider(
    value: Float,
    onChange: (Float) -> Unit,
    colors: ReaderColors,
    modifier: Modifier = Modifier,
) {
    val currentOnChange by rememberUpdatedState(onChange)
    val shown = value.coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .height(28.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    currentOnChange((offset.x / size.width).coerceIn(0f, 1f))
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    currentOnChange((change.position.x / size.width).coerceIn(0f, 1f))
                }
            },
    ) {
        val active = colors.progress
        val inactive = colors.track
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val trackHeight = 6.dp.toPx()
            val top = (size.height - trackHeight) / 2
            val radius = CornerRadius(trackHeight / 2)
            val position = shown * w

            drawRoundRect(inactive, Offset(0f, top), Size(w, trackHeight), radius)
            if (position > 0f) {
                drawRoundRect(active, Offset(0f, top), Size(position, trackHeight), radius)
            }

            val thumbWidth = 4.dp.toPx()
            val thumbHeight = 18.dp.toPx()
            val thumbX = position.coerceIn(thumbWidth / 2, w - thumbWidth / 2)
            drawRoundRect(
                color = active,
                topLeft = Offset(thumbX - thumbWidth / 2, (size.height - thumbHeight) / 2),
                size = Size(thumbWidth, thumbHeight),
                cornerRadius = CornerRadius(thumbWidth / 2),
            )
        }
    }
}

@Composable
private fun TypographyStepper(
    label: String,
    value: String,
    colors: ReaderColors,
    canDecrease: Boolean,
    canIncrease: Boolean,
    onChange: (Int) -> Unit,
    onReset: () -> Unit,
) {
    PanelSectionLabel(label, colors)
    StepperGroup(
        value = value,
        colors = colors,
        decreaseEnabled = canDecrease,
        increaseEnabled = canIncrease,
        decreaseDescription = stringResource(R.string.reader_decrease_typography, label),
        increaseDescription = stringResource(R.string.reader_increase_typography, label),
        resetLabel = stringResource(R.string.reader_reset_typography, label),
        onReset = onReset,
        onDecrease = { onChange(-1) },
        onIncrease = { onChange(1) },
        decrease = { Text("−", style = MaterialTheme.typography.titleSmall, color = colors.accent) },
        increase = { Text("+", style = MaterialTheme.typography.titleMedium, color = colors.accent) },
    )
}

@Composable
internal fun PanelSectionLabel(
    text: String,
    colors: ReaderColors,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(bottom = SpaceAfterHeading),
    ) {
        if (icon != null) {
            Icon(
                icon,
                contentDescription = null,
                tint = colors.onChromeVariant,
                modifier = Modifier.size(15.dp),
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = colors.onChromeVariant,
            letterSpacing = 1.2.sp,
        )
    }
}

@Composable
internal fun SettingsGroup(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(ConnectedCardGap)) {
        content()
    }
}

@Composable
internal fun SettingToggleRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    colors: ReaderColors,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    subtitle: String? = null,
    enabled: Boolean = true,
    shape: RoundedCornerShape = connectedCardShape(),
    /**
     * The book decides this one (publisher's formatting): the switch animates
     * to the book's answer and says so. It stays fully usable — changing it
     * simply steps out of publisher's formatting.
     */
    fromBook: Boolean = false,
    switchModifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val lockedNote = stringResource(R.string.reader_set_by_book)
    val toggle: (Boolean) -> Unit = { value ->
        haptics.performHapticFeedback(if (value) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
        onCheckedChange(value)
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.control)
            .toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = toggle)
            .graphicsLayer { alpha = if (enabled) 1f else 0.5f }
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = colors.onChrome,
            modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            val caption = if (fromBook) lockedNote else subtitle
            if (caption != null) {
                Text(
                    caption,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (fromBook) colors.accent else colors.onChromeVariant,
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            enabled = enabled,
            modifier = switchModifier,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.onAccent,
                checkedTrackColor = colors.accent,
                uncheckedThumbColor = colors.onChromeVariant,
                uncheckedTrackColor = colors.control,
                uncheckedBorderColor = colors.onChromeVariant.copy(alpha = 0.5f),
                // A book-controlled switch keeps its normal look, only muted:
                // greying it out would hide the value it just animated to.
                disabledCheckedThumbColor = colors.onAccent,
                disabledCheckedTrackColor = colors.accent.copy(alpha = 0.55f),
                disabledUncheckedThumbColor = colors.onChromeVariant.copy(alpha = 0.55f),
                disabledUncheckedTrackColor = colors.control,
                disabledUncheckedBorderColor = colors.onChromeVariant.copy(alpha = 0.3f),
            ),
            onCheckedChange = null,
        )
    }
}
