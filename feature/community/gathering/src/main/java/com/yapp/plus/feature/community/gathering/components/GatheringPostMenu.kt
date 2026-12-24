package com.yapp.plus.feature.community.gathering.components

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.modifier.WithoutRipple
import com.yapp.plus.core.designsystem.modifier.noRippleClickable
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.feature.community.gathering.GatheringGraphic
import com.yapp.plus.feature.community.gathering.R
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Composable
internal fun GatheringPostMenu(
    enabled: Boolean,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember(enabled) { mutableStateOf(false) }
    Box(modifier.padding(end = 4.dp)) {
        WithoutRipple {
            IconButton(
                onClick = { expanded = true },
                enabled = enabled,
                modifier = Modifier.size(48.dp),
            ) {
                GatheringGraphic(
                    R.raw.gathering_more,
                    stringResource(DesignSystemR.string.gathering_post_menu),
                    Modifier.size(24.dp),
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
                text = stringResource(DesignSystemR.string.gathering_delete),
                style = YappTypography.scaleT5Regular,
                color = YappMainColor.critical,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .noRippleClickable(enabled = enabled, role = Role.Button) {
                            expanded = false
                            onDelete()
                        }.padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
    }
}
