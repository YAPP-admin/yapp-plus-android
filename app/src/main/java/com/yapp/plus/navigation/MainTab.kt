package com.yapp.plus.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.yapp.plus.R
import com.yapp.plus.core.designsystem.R as DesignSystemR

internal enum class MainTab(
    @param:StringRes val labelResource: Int,
    @param:DrawableRes val iconResource: Int,
) {
    Home(DesignSystemR.string.attendance_tab_home, DesignSystemR.drawable.ic_navigation_house),
    Schedule(DesignSystemR.string.attendance_tab_schedule, DesignSystemR.drawable.ic_navigation_calendar),
    Board(DesignSystemR.string.attendance_tab_board, DesignSystemR.drawable.ic_navigation_presentation),
    Community(DesignSystemR.string.attendance_tab_community, R.drawable.ic_navigation_community),
    My(DesignSystemR.string.attendance_tab_my, DesignSystemR.drawable.ic_navigation_user),
}
