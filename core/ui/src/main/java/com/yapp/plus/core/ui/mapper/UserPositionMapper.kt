package com.yapp.plus.core.ui.mapper

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.domain.profile.model.UserPosition

@DrawableRes
fun UserPosition?.profileAvatarRes(): Int? =
    when (this) {
        UserPosition.PM -> R.drawable.graphic_profile_avatar_pm
        UserPosition.DESIGN -> R.drawable.graphic_profile_avatar_designer
        UserPosition.WEB -> R.drawable.graphic_profile_avatar_web
        UserPosition.MOBILE,
        UserPosition.ANDROID,
        UserPosition.IOS,
        -> R.drawable.graphic_profile_avatar_mobile
        UserPosition.SERVER -> R.drawable.graphic_profile_avatar_server
        UserPosition.AI_NATIVE -> R.drawable.graphic_profile_avatar_ai
        UserPosition.UNKNOWN, null -> null
    }

@StringRes
fun UserPosition?.positionLabelRes(): Int? =
    when (this) {
        UserPosition.PM -> R.string.profile_position_pm
        UserPosition.DESIGN -> R.string.profile_position_designer
        UserPosition.WEB -> R.string.profile_position_web
        UserPosition.MOBILE -> R.string.profile_position_mobile
        UserPosition.ANDROID -> R.string.profile_position_android
        UserPosition.IOS -> R.string.profile_position_ios
        UserPosition.SERVER -> R.string.profile_position_server
        UserPosition.AI_NATIVE -> R.string.profile_position_ai_native
        UserPosition.UNKNOWN, null -> null
    }
