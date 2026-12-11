package com.yapp.plus.feature.community.candidates.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.input.YappTextField
import com.yapp.plus.core.designsystem.components.input.YappTextFieldVariant
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.modifier.noRippleClickable
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.core.ui.mapper.profileAvatarRes
import com.yapp.plus.domain.profile.model.UserPosition
import com.yapp.plus.domain.settlement.model.SettlementCandidate
import com.yapp.plus.feature.community.R
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Composable
internal fun SettlementCandidateHeader(
    candidates: List<SettlementCandidate>,
    selected: Set<Long>,
    query: String,
    onQuery: (String) -> Unit,
    onRemove: (Long) -> Unit,
) {
    Column(
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            YappText(
                stringResource(DesignSystemR.string.community_candidates),
                YappTypography.scaleT5Bold,
                YappMainColor.textPrimary,
            )
            YappText(
                stringResource(DesignSystemR.string.community_roster_guide),
                YappTypography.scaleT4Regular,
                YappMainColor.textSecondary,
            )
        }
        SettlementSelectedPeople(candidates, selected, onRemove)
        YappTextField(
            value = query,
            onValueChange = onQuery,
            placeholder = stringResource(DesignSystemR.string.community_search),
            variant = YappTextFieldVariant.Form,
            leadingIcon = {
                Image(
                    painterResource(R.drawable.settlement_search),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            },
        )
    }
}

@Composable
internal fun SettlementSelectedPeople(
    candidates: List<SettlementCandidate>,
    selected: Set<Long>,
    onRemove: (Long) -> Unit,
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "organizer") {
            SettlementSelectedPerson(
                name = stringResource(DesignSystemR.string.community_myself),
                position = null,
                onRemove = null,
            )
        }
        items(
            items = candidates.filter { it.userId in selected },
            key = { it.userId },
        ) { person ->
            SettlementSelectedPerson(
                name = person.name,
                position = person.position,
                onRemove = { onRemove(person.userId) },
            )
        }
    }
}

@Composable
internal fun SettlementSelectedPerson(
    name: String,
    position: UserPosition?,
    onRemove: (() -> Unit)?,
) {
    Column(
        modifier = Modifier.width(56.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(Modifier.size(48.dp)) {
            Image(
                painterResource(position.profileAvatarRes() ?: DesignSystemR.drawable.graphic_profile_avatar_server),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
            )
            if (onRemove != null) {
                Image(
                    painterResource(R.drawable.settlement_remove),
                    contentDescription = stringResource(DesignSystemR.string.community_remove_candidate, name),
                    modifier =
                        Modifier
                            .align(Alignment.TopEnd)
                            .size(20.dp)
                            .noRippleClickable(role = Role.Button, onClick = onRemove),
                )
            }
        }
        YappText(
            name,
            YappTypography.scaleT2Medium,
            YappMainColor.textPrimary,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
        )
    }
}
