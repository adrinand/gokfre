package com.adrinand.gokfre.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun SettingsScreenHeading(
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
    Spacer(modifier = Modifier.height(24.dp))
}
