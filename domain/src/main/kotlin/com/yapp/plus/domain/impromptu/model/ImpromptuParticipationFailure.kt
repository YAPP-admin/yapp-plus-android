package com.yapp.plus.domain.impromptu.model

enum class ImpromptuParticipationFailure {
    InvalidRequest,
    AuthenticationRequired,
    Forbidden,
    NotFound,
    AlreadyParticipating,
    RecruitmentClosed,
    HostCannotCancel,
    CancellationConflict,
    Unavailable,
}
