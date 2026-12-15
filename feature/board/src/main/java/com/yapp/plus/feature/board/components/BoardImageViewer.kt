package com.yapp.plus.feature.board.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import coil3.compose.SubcomposeAsyncImage
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.size.Size
import com.yapp.plus.core.designsystem.modifier.shimmerEffect
import com.yapp.plus.core.designsystem.theme.YappShimmerColor
import com.yapp.plus.feature.board.R
import com.yapp.plus.feature.board.model.BoardImageViewerState
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Composable
internal fun BoardImageViewer(
    state: BoardImageViewerState,
    onClose: () -> Unit,
    onRetry: () -> Unit,
) {
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        ConfigureImageViewerSystemBars()
        BoardImageViewerContent(state, onClose, onRetry)
    }
}

@Composable
internal fun BoardImageViewerContent(
    state: BoardImageViewerState,
    onClose: () -> Unit,
    onRetry: () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize().background(Color.Black),
        contentAlignment = Alignment.Center,
    ) {
        when (state) {
            is BoardImageViewerState.Loading -> BoardImageLoading()
            is BoardImageViewerState.Error -> BoardImageError(onRetry)
            is BoardImageViewerState.Content -> BoardFullImage(state, onRetry)
        }
        IconButton(
            onClick = onClose,
            modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(top = 8.dp, end = 8.dp),
        ) {
            Icon(
                painter = painterResource(DesignSystemR.drawable.ic_close),
                contentDescription = stringResource(R.string.board_image_close),
                tint = Color.White,
            )
        }
    }
}

@Composable
private fun BoardFullImage(
    state: BoardImageViewerState.Content,
    onRetry: () -> Unit,
) {
    val context = LocalContext.current
    val request =
        remember(context, state.image.url) {
            ImageRequest
                .Builder(context)
                .data(state.image.url)
                .size(Size.ORIGINAL)
                .memoryCachePolicy(CachePolicy.DISABLED)
                .diskCachePolicy(CachePolicy.DISABLED)
                .build()
        }
    var viewport by remember { mutableStateOf(IntSize.Zero) }
    var imageSize by remember(state.image.url) { mutableStateOf(IntSize.Zero) }
    var scale by remember(state.image.url) { mutableStateOf(1f) }
    var offset by remember(state.image.url) { mutableStateOf(Offset.Zero) }
    val transform =
        rememberTransformableState { zoom, pan, _ ->
            val nextScale = (scale * zoom).coerceIn(1f, 5f)
            offset = constrainImageOffset(offset + pan, nextScale, viewport, imageSize)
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
        SubcomposeAsyncImage(
            model = request,
            contentDescription = state.image.filename,
            modifier =
                Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationX = offset.x
                        translationY = offset.y
                    },
            contentScale = ContentScale.Fit,
            onSuccess = {
                imageSize = IntSize(it.result.image.width, it.result.image.height)
            },
            loading = { BoardImageLoading() },
            error = { BoardImageError(onRetry) },
        )
    }
}

internal fun constrainImageOffset(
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
private fun BoardImageLoading() {
    Box(
        Modifier.fillMaxSize().shimmerEffect(
            baseColor = YappShimmerColor.darkBase,
            shimmerColor = YappShimmerColor.darkHighlight,
        ),
    )
}

@Composable
private fun BoardImageError(onRetry: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(stringResource(R.string.board_image_error), color = Color.White)
        TextButton(onClick = onRetry) {
            Text(stringResource(R.string.board_image_retry), color = Color.White)
        }
    }
}

@Composable
private fun ConfigureImageViewerSystemBars() {
    val window = (LocalView.current.parent as? DialogWindowProvider)?.window
    DisposableEffect(window) {
        val controller = window?.let { WindowCompat.getInsetsController(it, it.decorView) }
        val statusBarAppearance = controller?.isAppearanceLightStatusBars
        val navigationBarAppearance = controller?.isAppearanceLightNavigationBars
        controller?.isAppearanceLightStatusBars = false
        controller?.isAppearanceLightNavigationBars = false
        onDispose {
            statusBarAppearance?.let { controller?.isAppearanceLightStatusBars = it }
            navigationBarAppearance?.let { controller?.isAppearanceLightNavigationBars = it }
        }
    }
}
