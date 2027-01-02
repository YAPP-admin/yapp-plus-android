package com.yapp.plus.feature.community.impromptu.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.svg.SvgDecoder
import com.yapp.plus.core.designsystem.components.main.YappDetailHeader
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.modifier.WithoutRipple
import com.yapp.plus.core.designsystem.modifier.noRippleClickable
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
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
            var expanded by remember { mutableStateOf(false) }
            Box(Modifier.align(Alignment.CenterEnd)) {
                WithoutRipple {
                    IconButton(
                        onClick = { expanded = true },
                        modifier =
                            Modifier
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
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.width(240.dp),
                    offset = DpOffset((-12).dp, (-4).dp),
                    shape = RoundedCornerShape(20.dp),
                    containerColor = YappMainColor.surface,
                    shadowElevation = 8.dp,
                ) {
                    YappText(
                        text = stringResource(DSR.string.impromptu_edit),
                        style = YappTypography.scaleT5Regular,
                        color = YappMainColor.textPrimary,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .noRippleClickable(role = Role.Button) {
                                    expanded = false
                                    onManage()
                                }.padding(horizontal = 16.dp, vertical = 12.dp),
                    )
                }
            }
        }
    }
}
