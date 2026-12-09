package com.yapp.plus.feature.community.model

import androidx.annotation.StringRes
import com.yapp.plus.core.designsystem.R

internal enum class CommunityTab(
    @StringRes val label: Int,
) {
    Afterparties(R.string.community_afterparties),
    Gatherings(R.string.community_gatherings),
}
