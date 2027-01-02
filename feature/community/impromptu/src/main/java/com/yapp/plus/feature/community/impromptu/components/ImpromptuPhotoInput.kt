package com.yapp.plus.feature.community.impromptu.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import com.yapp.plus.core.designsystem.components.surface.YappClickableSurface
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.modifier.noRippleClickable
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappRadius
import com.yapp.plus.feature.community.impromptu.ImpromptuCreateEvent
import com.yapp.plus.feature.community.impromptu.R
import com.yapp.plus.core.designsystem.R as DSR
import com.yapp.plus.core.designsystem.theme.YappSpacing as Spacing
import com.yapp.plus.core.designsystem.theme.YappTypography as Typography

private val PHOTO_SIZE = 80.dp

@Composable
internal fun ImpromptuPhotoInput(
    uri: String?,
    isEnabled: Boolean,
    onEvent: (ImpromptuCreateEvent) -> Unit,
    existingPhotoUrl: String? = null,
) {
    val selectedPhoto = uri?.takeIf { it.isNotBlank() }
    val photo = selectedPhoto ?: existingPhotoUrl?.takeIf { it.isNotBlank() }
    val counter = stringResource(DSR.string.yapp_field_character_count, if (photo == null) 0 else 1)
    val canPick = isEnabled && selectedPhoto == null
    val context = LocalContext.current
    val model =
        remember(context, photo) {
            ImageRequest
                .Builder(context)
                .data(photo)
                .memoryCachePolicy(CachePolicy.DISABLED)
                .diskCachePolicy(CachePolicy.DISABLED)
                .build()
        }
    val pickLabel = stringResource(DSR.string.impromptu_pick_photo)
    val removeLabel = stringResource(DSR.string.impromptu_remove_photo)
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.x2)) {
        YappClickableSurface(
            onClick = { onEvent(ImpromptuCreateEvent.Pick(ImpromptuCreateEvent.Picker.Photo)) },
            enabled = canPick,
            modifier =
                Modifier
                    .size(PHOTO_SIZE)
                    .semantics { contentDescription = pickLabel },
            color = YappMainColor.surface,
            shape = RoundedCornerShape(YappRadius.r3),
            border = BorderStroke(1.dp, YappMainColor.border),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.x1, Alignment.CenterVertically),
            ) {
                ImpromptuFormIcon(
                    R.raw.impromptu_camera,
                    Spacing.x6,
                    color = if (canPick) null else YappMainColor.textDisabled,
                )
                Row {
                    YappText(counter, Typography.scaleT2Regular, YappMainColor.textPrimary)
                    YappText(
                        stringResource(DSR.string.impromptu_photo_limit),
                        Typography.scaleT2Regular,
                        YappMainColor.textSubtle,
                    )
                }
            }
        }
        if (photo != null) {
            Box(Modifier.size(PHOTO_SIZE)) {
                AsyncImage(
                    model,
                    contentDescription = stringResource(DSR.string.impromptu_photo),
                    modifier =
                        Modifier
                            .size(PHOTO_SIZE)
                            .clip(RoundedCornerShape(YappRadius.r3))
                            .border(1.dp, YappMainColor.border, RoundedCornerShape(YappRadius.r3))
                            .background(YappMainColor.basement),
                    contentScale = ContentScale.Crop,
                    onError = { if (selectedPhoto != null) onEvent(ImpromptuCreateEvent.PhotoFailed(selectedPhoto)) },
                )
                if (selectedPhoto != null) {
                    Box(
                        Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = Spacing.x1_5, y = -Spacing.x1_5)
                            .size(Spacing.x6)
                            .background(YappMainColor.surface, CircleShape)
                            .padding(Spacing.x0_5)
                            .background(YappMainColor.neutralSolid, CircleShape)
                            .semantics { contentDescription = removeLabel }
                            .noRippleClickable(enabled = isEnabled, role = Role.Button) {
                                onEvent(ImpromptuCreateEvent.RemovePhoto)
                            },
                        contentAlignment = Alignment.Center,
                    ) { ImpromptuFormIcon(R.raw.impromptu_remove, Spacing.x2_5) }
                }
            }
        }
    }
}
