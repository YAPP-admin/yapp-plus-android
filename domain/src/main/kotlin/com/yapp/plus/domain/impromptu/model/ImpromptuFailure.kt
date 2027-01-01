package com.yapp.plus.domain.impromptu.model

enum class ImpromptuFailure {
    InvalidRequest,
    InvalidPhoto,
    AuthenticationRequired,
    Forbidden,
    NotFound,
    UploadFailed,
    CreationUnconfirmed,
    Unavailable,
}
