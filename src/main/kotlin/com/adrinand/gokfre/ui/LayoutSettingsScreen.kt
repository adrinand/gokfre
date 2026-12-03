package com.adrinand.gokfre.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.AlertDialog
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adrinand.gokfre.core.hotkey.getDisplayCharFromKeyEvent
import com.adrinand.gokfre.viewmodel.SettingsViewModel

private val WEIGHT_CONTROL_WIDTH = 96.dp
private const val WEIGHT_BUTTON_SIZE_DP = 30

@Suppress("CyclomaticComplexMethod", "LongMethod", "CognitiveComplexMethod", "ComplexCondition")
@Composable
fun LayoutSettingsScreen(viewModel: SettingsViewModel) {
    val layoutSettings = viewModel.layoutSettings
    val columnWeights = layoutSettings.columnWeights
    val rowWeights = layoutSettings.rowWeights
    val keyLabels = layoutSettings.keyLabels
    val focusRequester = remember { FocusRequester() }
    val selectedPosition = remember { mutableStateOf<Pair<Int, Int>?>(null) }
    val usedKeys = remember { mutableStateOf(keyLabels.flatten().toSet()) }
    val showDialog = remember { mutableStateOf(false) }
    val dialogMessage = remember { mutableStateOf("") }

    fun addNewRow() {
        val newRowKeys = List(columnWeights.size) { "?" }
        rowWeights.add(1)
        keyLabels.add(mutableStateListOf<String>().apply { addAll(newRowKeys) })
    }

    fun removeRow(index: Int) {
        val removedKeys = keyLabels[index].toSet()
        keyLabels.removeAt(index)
        rowWeights.removeAt(index)
        usedKeys.value -= removedKeys
        selectedPosition.value?.let { (row, _) -> if (row == index) selectedPosition.value = null }
    }

    fun clearSelectionIfHidden() {
        selectedPosition.value?.let { (row, col) ->
            if (row >= rowWeights.size || col >= columnWeights.size || columnWeights[col] == 0) {
                selectedPosition.value = null
            }
        }
    }

    Column(
        modifier =
            Modifier.fillMaxSize()
                .background(GokfrePalette.BackgroundAlt)
                .padding(24.dp)
                .focusRequester(focusRequester)
                .testTag("layout-screen")
                .onKeyEvent { keyEvent ->
                    if (keyEvent.type == KeyEventType.KeyDown) {
                        val displayChar = keyEvent.getDisplayCharFromKeyEvent()
                        if (displayChar != null &&
                            displayChar.length == 1 &&
                            displayChar[0].isLetterOrDigit()
                        ) {
                            selectedPosition.value?.let { (row, col) ->
                                if (row in keyLabels.indices &&
                                    col in keyLabels[row].indices
                                ) {
                                    val oldKey = keyLabels[row][col]
                                    val newKey = displayChar.uppercase()

                                    if (usedKeys.value.contains(newKey)) {
                                        showDialog.value = true
                                        dialogMessage.value =
                                            "Selected key is already added to the layout.\n" +
                                            "Please, replace current position with " +
                                            "another key and try again."
                                    } else {
                                        keyLabels[row][col] = newKey
                                        usedKeys.value =
                                            usedKeys.value - oldKey + newKey
                                        selectedPosition.value = null
                                    }
                                    return@onKeyEvent true
                                }
                            }
                        }
                    }
                    false
                }
                .focusable(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        LaunchedEffect(Unit) { focusRequester.requestFocus() }

        Text(
            text = "Column and row weights",
            color = GokfrePalette.Text,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.3).sp,
        )
        Text(
            text = "Use + and − to set how much space each column and row takes.",
            color = GokfrePalette.Muted,
            fontSize = 13.sp,
            modifier = Modifier.padding(bottom = 12.dp),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Spacer(modifier = Modifier.width(WEIGHT_CONTROL_WIDTH))
            columnWeights.forEachIndexed { colIndex, weight ->
                WeightControl(
                    value = weight,
                    onIncrement = {
                        columnWeights[colIndex] = (columnWeights[colIndex] + 1).coerceAtLeast(0)
                    },
                    onDecrement = {
                        val newVal = (columnWeights[colIndex] - 1).coerceAtLeast(0)
                        columnWeights[colIndex] = newVal
                        clearSelectionIfHidden()
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "col-$colIndex",
                    accessibilityLabel = "column ${colIndex + 1}",
                )
            }
        }

        rowWeights.forEachIndexed { rowIndex, rowWeight ->
            if (rowWeight > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth().weight(rowWeight.toFloat()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    WeightControl(
                        value = rowWeight,
                        onIncrement = {
                            rowWeights[rowIndex] = (rowWeights[rowIndex] + 1).coerceAtLeast(0)
                        },
                        onDecrement = {
                            val newVal = (rowWeights[rowIndex] - 1).coerceAtLeast(0)
                            if (newVal == 0) {
                                removeRow(rowIndex)
                            } else {
                                rowWeights[rowIndex] = newVal
                            }
                            clearSelectionIfHidden()
                        },
                        modifier = Modifier.width(WEIGHT_CONTROL_WIDTH),
                        testTag = "row-$rowIndex",
                        accessibilityLabel = "row ${rowIndex + 1}",
                    )

                    Row(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val rowLabels = keyLabels[rowIndex]
                        columnWeights.forEachIndexed { colIndex, colWeight ->
                            if (colWeight > 0) {
                                val label = rowLabels.getOrElse(colIndex) { "?" }
                                KeyTile(
                                    label = label,
                                    isSelected = selectedPosition.value == rowIndex to colIndex,
                                    onClick = {
                                        selectedPosition.value =
                                            if (selectedPosition.value ==
                                                rowIndex to colIndex
                                            ) {
                                                null
                                            } else {
                                                rowIndex to colIndex
                                            }
                                    },
                                    modifier =
                                        Modifier.weight(colWeight.toFloat())
                                            .fillMaxHeight(),
                                )
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            TextButton(
                onClick = { addNewRow() },
                enabled = rowWeights.size < MAX_ROWS,
                colors =
                    ButtonDefaults.textButtonColors(
                        contentColor = GokfrePalette.Brown,
                        disabledContentColor = GokfrePalette.Faint,
                    ),
            ) {
                Text("Add Row", fontWeight = FontWeight.Medium)
            }
        }

        if (showDialog.value) {
            AlertDialog(
                onDismissRequest = { showDialog.value = false },
                title = { Text("Error") },
                text = { Text(dialogMessage.value) },
                confirmButton = {
                    TextButton(onClick = { showDialog.value = false }) { Text("OK") }
                },
                dismissButton = null,
            )
        }
    }
}

@Composable
fun WeightControl(
    value: Int,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String? = null,
    accessibilityLabel: String = "weight",
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = value.toString(),
            color = GokfrePalette.Text,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.width(24.dp),
            textAlign = TextAlign.Center,
        )
        WeightButton(
            label = "−",
            enabled = enabled && value > 0,
            onClick = onDecrement,
            contentDescription = "Decrease $accessibilityLabel",
            modifier = testTag?.let { Modifier.testTag("$it-minus") } ?: Modifier,
        )
        WeightButton(
            label = "+",
            enabled = enabled,
            onClick = onIncrement,
            contentDescription = "Increase $accessibilityLabel",
            modifier = testTag?.let { Modifier.testTag("$it-plus") } ?: Modifier,
        )
    }
}

@Composable
private fun WeightButton(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .size(WEIGHT_BUTTON_SIZE_DP.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    if (enabled) GokfrePalette.AccentWash else GokfrePalette.Background,
                )
                .border(
                    width = 1.dp,
                    color = if (enabled) GokfrePalette.BorderStrong else GokfrePalette.Border,
                    shape = RoundedCornerShape(8.dp),
                )
                .semantics { this.contentDescription = contentDescription }
                .clickable(
                    enabled = enabled,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick,
                ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (enabled) GokfrePalette.Brown else GokfrePalette.Faint,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
fun KeyTile(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.clickable { onClick() },
        color = if (isSelected) GokfrePalette.AccentWash else GokfrePalette.Background,
        shape = RoundedCornerShape(10.dp),
        border =
            BorderStroke(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) GokfrePalette.Accent else GokfrePalette.BorderStrong,
            ),
        elevation = 0.dp,
    ) {
        Box(
            modifier = Modifier.padding(vertical = 8.dp).fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                color = if (isSelected) GokfrePalette.Brown else GokfrePalette.Text,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}
