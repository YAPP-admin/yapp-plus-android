package com.yapp.plus.feature.community.impromptu.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.R as DSR

private val COVER_HEIGHT = 180.dp

@Composable
internal fun ImpromptuCover(
    url: String,
    onError: () -> Unit,
) {
    val context = LocalContext.current
    val request =
        remember(context, url) {
            ImageRequest
                .Builder(context)
                .data(url)
                .memoryCachePolicy(CachePolicy.DISABLED)
                .diskCachePolicy(CachePolicy.DISABLED)
                .build()
        }
    AsyncImage(
        model = request,
        contentDescription = stringResource(DSR.string.impromptu_photo),
        modifier =
            Modifier
                .fillMaxWidth()
                .height(COVER_HEIGHT)
                .background(YappMainColor.basement),
        contentScale = ContentScale.Crop,
        onError = { onError() },
    )
}
