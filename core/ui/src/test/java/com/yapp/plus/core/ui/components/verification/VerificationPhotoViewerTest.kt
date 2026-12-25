package com.yapp.plus.core.ui.components.verification

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import org.junit.Assert.assertEquals
import org.junit.Test

class VerificationPhotoViewerTest {
    @Test
    fun fittedImageCannotPanPastViewport() {
        val viewport = IntSize(1000, 800)
        val image = IntSize(1000, 500)
        assertEquals(Offset.Zero, constrainVerificationPhotoOffset(Offset(100f, 100f), 1f, viewport, image))
        assertEquals(
            Offset(500f, 100f),
            constrainVerificationPhotoOffset(Offset(900f, 900f), 2f, viewport, image),
        )
    }
}
