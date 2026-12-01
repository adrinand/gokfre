package com.adrinand.gokfre.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.AlertDialog
import androidx.compose.material.Button
import androidx.compose.material.Surface
import androidx.compose.material.Switch
import androidx.compose.material.SwitchDefaults
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adrinand.gokfre.viewmodel.SettingsViewModel

@Composable
fun GeneralSettingsScreen(
    viewModel: SettingsViewModel,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(GokfrePalette.BackgroundAlt)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
                .testTag("general-settings-screen"),
    ) {
        SettingsScreenHeading(
            title = "General Settings",
            description = "Manage startup and the hotkey that opens the preview.",
        )

        Spacer(modifier = Modifier.height(24.dp))

        SettingsSectionCard(title = "Startup") {
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Launch at startup",
                        color = GokfrePalette.Text,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Start gokfre quietly after you sign in.",
                        color = GokfrePalette.Muted,
                        fontSize = 13.sp,
                    )
                }
                Switch(
                    checked = viewModel.launchAtStartup,
                    onCheckedChange = viewModel::updateLaunchAtStartup,
                    colors =
                        SwitchDefaults.colors(
                            checkedThumbColor = GokfrePalette.AccentInk,
                            checkedTrackColor = GokfrePalette.Accent,
                            uncheckedThumbColor = GokfrePalette.Text,
                            uncheckedTrackColor = GokfrePalette.BorderStrong,
                        ),
                    modifier =
                        Modifier
                            .testTag("launch-at-startup-switch")
                            .semantics { contentDescription = "Launch at startup" },
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SettingsSectionCard(title = "Hotkey") {
            Text(
                text = "Toggle layout preview",
                color = GokfrePalette.Text,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Click the field and press a new key combination.",
                color = GokfrePalette.Muted,
                fontSize = 13.sp,
            )

            Spacer(modifier = Modifier.height(12.dp))

            HotkeyCaptureInput(
                hotkey = viewModel.toggleHotkey,
                onHotkeyCaptured = { hotkey ->
                    viewModel.toggleHotkey = hotkey
                    viewModel.registrationError = null
                },
                onCapturingChanged = { capturing ->
                    viewModel.isHotkeyCaptureActive = capturing
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
            )

            viewModel.registrationError?.let { error ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = error,
                    color = GokfrePalette.Error,
                    fontSize = 12.sp,
                    modifier = Modifier.testTag("hotkey-registration-error"),
                )
            }
        }
    }

    viewModel.startupError?.let { message ->
        StartupErrorDialog(
            message = message,
            onDismiss = { viewModel.startupError = null },
        )
    }
}

@Composable
private fun SettingsScreenHeading(
    title: String,
    description: String,
) {
    Text(
        text = title,
        color = GokfrePalette.Text,
        fontSize = 26.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp,
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = description,
        color = GokfrePalette.Muted,
        fontSize = 14.sp,
    )
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Text(
        text = title.uppercase(),
        color = GokfrePalette.Brown,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.2.sp,
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
    )
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = GokfrePalette.Background,
        border = BorderStroke(1.dp, GokfrePalette.Border),
        elevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            content = content,
        )
    }
}

@Composable
fun StartupErrorDialog(
    message: String,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Could not update startup setting") },
        text = { Text(message) },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("OK")
            }
        },
        modifier = Modifier.testTag("startup-error-dialog"),
    )
}
