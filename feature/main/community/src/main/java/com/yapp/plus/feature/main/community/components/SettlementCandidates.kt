package com.yapp.plus.feature.main.community.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.yapp.plus.core.designsystem.components.input.YappTextField
import com.yapp.plus.core.designsystem.components.input.YappTextFieldVariant
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.modifier.noRippleClickable
import com.yapp.plus.core.designsystem.modifier.noRippleToggleable
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.domain.profile.UserPosition
import com.yapp.plus.feature.main.community.R
import com.yapp.plus.feature.main.community.SettlementEditorState
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Composable
internal fun SettlementCandidates(
    state: SettlementEditorState,
    onClose: () -> Unit,
    onEdit: ((SettlementEditorState) -> SettlementEditorState) -> Unit,
) {
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(color = YappMainColor.surface) {
            SettlementCandidateContent(state, onClose, onEdit)
        }
    }
}

@Composable
internal fun SettlementCandidateContent(
    state: SettlementEditorState,
    onClose: () -> Unit,
    onEdit: ((SettlementEditorState) -> SettlementEditorState) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val matching = state.candidates.filter { it.name.contains(query.trim(), ignoreCase = true) }
    Column(Modifier.fillMaxSize().imePadding()) {
        CommunityHeader(stringResource(R.string.community_candidates), onClose)
        SettlementCandidateHeader(state, query, { query = it }) { id ->
            onEdit { current -> current.copy(selected = current.selected - id) }
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding =
                androidx.compose.foundation.layout.PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 4.dp,
                    bottom = 24.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                YappText(
                    stringResource(R.string.community_roster_total, matching.size),
                    YappTypography.scaleT3Regular,
                    YappMainColor.textSubtle,
                )
            }
            items(matching, key = { it.recipientId }) { person ->
                SettlementCandidateRow(
                    name = person.name,
                    team = person.teamName,
                    position = person.position,
                    isChecked = person.recipientId in state.selected,
                    isOwner = person.isMe,
                ) { checked ->
                    onEdit { current ->
                        val recipients = current.selected
                        val selected =
                            if (checked) recipients + person.recipientId else recipients - person.recipientId
                        current.copy(selected = selected)
                    }
                }
            }
        }
        SettlementEditorAction(stringResource(R.string.community_roster_next), enabled = true, onClick = onClose)
    }
}

@Composable
internal fun SettlementCandidateHeader(
    state: SettlementEditorState,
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
                stringResource(R.string.community_candidates),
                YappTypography.scaleT5Bold,
                YappMainColor.textPrimary,
            )
            YappText(
                stringResource(R.string.community_roster_guide),
                YappTypography.scaleT4Regular,
                YappMainColor.textSecondary,
            )
        }
        SettlementSelectedPeople(state, onRemove)
        YappTextField(
            value = query,
            onValueChange = onQuery,
            placeholder = stringResource(R.string.community_search),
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
    state: SettlementEditorState,
    onRemove: (Long) -> Unit,
) {
    androidx.compose.foundation.lazy.LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "organizer") {
            SettlementSelectedPerson(
                name = stringResource(R.string.community_myself),
                position = null,
                onRemove = null,
            )
        }
        items(
            items = state.candidates.filter { it.recipientId in state.selected },
            key = { it.recipientId },
        ) { person ->
            SettlementSelectedPerson(
                name = person.name,
                position = person.position,
                onRemove = { onRemove(person.recipientId) },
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
                painterResource(settlementAvatar(position)),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
            )
            if (onRemove != null) {
                Image(
                    painterResource(R.drawable.settlement_remove),
                    contentDescription = stringResource(R.string.community_remove_candidate, name),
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

@Composable
internal fun SettlementCandidateRow(
    name: String,
    team: String?,
    position: UserPosition?,
    isChecked: Boolean,
    isOwner: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = 40.dp)
                .noRippleToggleable(isChecked, enabled = !isOwner, role = Role.Checkbox, onValueChange = onToggle),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painterResource(settlementAvatar(position)),
            contentDescription = null,
            modifier = Modifier.size(40.dp),
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            YappText(name, YappTypography.scaleT4Bold, YappMainColor.textPrimary)
            val details = listOfNotNull(team, positionLabel(position)).joinToString("  |  ")
            if (details.isNotEmpty()) {
                YappText(details, YappTypography.scaleT2Medium, YappMainColor.textSubtle)
            }
        }
        if (isOwner) {
            YappText(
                stringResource(R.string.community_myself),
                YappTypography.scaleT2Medium,
                YappMainColor.textSecondary,
                Modifier.background(YappMainColor.basement).padding(horizontal = 4.dp, vertical = 2.dp),
            )
        }
        SettlementCheckIcon(isChecked)
    }
}

@Composable
internal fun SettlementCheckIcon(isChecked: Boolean) {
    val resource = if (isChecked) R.drawable.settlement_check_selected else R.drawable.settlement_check_default
    Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
        Image(painterResource(resource), contentDescription = null, modifier = Modifier.fillMaxSize())
    }
}

internal fun settlementAvatar(position: UserPosition?): Int =
    when (position) {
        UserPosition.PM -> DesignSystemR.drawable.graphic_profile_avatar_pm
        UserPosition.DESIGN -> DesignSystemR.drawable.graphic_profile_avatar_designer
        UserPosition.WEB -> DesignSystemR.drawable.graphic_profile_avatar_web
        UserPosition.MOBILE,
        UserPosition.ANDROID,
        UserPosition.IOS,
        -> DesignSystemR.drawable.graphic_profile_avatar_mobile
        UserPosition.AI_NATIVE -> DesignSystemR.drawable.graphic_profile_avatar_ai
        else -> DesignSystemR.drawable.graphic_profile_avatar_server
    }

@Composable
internal fun positionLabel(position: UserPosition?): String? {
    val label =
        when (position) {
            UserPosition.PM -> R.string.community_position_pm
            UserPosition.DESIGN -> R.string.community_position_designer
            UserPosition.WEB -> R.string.community_position_web
            UserPosition.MOBILE -> R.string.community_position_mobile
            UserPosition.ANDROID -> R.string.community_position_android
            UserPosition.IOS -> R.string.community_position_ios
            UserPosition.SERVER -> R.string.community_position_server
            UserPosition.AI_NATIVE -> R.string.community_position_ai
            else -> return null
        }
    return stringResource(label)
}
