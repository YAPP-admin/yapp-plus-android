package com.yapp.plus.feature.community.gathering

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.svg.SvgDecoder
import com.yapp.plus.core.designsystem.theme.YappMainColor

@Composable
internal fun GatheringImage(
    url: String?,
    description: String?,
    modifier: Modifier = Modifier,
    onError: () -> Unit = {},
    contentScale: ContentScale = ContentScale.Crop,
) {
    val context = LocalContext.current
    val request =
        remember(url, context) {
            ImageRequest
                .Builder(context)
                .data(url)
                .memoryCachePolicy(CachePolicy.DISABLED)
                .diskCachePolicy(CachePolicy.DISABLED)
                .build()
        }
    AsyncImage(
        model = request,
        contentDescription = description,
        modifier = modifier.clip(RoundedCornerShape(12.dp)).background(YappMainColor.neutralWeakAlpha),
        contentScale = contentScale,
        onError = { if (url != null) onError() },
    )
}

@Composable
internal fun GatheringGraphic(
    resource: Int,
    description: String?,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val request =
        remember(resource, context) {
            ImageRequest
                .Builder(context)
                .data(resource)
                .decoderFactory(SvgDecoder.Factory())
                .build()
        }
    AsyncImage(model = request, contentDescription = description, modifier = modifier)
}
