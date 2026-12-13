package com.adrinand.gokfre.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.rememberWindowState
import com.adrinand.gokfre.core.screen.MacUtilityWindowActivator
import com.adrinand.gokfre.core.screen.isMac

private const val DEFAULT_WINDOW_WIDTH_DP = 600
private const val DEFAULT_WINDOW_HEIGHT_DP = 320
private const val SECTION_SPACING_DP = 20
private const val LINE_SPACING_DP = 8
private const val CODE_LINE_SPACING_DP = 4
private const val BUTTON_SPACING_DP = 8

@Composable
fun WarningWindow(
    content: WarningContent,
    onDismiss: () -> Unit,
    onAction: (() -> Unit)? = null,
    utilityWindowActivator: MacUtilityWindowActivator?,
    visible: Boolean = true,
    widthDp: Int = DEFAULT_WINDOW_WIDTH_DP,
    heightDp: Int = DEFAULT_WINDOW_HEIGHT_DP,
) {
    val state = rememberWindowState(width = widthDp.dp, height = heightDp.dp)
    LaunchedEffect(widthDp, heightDp) {
        state.size = DpSize(widthDp.dp, heightDp.dp)
    }
    Window(
        visible = visible,
        onCloseRequest = onDismiss,
        title = content.windowTitle,
        state = state,
        alwaysOnTop = isMac(),
    ) {
        LaunchedEffect(Unit) {
            window.warnIfTranslucent(content.windowTitle)
        }
        MacUtilityWindowActivation(window, activator = utilityWindowActivator)
        WarningDialog(content = content, onDismiss = onDismiss, onAction = onAction)
    }
}

@Composable
fun WarningDialog(
    content: WarningContent,
    onDismiss: () -> Unit,
    onAction: (() -> Unit)? = null,
) {
    GokfreTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = GokfrePalette.BackgroundAlt,
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
            ) {
                content.sections.forEachIndexed { index, section ->
                    if (index > 0) {
                        Spacer(Modifier.height(SECTION_SPACING_DP.dp))
                    }
                    Text(
                        text = section.title,
                        color = GokfrePalette.Text,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.2).sp,
                    )
                    section.lines.forEach { line -> WarningLineText(line) }
                }
                Row(
                    modifier = Modifier.padding(top = SECTION_SPACING_DP.dp),
                    horizontalArrangement = Arrangement.spacedBy(BUTTON_SPACING_DP.dp),
                ) {
                    val actionLabel = content.actionLabel
                    if (actionLabel != null && onAction != null) {
                        Button(
                            onClick = onAction,
                            shape = RoundedCornerShape(10.dp),
                            colors =
                                ButtonDefaults.buttonColors(
                                    containerColor = GokfrePalette.Accent,
                                    contentColor = GokfrePalette.AccentInk,
                                ),
                        ) {
                            Text(actionLabel, fontWeight = FontWeight.Medium)
                        }
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, GokfrePalette.BorderStrong),
                            colors =
                                ButtonDefaults.outlinedButtonColors(
                                    contentColor = GokfrePalette.Brown,
                                ),
                        ) {
                            Text(content.dismissLabel, fontWeight = FontWeight.Medium)
                        }
                    } else {
                        Button(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(10.dp),
                            colors =
                                ButtonDefaults.buttonColors(
                                    containerColor = GokfrePalette.Accent,
                                    contentColor = GokfrePalette.AccentInk,
                                ),
                        ) {
                            Text(content.dismissLabel, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WarningLineText(line: WarningLine) {
    when (line.style) {
        WarningLineStyle.Body ->
            Text(
                line.text,
                color = GokfrePalette.Muted,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                modifier = Modifier.padding(top = LINE_SPACING_DP.dp),
            )
        WarningLineStyle.Emphasis ->
            Text(
                line.text,
                color = GokfrePalette.Text,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = LINE_SPACING_DP.dp),
            )
        WarningLineStyle.Code ->
            Text(
                line.text,
                color = GokfrePalette.Brown,
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                modifier = Modifier.padding(top = CODE_LINE_SPACING_DP.dp),
            )
    }
}
