package com.yapp.plus.feature.signup.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.yapp.plus.core.designsystem.R as DesignSystemR

enum class AuthStatus(
    @param:StringRes val titleResource: Int,
    @param:StringRes val descriptionResource: Int,
    @param:DrawableRes val graphicResource: Int,
) {
    Pending(
        titleResource = DesignSystemR.string.auth_pending_title,
        descriptionResource = DesignSystemR.string.auth_pending_description,
        graphicResource = DesignSystemR.drawable.graphic_auth_pending,
    ),
    Complete(
        titleResource = DesignSystemR.string.auth_complete_title,
        descriptionResource = DesignSystemR.string.auth_complete_description,
        graphicResource = DesignSystemR.drawable.graphic_auth_complete,
    ),
    Problem(
        titleResource = DesignSystemR.string.auth_problem_title,
        descriptionResource = DesignSystemR.string.auth_problem_description,
        graphicResource = DesignSystemR.drawable.graphic_auth_problem,
    ),
}
