package com.yapp.plus.feature.community.settlement.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.yapp.plus.core.designsystem.components.surface.YappClickableSurface
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.feature.community.R
import com.yapp.plus.feature.community.settlement.model.SettlementEditorState
import com.yapp.plus.core.designsystem.R as DesignSystemR

private const val MAX_RECIPIENT_PREVIEW_AVATARS = 2

private val summaryAvatars =
    listOf(
        R.drawable.settlement_avatar_yellow,
        R.drawable.settlement_avatar_purple,
        R.drawable.settlement_avatar_orange,
    )

@Composable
internal fun SettlementRosterSummary(
    state: SettlementEditorState,
    isEmptyForm: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val selectedNames =
        state.candidates
            .filter { it.recipientId in state.selected }
            .take(MAX_RECIPIENT_PREVIEW_AVATARS)
            .map { it.name }
    val names = (listOf(stringResource(DesignSystemR.string.community_myself)) + selectedNames).joinToString(", ")
    val remaining = state.selected.size - selectedNames.size
    val summary =
        if (remaining >
            0
        ) {
            stringResource(DesignSystemR.string.community_selected_names, names, remaining)
        } else {
            names
        }
    YappClickableSurface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        color = YappMainColor.basement,
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                YappText(
                    text =
                        stringResource(
                            if (isEmptyForm) {
                                DesignSystemR.string.community_roster_count
                            } else {
                                DesignSystemR.string.community_selected_count
                            },
                            state.peopleCount,
                        ),
                    style = YappTypography.scaleT5Bold,
                    color = YappMainColor.textPrimary,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                        summaryAvatars.take(state.peopleCount).forEachIndexed { index, resource ->
                            Image(
                                painter = painterResource(resource),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp).zIndex((summaryAvatars.size - index).toFloat()),
                            )
                        }
                    }
                    YappText(
                        text = summary,
                        style = YappTypography.scaleT4Regular,
                        color = YappMainColor.textSubtle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Image(
                painter = painterResource(R.drawable.settlement_chevron_right),
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}
