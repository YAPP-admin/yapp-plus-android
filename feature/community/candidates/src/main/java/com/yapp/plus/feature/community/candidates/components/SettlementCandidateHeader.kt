package com.yapp.plus.feature.community.candidates.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.input.YappTextField
import com.yapp.plus.core.designsystem.components.input.YappTextFieldVariant
import com.yapp.plus.core.designsystem.components.surface.YappClickableSurface
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.modifier.WithoutRipple
import com.yapp.plus.core.designsystem.modifier.noRippleClickable
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappRadius
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.core.ui.mapper.profileAvatarRes
import com.yapp.plus.domain.generation.model.Generation
import com.yapp.plus.domain.profile.model.UserPosition
import com.yapp.plus.domain.settlement.model.SettlementCandidate
import com.yapp.plus.feature.community.R
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Composable
internal fun SettlementCandidateHeader(
    candidates: List<SettlementCandidate>,
    selected: Set<Long>,
    query: String,
    generations: List<Generation>,
    selectedGenerationId: Long?,
    generationOptionsFailed: Boolean,
    onQuery: (String) -> Unit,
    onGenerationSelected: (Long) -> Unit,
    onRetryGenerationOptions: () -> Unit,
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
        if (generations.isNotEmpty()) {
            SettlementGenerationFilter(
                generations = generations,
                selectedGenerationId = selectedGenerationId,
                onGenerationSelected = onGenerationSelected,
            )
        }
        if (generationOptionsFailed) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                YappText(
                    stringResource(DesignSystemR.string.community_generation_filter_error),
                    YappTypography.scaleT3Regular,
                    YappMainColor.textSubtle,
                )
                YappText(
                    stringResource(DesignSystemR.string.yapp_load_error_retry),
                    YappTypography.scaleT3Medium,
                    YappMainColor.brand,
                    modifier = Modifier.noRippleClickable(role = Role.Button, onClick = onRetryGenerationOptions),
                )
            }
        }
    }
}

@Composable
private fun SettlementGenerationFilter(
    generations: List<Generation>,
    selectedGenerationId: Long?,
    onGenerationSelected: (Long) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedGeneration = generations.firstOrNull { it.id == selectedGenerationId } ?: generations.first()

    Box {
        YappClickableSurface(
            onClick = { expanded = !expanded },
            modifier = Modifier.height(36.dp),
            color = YappMainColor.surface,
            contentColor = YappMainColor.textPrimary,
            shape = YappRadius.full,
            border = BorderStroke(1.dp, YappMainColor.border),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                YappText(
                    selectedGeneration.name,
                    YappTypography.scaleT4Medium,
                    YappMainColor.textPrimary,
                )
                Icon(
                    painterResource(
                        if (expanded) {
                            DesignSystemR.drawable.ic_chevron_up
                        } else {
                            DesignSystemR.drawable.ic_chevron_down
                        },
                    ),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = YappMainColor.textPrimary,
                )
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.width(240.dp),
            shape = RoundedCornerShape(YappRadius.r5),
            containerColor = YappMainColor.surface,
            tonalElevation = 0.dp,
            shadowElevation = 4.dp,
        ) {
            generations.forEach { generation ->
                WithoutRipple {
                    DropdownMenuItem(
                        text = {
                            YappText(
                                generation.name,
                                YappTypography.scaleT4Regular,
                                YappMainColor.textPrimary,
                            )
                        },
                        onClick = {
                            onGenerationSelected(generation.id)
                            expanded = false
                        },
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        trailingIcon = {
                            if (generation.id == selectedGenerationId) {
                                Icon(
                                    painterResource(DesignSystemR.drawable.ic_select_box_checkmark),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = YappMainColor.textPrimary,
                                )
                            }
                        },
                    )
                }
            }
        }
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
