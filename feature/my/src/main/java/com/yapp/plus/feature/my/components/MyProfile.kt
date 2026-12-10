package com.yapp.plus.feature.my.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.chip.YappChip
import com.yapp.plus.core.designsystem.components.chip.YappChipColor
import com.yapp.plus.core.designsystem.components.chip.YappChipSize
import com.yapp.plus.core.designsystem.components.chip.YappChipStyle
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.core.ui.mapper.positionLabelRes
import com.yapp.plus.core.ui.mapper.profileAvatarRes
import com.yapp.plus.domain.profile.model.MembershipStatus
import com.yapp.plus.feature.my.R
import com.yapp.plus.feature.my.model.MyProfileUiModel
import com.yapp.plus.feature.my.model.MyProfileUiState
import com.yapp.plus.core.designsystem.R as DesignSystemR

@Composable
internal fun MyProfileSection(
    state: MyProfileUiState,
    showRequestState: Boolean = true,
) {
    val savedName =
        when (state) {
            is MyProfileUiState.Loading -> state.savedName
            is MyProfileUiState.Error -> state.savedName
            MyProfileUiState.Unavailable, is MyProfileUiState.Content -> null
        }
    val profile =
        (state as? MyProfileUiState.Content)?.profile
            ?: savedName?.takeIf(String::isNotBlank)?.let { MyProfileUiModel(name = it) }
    Column {
        MyProfile(profile)
        if (!showRequestState) return@Column
        when (state) {
            is MyProfileUiState.Loading ->
                MyRequestState(
                    message = stringResource(DesignSystemR.string.my_profile_loading),
                    isLoading = true,
                )
            is MyProfileUiState.Error ->
                MyRequestState(
                    message = stringResource(DesignSystemR.string.my_profile_error),
                )
            MyProfileUiState.Unavailable, is MyProfileUiState.Content -> Unit
        }
    }
}

@Composable
internal fun MyProfile(
    profile: MyProfileUiModel?,
    modifier: Modifier = Modifier,
) {
    val emptyValue = stringResource(DesignSystemR.string.my_empty_value)
    val generation = profile?.generation?.let { stringResource(DesignSystemR.string.my_profile_generation, it) }
    val teamName = profile?.teamName
    val affiliation =
        if (generation != null && teamName != null) {
            stringResource(DesignSystemR.string.my_profile_generation_team, generation, teamName)
        } else {
            generation ?: emptyValue
        }
    Row(
        modifier = modifier.padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(profile?.position.profileAvatarRes() ?: R.drawable.graphic_user_profile),
            contentDescription = null,
            modifier = Modifier.size(66.dp),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                YappText(
                    text = profile?.name ?: emptyValue,
                    style = YappTypography.scaleT7Bold,
                    color = YappMainColor.textPrimary,
                    modifier = Modifier.weight(1f, fill = false),
                )
                YappChip(
                    text = stringResource(profile?.role.labelResource()),
                    color = YappChipColor.Brand,
                    size = YappChipSize.Profile,
                    style = YappChipStyle.Fill,
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                YappText(
                    text = affiliation,
                    style = YappTypography.scaleT4Medium,
                    color = YappMainColor.textSecondary,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Spacer(
                    Modifier.width(1.dp).height(10.dp).background(YappMainColor.textSecondary),
                )
                YappText(
                    profile?.position.positionLabelRes()?.let { stringResource(it) } ?: emptyValue,
                    YappTypography.scaleT4Medium,
                    YappMainColor.textSecondary,
                )
            }
        }
    }
}

private fun MembershipStatus?.labelResource(): Int =
    when (this) {
        MembershipStatus.PLAYER -> DesignSystemR.string.my_profile_role_player
        MembershipStatus.OB -> DesignSystemR.string.my_profile_role_ob
        MembershipStatus.COMPLETED_MEMBER -> DesignSystemR.string.my_profile_role_completed
        MembershipStatus.DEFERRED -> DesignSystemR.string.my_profile_role_deferred
        MembershipStatus.STAFF -> DesignSystemR.string.my_profile_role_staff
        MembershipStatus.UNKNOWN, null -> DesignSystemR.string.my_empty_value
    }
