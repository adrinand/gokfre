@file:Suppress("MagicNumber")

package com.adrinand.gokfre.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object GokfreIcons {
    val Layout: ImageVector by lazy { layoutIcon() }
    val Keyboard: ImageVector by lazy { keyboardIcon() }

    private fun layoutIcon(): ImageVector =
        ImageVector.Builder(
            name = "Layout",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.7f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                roundedSquare(3f, 3f, 7f, 7f, 1.5f)
                roundedSquare(14f, 3f, 7f, 7f, 1.5f)
                roundedSquare(3f, 14f, 7f, 7f, 1.5f)
                roundedSquare(14f, 14f, 7f, 7f, 1.5f)
            }
        }.build()

    private fun keyboardIcon(): ImageVector =
        ImageVector.Builder(
            name = "Keyboard",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.7f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                roundedSquare(3f, 6f, 18f, 12f, 2f)
                moveTo(7f, 10f)
                horizontalLineTo(7.01f)
                moveTo(11f, 10f)
                horizontalLineTo(11.01f)
                moveTo(15f, 10f)
                horizontalLineTo(15.01f)
                moveTo(7f, 14f)
                horizontalLineTo(17f)
            }
        }.build()

    private fun PathBuilder.roundedSquare(
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        radius: Float,
    ) {
        moveTo(x + radius, y)
        horizontalLineTo(x + width - radius)
        quadTo(x + width, y, x + width, y + radius)
        verticalLineTo(y + height - radius)
        quadTo(x + width, y + height, x + width - radius, y + height)
        horizontalLineTo(x + radius)
        quadTo(x, y + height, x, y + height - radius)
        verticalLineTo(y + radius)
        quadTo(x, y, x + radius, y)
        close()
    }
}
