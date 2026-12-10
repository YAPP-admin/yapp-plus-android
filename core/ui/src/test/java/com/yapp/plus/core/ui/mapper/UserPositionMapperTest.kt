package com.yapp.plus.core.ui.mapper

import com.yapp.plus.core.designsystem.R
import com.yapp.plus.domain.profile.model.UserPosition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UserPositionMapperTest {
    @Test
    fun designUsesTheDesignerResources() {
        assertEquals(R.drawable.graphic_profile_avatar_designer, UserPosition.DESIGN.profileAvatarRes())
        assertEquals(R.string.profile_position_designer, UserPosition.DESIGN.positionLabelRes())
    }

    @Test
    fun mobilePositionsShareAnAvatarButKeepDistinctLabels() {
        assertEquals(R.drawable.graphic_profile_avatar_mobile, UserPosition.MOBILE.profileAvatarRes())
        assertEquals(R.drawable.graphic_profile_avatar_mobile, UserPosition.ANDROID.profileAvatarRes())
        assertEquals(R.drawable.graphic_profile_avatar_mobile, UserPosition.IOS.profileAvatarRes())
        assertEquals(R.string.profile_position_mobile, UserPosition.MOBILE.positionLabelRes())
        assertEquals(R.string.profile_position_android, UserPosition.ANDROID.positionLabelRes())
        assertEquals(R.string.profile_position_ios, UserPosition.IOS.positionLabelRes())
    }

    @Test
    fun leavesFallbacksToTheScreenWhenThePositionIsUnknownOrMissing() {
        val missing: UserPosition? = null

        assertNull(missing.profileAvatarRes())
        assertNull(missing.positionLabelRes())
        assertNull(UserPosition.UNKNOWN.profileAvatarRes())
        assertNull(UserPosition.UNKNOWN.positionLabelRes())
        assertEquals(R.drawable.graphic_profile_avatar_server, UserPosition.SERVER.profileAvatarRes())
    }
}
