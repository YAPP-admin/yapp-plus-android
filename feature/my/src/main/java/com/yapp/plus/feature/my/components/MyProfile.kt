package com.yapp.plus.feature.my.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.components.chip.YappChip
import com.yapp.plus.core.designsystem.components.chip.YappChipColor
import com.yapp.plus.core.designsystem.components.chip.YappChipSize
import com.yapp.plus.core.designsystem.components.chip.YappChipStyle
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.modifier.shimmerEffect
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
    onRetry: (() -> Unit)? = null,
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
    val isLoading = state is MyProfileUiState.Loading
    Column {
        MyProfile(profile = profile, isLoading = isLoading)
        if (!showRequestState) return@Column
        when (state) {
            is MyProfileUiState.Loading -> Unit
            is MyProfileUiState.Error ->
                MyRequestState(
                    message = stringResource(DesignSystemR.string.my_profile_error),
                    onRetry = onRetry,
                )
            MyProfileUiState.Unavailable, is MyProfileUiState.Content -> Unit
        }
    }
}

@Composable
internal fun MyProfile(
    profile: MyProfileUiModel?,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
) {
    val emptyValue = stringResource(DesignSystemR.string.my_empty_value)
    val generation = profile?.generation?.let { stringResource(DesignSystemR.string.my_profile_generation, it) }
    val teamName = profile?.teamName
    val affiliation =
        if (generation != null && teamName != null) {
            stringResource(DesignSystemR.string.my_profile_generation_team, generation, teamName)
        } else {
            generation
        }
    Row(
        modifier = modifier.padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isLoading && profile?.position == null && profile?.name == null) {
            Box(
                modifier =
                    Modifier
                        .size(66.dp)
                        .clip(CircleShape)
                        .shimmerEffect(),
            )
        } else {
            Image(
                painter = painterResource(profile?.position.profileAvatarRes() ?: R.drawable.graphic_user_profile),
                contentDescription = null,
                modifier = Modifier.size(66.dp),
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isLoading && profile?.name == null) {
                    Box(
                        modifier =
                            Modifier
                                .width(100.dp)
                                .height(24.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .shimmerEffect(),
                    )
                } else {
                    YappText(
                        text = profile?.name ?: emptyValue,
                        style = YappTypography.scaleT7Bold,
                        color = YappMainColor.textPrimary,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                }
                if (isLoading && profile?.role == null) {
                    Box(
                        modifier =
                            Modifier
                                .width(52.dp)
                                .height(20.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .shimmerEffect(),
                    )
                } else {
                    YappChip(
                        text = stringResource(profile?.role.labelResource()),
                        color = YappChipColor.Brand,
                        size = YappChipSize.Profile,
                        style = YappChipStyle.Fill,
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isLoading && affiliation == null) {
                    Box(
                        modifier =
                            Modifier
                                .width(110.dp)
                                .height(16.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .shimmerEffect(),
                    )
                } else {
                    YappText(
                        text = affiliation ?: emptyValue,
                        style = YappTypography.scaleT4Medium,
                        color = YappMainColor.textSecondary,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                }
                Spacer(
                    Modifier.width(1.dp).height(10.dp).background(YappMainColor.textSecondary),
                )
                if (isLoading && profile?.position == null) {
                    Box(
                        modifier =
                            Modifier
                                .width(50.dp)
                                .height(16.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .shimmerEffect(),
                    )
                } else {
                    YappText(
                        profile?.position.positionLabelRes()?.let { stringResource(it) } ?: emptyValue,
                        YappTypography.scaleT4Medium,
                        YappMainColor.textSecondary,
                    )
                }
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
