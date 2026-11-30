package com.yapp.plus.core.designsystem.components.input

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.modifier.noRippleSelectable
import com.yapp.plus.core.designsystem.modifier.noRippleToggleable
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappRadius
import com.yapp.plus.core.designsystem.theme.YappSpacing
import com.yapp.plus.core.designsystem.theme.YappTypography

/** Checkmark presentation; selection semantics follow the caller's actual selection policy. */
@Composable
fun YappSelectBox(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selectionRole: Role = Role.Checkbox,
    description: String? = null,
) {
    require(selectionRole == Role.Checkbox || selectionRole == Role.RadioButton)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val borderColor =
        if (selected && enabled) YappMainColor.textPrimary else YappMainColor.border
    val contentColor = if (enabled) YappMainColor.textPrimary else YappMainColor.textDisabled
    val selectionModifier =
        if (selectionRole == Role.Checkbox) {
            Modifier.noRippleToggleable(selected, enabled, Role.Checkbox, interactionSource) {
                onClick()
            }
        } else {
            Modifier.noRippleSelectable(
                selected,
                selectionRole,
                enabled,
                interactionSource,
                onClick,
            )
        }
    Surface(
        modifier = modifier,
        color =
            if (pressed && enabled) {
                YappMainColor.transparentPressed.compositeOver(YappMainColor.surface)
            } else {
                YappMainColor.surface
            },
        shape = RoundedCornerShape(YappRadius.r3),
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .then(selectionModifier)
                    .padding(
                        start = YappSpacing.x5,
                        end = YappSpacing.x4,
                        top = YappSpacing.x4,
                        bottom = YappSpacing.x4,
                    ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(YappSpacing.x1_5),
        ) {
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(YappSpacing.x0_5),
            ) {
                YappText(label, YappTypography.scaleT5Medium, contentColor)
                description?.let {
                    YappText(
                        it,
                        YappTypography.scaleT3Regular,
                        if (enabled) YappMainColor.textSecondary else YappMainColor.textDisabled,
                    )
                }
            }
            Icon(
                painterResource(R.drawable.ic_select_box_checkmark),
                contentDescription = null,
                modifier = Modifier.size(YappSpacing.x5),
                tint =
                    when {
                        !enabled -> YappMainColor.textDisabled
                        selected -> contentColor
                        else -> YappMainColor.textFaint
                    },
            )
        }
    }
}
