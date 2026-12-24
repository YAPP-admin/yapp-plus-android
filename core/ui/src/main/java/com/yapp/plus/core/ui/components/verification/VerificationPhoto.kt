package com.yapp.plus.core.ui.components.verification

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.domain.attendance.model.TeamAttendancePhotoImage
import java.time.Instant

@Composable
fun VerificationPhoto(
    image: TeamAttendancePhotoImage?,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    Box(modifier.background(YappMainColor.basement), contentAlignment = Alignment.Center) {
        if (image != null && image.expiresAt.isAfter(Instant.now())) {
            var loadFailed by remember(image) { mutableStateOf(false) }
            val request =
                remember(context, image) {
                    ImageRequest
                        .Builder(context)
                        .data(image.url)
                        .build()
                }
            AsyncImage(
                model = request,
                contentDescription = stringResource(R.string.home_team_result_submitted_photo),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                onSuccess = { loadFailed = false },
                onError = { loadFailed = true },
            )
            if (loadFailed) PhotoUnavailable()
        } else {
            PhotoUnavailable()
        }
    }
}

@Composable
private fun PhotoUnavailable() {
    YappText(
        stringResource(R.string.home_team_verifications_photo_unavailable),
        YappTypography.scaleT2Regular,
        YappMainColor.textSubtle,
    )
}
