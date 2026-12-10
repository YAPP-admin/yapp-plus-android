package com.yapp.plus.feature.home.model

import com.yapp.plus.core.ui.model.CurrentWeekSessionUiModel
import java.net.URLEncoder

private const val KAKAO_MAP_SEARCH_URL = "https://m.map.kakao.com/scheme/search"

internal fun CurrentWeekSessionUiModel.mapUrl(): String? {
    val address = roadAddress?.trim()?.takeIf(String::isNotEmpty) ?: return null
    val point = coordinates?.takeIf { it.isValid } ?: return null
    val query = URLEncoder.encode(address, Charsets.UTF_8.name())
    return "$KAKAO_MAP_SEARCH_URL?q=$query&p=${point.latitude},${point.longitude}"
}
