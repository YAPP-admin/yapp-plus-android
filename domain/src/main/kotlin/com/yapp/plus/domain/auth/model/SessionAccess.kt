package com.yapp.plus.domain.auth.model

enum class SessionAccess {
    SignedOut,
    Approved,
    Pending,
    Rejected,
    Unavailable,
    ;

    val requiresReview: Boolean
        get() = this == Pending || this == Rejected || this == Unavailable
}
