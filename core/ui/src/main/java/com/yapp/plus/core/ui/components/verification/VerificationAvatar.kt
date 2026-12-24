package com.yapp.plus.core.ui.components.verification

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.ui.mapper.profileAvatarRes
import com.yapp.plus.domain.profile.model.UserPosition

@Composable
fun VerificationAvatar(
    position: UserPosition?,
    size: Dp,
    placeholder: Boolean,
    completed: Boolean = false,
) {
    Box(Modifier.size(size)) {
        val avatar = position.profileAvatarRes()
        if (avatar != null && !placeholder) {
            Image(
                painter = painterResource(avatar),
                contentDescription = null,
                modifier = Modifier.size(size).clip(CircleShape),
            )
        } else {
            EmptyVerificationAvatar(size)
        }
        if (completed) {
            Box(
                modifier =
                    Modifier
                        .align(Alignment.BottomEnd)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(YappMainColor.verificationPositive),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_select_box_checkmark),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(10.dp),
                )
            }
        }
    }
}

@Composable
private fun EmptyVerificationAvatar(size: Dp) {
    Box(
        modifier =
            Modifier.size(size).drawBehind {
                val width = 1.dp.toPx()
                drawCircle(
                    color = YappMainColor.dividerWeak,
                    radius = this.size.minDimension / 2 - width / 2,
                    style =
                        Stroke(
                            width = width,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 2.dp.toPx())),
                        ),
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_navigation_user),
            contentDescription = null,
            tint = YappMainColor.dividerWeak,
            modifier = Modifier.size(size * 0.7f),
        )
    }
}
