package com.adrinand.gokfre.ui

import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs
import org.junit.Test

class LayoutPreviewShapeTest {
    @Test
    fun `zero radius keeps square corners`() {
        val shape =
            previewCellShape(
                cornerRadius = 0.dp,
                topRow = true,
                bottomRow = true,
                leftColumn = true,
                rightColumn = true,
            )

        shape.shouldBeSameInstanceAs(RectangleShape)
    }

    @Test
    fun `top left cell rounds only its outer corner`() {
        val shape = topLeftShape()

        shape.topStart shouldBe CornerSize(10.dp)
        shape.topEnd shouldBe CornerSize(0.dp)
        shape.bottomEnd shouldBe CornerSize(0.dp)
        shape.bottomStart shouldBe CornerSize(0.dp)
    }

    @Test
    fun `bottom right cell rounds only its outer corner`() {
        val shape =
            previewCellShape(
                cornerRadius = 10.dp,
                topRow = false,
                bottomRow = true,
                leftColumn = false,
                rightColumn = true,
            ) as RoundedCornerShape

        shape.topStart shouldBe CornerSize(0.dp)
        shape.topEnd shouldBe CornerSize(0.dp)
        shape.bottomEnd shouldBe CornerSize(10.dp)
        shape.bottomStart shouldBe CornerSize(0.dp)
    }

    @Test
    fun `non corner cell stays square`() {
        val shape =
            previewCellShape(
                cornerRadius = 10.dp,
                topRow = false,
                bottomRow = false,
                leftColumn = false,
                rightColumn = false,
            )

        shape.shouldBeSameInstanceAs(RectangleShape)
    }

    private fun topLeftShape(): RoundedCornerShape =
        previewCellShape(
            cornerRadius = 10.dp,
            topRow = true,
            bottomRow = false,
            leftColumn = true,
            rightColumn = false,
        ) as RoundedCornerShape
}
