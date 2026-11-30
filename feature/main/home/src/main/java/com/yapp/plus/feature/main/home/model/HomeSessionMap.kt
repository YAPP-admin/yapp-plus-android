package com.yapp.plus.feature.main.home.model

import com.yapp.plus.core.ui.model.CurrentWeekSessionUiModel
import java.net.URLEncoder

internal fun CurrentWeekSessionUiModel.mapUrl(): String? {
    val address = roadAddress?.trim()?.takeIf(String::isNotEmpty) ?: return null
    val point = coordinates?.takeIf { it.isValid } ?: return null
    val query = URLEncoder.encode(address, "UTF-8")
    return "https://m.map.kakao.com/scheme/search?q=$query&p=${point.latitude},${point.longitude}"
}
