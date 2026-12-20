package com.example.frogreader.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.frogreader.ui.components.ConnectedCardGap
import com.example.frogreader.ui.components.cardSurface
import com.example.frogreader.ui.components.connectedCard
import com.example.frogreader.ui.components.connectedCardShape

/**
 * This fork's settings language: every row is its own connected card, separated
 * by a 2 dp gap, with 24 dp corners only at the ends of a group.
 *
 * Upstream draws one 28 dp surface per group with 1 dp dividers between rows.
 * Pages stay upstream's; this is the component layer they are built from, so a
 * page switches by wrapping its rows in [SettingsRows] + [SettingsCardRow]
 * instead of [SettingsCard] + [SettingsDivider].
 */
@Composable
internal fun SettingsRows(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(ConnectedCardGap), content = content)
}

@Composable
internal fun SettingsCardRow(
    first: Boolean = true,
    last: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.cardSurface,
    content: @Composable () -> Unit,
) {
    Box(Modifier.fillMaxWidth().connectedCard(containerColor, connectedCardShape(first, last))) {
        content()
    }
}
