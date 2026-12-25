package com.yapp.plus.core.ui.components.verification

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.domain.attendance.model.TeamAttendancePhotoImage

@Composable
fun VerificationPhotoViewer(
    image: TeamAttendancePhotoImage?,
    onClose: () -> Unit,
    onUnavailable: () -> Unit,
    onRetry: () -> Unit,
    isRecovering: Boolean = false,
) {
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        ConfigureViewerSystemBars()
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            ZoomableVerificationPhoto(image, onUnavailable, onRetry, isRecovering)
            IconButton(
                onClick = onClose,
                modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(top = 8.dp, end = 8.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_close),
                    contentDescription = stringResource(R.string.home_team_result_close),
                    tint = Color.White,
                )
            }
        }
    }
}

@Composable
private fun ZoomableVerificationPhoto(
    image: TeamAttendancePhotoImage?,
    onUnavailable: () -> Unit,
    onRetry: () -> Unit,
    isRecovering: Boolean,
) {
    var viewport by remember { mutableStateOf(IntSize.Zero) }
    var imageSize by remember(image) { mutableStateOf(IntSize.Zero) }
    var scale by remember(image) { mutableStateOf(1f) }
    var offset by remember(image) { mutableStateOf(Offset.Zero) }
    val transform =
        rememberTransformableState { zoom, pan, _ ->
            val nextScale = (scale * zoom).coerceIn(1f, 5f)
            offset = constrainVerificationPhotoOffset(offset + pan, nextScale, viewport, imageSize)
            scale = nextScale
        }
    Box(
        Modifier
            .fillMaxSize()
            .clipToBounds()
            .onSizeChanged {
                viewport = it
                scale = 1f
                offset = Offset.Zero
            }.transformable(transform, enabled = imageSize != IntSize.Zero),
    ) {
        VerificationPhoto(
            image = image,
            modifier =
                Modifier.fillMaxSize().graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = offset.x
                    translationY = offset.y
                },
            onUnavailable = {
                imageSize = IntSize.Zero
                scale = 1f
                offset = Offset.Zero
                onUnavailable()
            },
            onRetry = onRetry,
            onLoaded = {
                imageSize = it
            },
            contentScale = ContentScale.Fit,
            fullScreen = true,
            isRecovering = isRecovering,
        )
    }
}

internal fun constrainVerificationPhotoOffset(
    offset: Offset,
    scale: Float,
    viewport: IntSize,
    image: IntSize,
): Offset {
    if (viewport == IntSize.Zero || image.width <= 0 || image.height <= 0) return Offset.Zero
    val fit = minOf(viewport.width.toFloat() / image.width, viewport.height.toFloat() / image.height)
    val maxX = ((image.width * fit * scale - viewport.width) / 2f).coerceAtLeast(0f)
    val maxY = ((image.height * fit * scale - viewport.height) / 2f).coerceAtLeast(0f)
    return Offset(offset.x.coerceIn(-maxX, maxX), offset.y.coerceIn(-maxY, maxY))
}

@Composable
private fun ConfigureViewerSystemBars() {
    val window = (LocalView.current.parent as? DialogWindowProvider)?.window
    DisposableEffect(window) {
        val controller = window?.let { WindowCompat.getInsetsController(it, it.decorView) }
        val previousStatus = controller?.isAppearanceLightStatusBars
        val previousNavigation = controller?.isAppearanceLightNavigationBars
        controller?.isAppearanceLightStatusBars = false
        controller?.isAppearanceLightNavigationBars = false
        onDispose {
            previousStatus?.let { controller?.isAppearanceLightStatusBars = it }
            previousNavigation?.let { controller?.isAppearanceLightNavigationBars = it }
        }
    }
}
