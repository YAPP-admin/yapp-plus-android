package com.yapp.plus.domain.afterparty.model

data class AfterpartyPage<T>(
    val items: List<T>,
    val nextCursor: String?,
)
