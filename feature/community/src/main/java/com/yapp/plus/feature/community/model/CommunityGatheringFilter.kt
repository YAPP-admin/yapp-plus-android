package com.yapp.plus.feature.community.model

import androidx.annotation.StringRes
import com.yapp.plus.core.designsystem.R

internal enum class CommunityGatheringFilter(
    @StringRes val label: Int,
) {
    All(R.string.community_all),
    SmallGroup(R.string.community_small_groups),
    Meetup(R.string.community_meetups),
}
