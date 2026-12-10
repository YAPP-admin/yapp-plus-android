package com.yapp.plus.feature.my.model

import com.yapp.plus.domain.profile.model.MembershipStatus
import com.yapp.plus.domain.profile.model.UserPosition
import com.yapp.plus.domain.profile.model.UserProfile

data class MyProfileUiModel(
    val name: String,
    val role: MembershipStatus? = null,
    val generation: Int? = null,
    val position: UserPosition? = null,
    val teamName: String? = null,
) {
    internal companion object {
        fun from(profile: UserProfile): MyProfileUiModel =
            MyProfileUiModel(
                name = profile.name,
                role = profile.membership?.status,
                generation = profile.membership?.generationNumber,
                position = profile.membership?.position,
                teamName = profile.membership?.teamName,
            )
    }
}
