package com.yapp.plus.feature.community.impromptu.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.svg.SvgDecoder
import com.yapp.plus.core.designsystem.components.main.YappDetailHeader
import com.yapp.plus.core.designsystem.modifier.WithoutRipple
import com.yapp.plus.feature.community.impromptu.R
import com.yapp.plus.core.designsystem.R as DSR
import com.yapp.plus.core.designsystem.theme.YappSpacing as Spacing

@Composable
internal fun ImpromptuDetailHeader(
    canManage: Boolean,
    onBack: () -> Unit,
    onManage: () -> Unit,
) {
    val context = LocalContext.current
    val request =
        remember(context) {
            ImageRequest
                .Builder(context)
                .data(R.raw.impromptu_more)
                .decoderFactory(SvgDecoder.Factory())
                .build()
        }
    Box {
        YappDetailHeader(
            title = stringResource(DSR.string.impromptu_title),
            backDescription = stringResource(DSR.string.gathering_back),
            onBack = onBack,
        )
        if (canManage) {
            WithoutRipple {
                IconButton(
                    onClick = onManage,
                    modifier =
                        Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = Spacing.x1)
                            .size(Spacing.x12),
                ) {
                    AsyncImage(
                        model = request,
                        contentDescription = stringResource(DSR.string.impromptu_manage),
                        modifier = Modifier.size(Spacing.x6),
                    )
                }
            }
        }
    }
}
