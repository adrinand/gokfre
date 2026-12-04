package com.adrinand.gokfre.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adrinand.gokfre.core.screen.isMac
import com.adrinand.gokfre.viewmodel.SettingsViewModel

private const val SCREEN_FONT_DIVISOR = 30f
private const val CELL_FIT_FACTOR = 0.30f

// Matches the corner radius macOS uses for standard windows.
private val MAC_PREVIEW_CORNER_RADIUS = 10.dp

@Composable
fun LayoutPreviewScreen(
    viewModel: SettingsViewModel,
    selectedKeys: Set<String> = emptySet(),
    roundedExternalBorders: Boolean = isMac(),
) {
    val layout = viewModel.layoutSettings
    val cornerRadius = if (roundedExternalBorders) MAC_PREVIEW_CORNER_RADIUS else 0.dp
    val visibleRows = layout.rowWeights.indices.filter { layout.rowWeights[it] > 0 }
    val visibleColumns = layout.columnWeights.indices.filter { layout.columnWeights[it] > 0 }

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize().testTag("layout-preview"),
    ) {
        val baseFontSize = (maxHeight.value / SCREEN_FONT_DIVISOR).sp

        Column(
            modifier = Modifier.fillMaxSize(),
        ) {
            layout.rowWeights.forEachIndexed { rowIndex, rowWeight ->
                if (rowWeight > 0) {
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .weight(rowWeight.toFloat()),
                    ) {
                        layout.columnWeights.forEachIndexed { colIndex, colWeight ->
                            if (colWeight > 0) {
                                val label = layout.keyLabels[rowIndex].getOrElse(colIndex) { "?" }
                                PreviewCell(
                                    label = label,
                                    isSelected = label.uppercase() in selectedKeys,
                                    baseFontSize = baseFontSize,
                                    shape =
                                        previewCellShape(
                                            cornerRadius = cornerRadius,
                                            topRow = rowIndex == visibleRows.first(),
                                            bottomRow = rowIndex == visibleRows.last(),
                                            leftColumn = colIndex == visibleColumns.first(),
                                            rightColumn = colIndex == visibleColumns.last(),
                                        ),
                                    modifier =
                                        Modifier
                                            .weight(colWeight.toFloat())
                                            .fillMaxHeight(),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

internal fun previewCellShape(
    cornerRadius: Dp,
    topRow: Boolean,
    bottomRow: Boolean,
    leftColumn: Boolean,
    rightColumn: Boolean,
): Shape {
    val topStart = if (topRow && leftColumn) cornerRadius else 0.dp
    val topEnd = if (topRow && rightColumn) cornerRadius else 0.dp
    val bottomEnd = if (bottomRow && rightColumn) cornerRadius else 0.dp
    val bottomStart = if (bottomRow && leftColumn) cornerRadius else 0.dp
    return if (topStart == 0.dp && topEnd == 0.dp && bottomEnd == 0.dp && bottomStart == 0.dp) {
        RectangleShape
    } else {
        RoundedCornerShape(
            topStart = topStart,
            topEnd = topEnd,
            bottomEnd = bottomEnd,
            bottomStart = bottomStart,
        )
    }
}

@Composable
private fun PreviewCell(
    label: String,
    isSelected: Boolean,
    baseFontSize: TextUnit,
    shape: Shape,
    modifier: Modifier = Modifier,
) {
    val accent = GokfrePalette.Accent
    val backgroundColor =
        if (isSelected) {
            accent
        } else {
            Color.Black.copy(alpha = 0.7f)
        }
    val contentColor = if (isSelected) GokfrePalette.AccentInk else accent
    val borderColor = if (isSelected) GokfrePalette.AccentInk else accent.copy(alpha = 0.8f)

    BoxWithConstraints(
        modifier =
            modifier
                .background(backgroundColor, shape)
                .border(
                    width = if (isSelected) 3.dp else 1.dp,
                    color = borderColor,
                    shape = shape,
                ).padding(vertical = 4.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        val cellFitLimit = (minOf(maxWidth, maxHeight).value * CELL_FIT_FACTOR).sp
        val fontSize = minOf(baseFontSize.value, cellFitLimit.value).sp
        Text(
            text = label,
            color = contentColor,
            fontFamily = GokfreFontFamily,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
        )
    }
}
