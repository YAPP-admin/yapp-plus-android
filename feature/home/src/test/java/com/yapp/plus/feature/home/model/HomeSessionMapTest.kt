package com.yapp.plus.feature.home.model

import com.yapp.plus.core.ui.model.AttendanceStatusUiModel
import com.yapp.plus.core.ui.model.CurrentWeekSessionUiModel
import com.yapp.plus.domain.session.model.SessionCoordinates
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeSessionMapTest {
    @Test
    fun requiresAddressAndValidCoordinatesAndEncodesTheSearchText() {
        val session =
            CurrentWeekSessionUiModel(
                "세션",
                "",
                "장소",
                AttendanceStatusUiModel.Available,
                roadAddress = " 서울 & 강남 ",
                coordinates = SessionCoordinates(37.5, 127.0),
            )
        assertTrue(requireNotNull(session.mapUrl()).contains("q=%EC%84%9C%EC%9A%B8+%26+%EA%B0%95%EB%82%A8"))
        assertNull(session.copy(roadAddress = " ").mapUrl())
        assertNull(session.copy(coordinates = null).mapUrl())
        assertNull(session.copy(coordinates = SessionCoordinates(91.0, 127.0)).mapUrl())
    }
}
