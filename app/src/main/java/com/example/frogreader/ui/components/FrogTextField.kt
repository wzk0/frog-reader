package com.example.frogreader.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

internal val FrogTextFieldShape = RoundedCornerShape(16.dp)
internal val FrogDialogTextFieldShape = RoundedCornerShape(14.dp)

/** The outline for compact inline editors with their own text layout. */
internal fun Modifier.frogTextFieldOutline(color: Color, active: Boolean = false): Modifier =
    if (active) border(2.dp, color, FrogTextFieldShape) else this

@Composable
internal fun frogTextFieldColors(container: Color = MaterialTheme.colorScheme.surfaceContainerHigh) =
    TextFieldDefaults.colors(
        focusedContainerColor = container,
        unfocusedContainerColor = container,
        unfocusedIndicatorColor = Color.Transparent,
        disabledIndicatorColor = Color.Transparent,
    )
