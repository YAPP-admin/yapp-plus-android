package com.yapp.plus.core.ui.components.verification

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import coil3.compose.AsyncImage
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.size.Size
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.modifier.shimmerEffect
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappShimmerColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.domain.attendance.model.TeamAttendancePhotoImage
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.Instant

@Composable
fun VerificationPhoto(
    image: TeamAttendancePhotoImage?,
    modifier: Modifier = Modifier,
    onUnavailable: () -> Unit = {},
    onRetry: (() -> Unit)? = null,
    onLoaded: (IntSize) -> Unit = {},
    contentScale: ContentScale = ContentScale.Crop,
    fullScreen: Boolean = false,
    isRecovering: Boolean = false,
) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val notifyUnavailable by rememberUpdatedState(onUnavailable)
    var expired by remember(image) { mutableStateOf(image?.expiresAt?.isAfter(Instant.now()) == false) }
    var expirationNotified by remember(image) { mutableStateOf(false) }
    var loadFailed by remember(image) { mutableStateOf(false) }
    var isLoading by remember(image) { mutableStateOf(image != null) }
    LaunchedEffect(image, lifecycle) {
        if (image == null) return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            delay(Duration.between(Instant.now(), image.expiresAt).toMillis().coerceAtLeast(0))
            expired = true
            notifyUnavailable()
            expirationNotified = true
        }
    }
    val isExpired = expired || image?.expiresAt?.isAfter(Instant.now()) == false
    Box(
        modifier.background(if (fullScreen) Color.Black else YappMainColor.basement),
        contentAlignment = Alignment.Center,
    ) {
        if (image != null && !isExpired && !loadFailed) {
            val request =
                remember(context, image, fullScreen) {
                    ImageRequest
                        .Builder(context)
                        .data(image.url)
                        .memoryCachePolicy(CachePolicy.ENABLED)
                        .diskCachePolicy(CachePolicy.DISABLED)
                        .apply { if (fullScreen) size(Size.ORIGINAL) }
                        .build()
                }
            AsyncImage(
                model = request,
                contentDescription = stringResource(R.string.home_team_result_submitted_photo),
                modifier = Modifier.fillMaxSize(),
                contentScale = contentScale,
                onSuccess = {
                    isLoading = false
                    onLoaded(IntSize(it.result.image.width, it.result.image.height))
                },
                onError = {
                    notifyUnavailable()
                    isLoading = false
                    loadFailed = true
                },
            )
        }
        val unavailable = image == null || isExpired || loadFailed
        val awaitingExpiryRecovery = isExpired && !expirationNotified
        if (unavailable && (image == null || (!isRecovering && !awaitingExpiryRecovery))) {
            PhotoUnavailable(onRetry, fullScreen)
        } else if (unavailable || isLoading) {
            val shimmer =
                if (fullScreen) {
                    Modifier.shimmerEffect(YappShimmerColor.darkBase, YappShimmerColor.darkHighlight)
                } else {
                    Modifier.shimmerEffect()
                }
            Box(Modifier.fillMaxSize().then(shimmer))
        }
    }
}

@Composable
private fun PhotoUnavailable(
    onRetry: (() -> Unit)?,
    fullScreen: Boolean,
) {
    val textColor = if (fullScreen) Color.White else YappMainColor.textSubtle
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        YappText(
            stringResource(R.string.home_team_verifications_photo_unavailable),
            YappTypography.scaleT2Regular,
            textColor,
        )
        if (onRetry != null) {
            TextButton(onClick = onRetry) {
                Text(stringResource(R.string.home_team_verifications_retry), color = textColor)
            }
        }
    }
}
