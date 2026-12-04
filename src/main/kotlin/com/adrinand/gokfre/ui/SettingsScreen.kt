package com.adrinand.gokfre.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adrinand.gokfre.viewmodel.SettingsViewModel

private enum class SettingsTab {
    LAYOUT,
    GENERAL,
}

@Composable
fun SettingsScreen(viewModel: SettingsViewModel) {
    var selectedTab by remember { mutableStateOf(SettingsTab.LAYOUT) }

    Scaffold(
        modifier = Modifier.fillMaxSize().testTag("settings-screen"),
        containerColor = GokfrePalette.BackgroundAlt,
        bottomBar = {
            Column(modifier = Modifier.fillMaxWidth().background(GokfrePalette.Background)) {
                HorizontalDivider(color = GokfrePalette.Border, thickness = 1.dp)
                NavigationBar(
                    containerColor = GokfrePalette.Background,
                    contentColor = GokfrePalette.Muted,
                    tonalElevation = 0.dp,
                ) {
                    NavigationBarItem(
                        selected = selectedTab == SettingsTab.LAYOUT,
                        onClick = { selectedTab = SettingsTab.LAYOUT },
                        icon = {
                            SettingsTabIcon(
                                imageVector = GokfreIcons.Layout,
                                selected = selectedTab == SettingsTab.LAYOUT,
                                modifier = Modifier.testTag("layout-tab-icon"),
                            )
                        },
                        label = { Text("Layout", fontSize = 12.sp, fontWeight = FontWeight.Medium) },
                        colors =
                            NavigationBarItemDefaults.colors(
                                selectedIconColor = GokfrePalette.Brown,
                                selectedTextColor = GokfrePalette.Brown,
                                indicatorColor = Color.Transparent,
                                unselectedIconColor = GokfrePalette.Muted,
                                unselectedTextColor = GokfrePalette.Muted,
                            ),
                        modifier = Modifier.testTag("layout-tab"),
                    )
                    NavigationBarItem(
                        selected = selectedTab == SettingsTab.GENERAL,
                        onClick = { selectedTab = SettingsTab.GENERAL },
                        icon = {
                            SettingsTabIcon(
                                imageVector = GokfreIcons.Keyboard,
                                selected = selectedTab == SettingsTab.GENERAL,
                                modifier = Modifier.testTag("general-tab-icon"),
                            )
                        },
                        label = { Text("General", fontSize = 12.sp, fontWeight = FontWeight.Medium) },
                        colors =
                            NavigationBarItemDefaults.colors(
                                selectedIconColor = GokfrePalette.Brown,
                                selectedTextColor = GokfrePalette.Brown,
                                indicatorColor = Color.Transparent,
                                unselectedIconColor = GokfrePalette.Muted,
                                unselectedTextColor = GokfrePalette.Muted,
                            ),
                        modifier = Modifier.testTag("general-tab"),
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier =
                Modifier.fillMaxSize()
                    .padding(innerPadding)
                    .background(GokfrePalette.BackgroundAlt),
        ) {
            if (selectedTab == SettingsTab.LAYOUT) {
                LayoutSettingsScreen(viewModel)
            } else {
                GeneralSettingsScreen(viewModel)
            }
        }
    }
}

@Composable
private fun SettingsTabIcon(
    imageVector: ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .size(30.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(if (selected) GokfrePalette.AccentWash else Color.Transparent),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = imageVector,
            contentDescription = null,
            tint = if (selected) GokfrePalette.Brown else GokfrePalette.Muted,
            modifier = Modifier.size(20.dp),
        )
    }
}
