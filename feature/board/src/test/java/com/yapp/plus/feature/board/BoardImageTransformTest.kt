package com.yapp.plus.feature.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import com.yapp.plus.feature.board.components.constrainImageOffset
import org.junit.Assert.assertEquals
import org.junit.Test

class BoardImageTransformTest {
    @Test
    fun keepsImageCenteredWhenFitted() {
        assertEquals(
            Offset.Zero,
            constrainImageOffset(Offset(100f, 100f), 1f, IntSize(100, 200), IntSize(200, 100)),
        )
    }

    @Test
    fun limitsPanningToScaledImageBounds() {
        assertEquals(
            Offset(50f, 0f),
            constrainImageOffset(Offset(100f, 100f), 2f, IntSize(100, 200), IntSize(200, 100)),
        )
    }
}
