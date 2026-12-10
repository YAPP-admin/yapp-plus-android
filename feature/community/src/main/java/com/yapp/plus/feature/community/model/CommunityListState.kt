package com.yapp.plus.feature.community.model

import com.yapp.plus.domain.afterparty.model.AfterpartyFilter
import com.yapp.plus.domain.afterparty.model.AfterpartySummary

internal data class CommunityListState(
    val filter: AfterpartyFilter = AfterpartyFilter.ALL,
    val items: List<AfterpartySummary> = emptyList(),
    val nextCursor: String? = null,
    val loading: LoadingIndicator? = LoadingIndicator.List,
    val hasError: Boolean = false,
    val seenCursors: Set<String> = emptySet(),
)
