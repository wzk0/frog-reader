package com.example.frogreader.ui.reader

import android.content.Context
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.systemBarsIgnoringVisibility
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.font.createFontFamilyResolver
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.frogreader.data.BookRepository
import com.example.frogreader.data.IndexedBookSession
import com.example.frogreader.data.ReaderSettings
import com.example.frogreader.data.ReadingMode
import com.example.frogreader.data.model.Book
import com.example.frogreader.data.model.ContentElement
import com.example.frogreader.data.restoreBookFontSiblings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun currentReaderViewport(): ReaderViewport {
    val bars = WindowInsets.systemBarsIgnoringVisibility.asPaddingValues()
    val direction = LocalLayoutDirection.current
    val tags = LocalConfiguration.current.locales.toLanguageTags()
    return ReaderViewport(
        LocalWindowInfo.current.containerSize, LocalDensity.current, direction,
        bars.calculateTopPadding() + 16.dp, bars.calculateBottomPadding() + 40.dp,
        "rtl=${direction == LayoutDirection.Rtl}|locale=$tags|${android.os.Build.FINGERPRINT}",
    )
}

// Capture the window before leaving composition. The reader may have narrower constraints.
internal class ReaderViewport(
    private val size: IntSize,
    private val density: Density,
    private val direction: LayoutDirection,
    val topPadding: Dp,
    val bottomPadding: Dp,
    val environment: String,
) {
    fun width(settings: ReaderSettings, available: Dp) = with(density) {
        (available - ReaderMetrics.horizontalPadding(settings) * 2).roundToPx()
    }

    fun height(available: Dp) = with(density) {
        (available - topPadding - bottomPadding).roundToPx()
    }

    suspend fun preparePages(
        context: Context,
        repository: BookRepository,
        book: Book,
        session: IndexedBookSession,
    ): Boolean = withContext(Dispatchers.Default) {
        val index = session.index
        val settings = (book.readerSettings ?: ReaderSettings.defaultFor(book.format))
            .withAutomaticTypography().restoreBookFontSiblings(repository.fontLibraryDirectory, index.fonts)
        if (settings.readingMode != ReadingMode.PAGES) return@withContext true
        val w = width(settings, with(density) { size.width.toDp() })
        val h = height(with(density) { size.height.toDp() })
        if (w <= 0 || h <= 0) return@withContext false
        val spec = PaginationSpec(
            w, h, density, settings, settings.fontSizeSp,
            bookFonts = loadReaderBookFonts(index.fonts),
            embeddedFontSignature = embeddedFontSignature(index.fonts),
            language = index.language,
        )
        val path = repository.coverFileFor(book)?.absolutePath
        val cover = path?.let { ReaderItem(0, ContentElement.Image(it)) }
        val count = index.totalElements + if (cover == null) 0 else 1
        val key = ReaderPageIndexCache.key(session.contentKey, spec, path, environment)
        val dir = repository.paginationCacheDir
        val measurer = createReaderTextMeasurer(
            fontFamilyResolver = createFontFamilyResolver(context),
            density = density, layoutDirection = direction, cacheSize = 0,
        )
        // Explicit preparation keeps the actual page geometry, even for forced chapter breaks.
        val file = ReaderPageLayoutCache.fileFor(dir, book.id)
        ReaderPageLayoutCache.build(file, key, count) { emit ->
            paginateIndexedBookPages(session, cover, measurer, spec, emit = emit)
        } != null && ReaderPageLayoutCache.loadIndex(file, key, count) != null
    }
}
