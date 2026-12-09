package com.yapp.plus.feature.home.model

enum class HomeSubmissionStage {
    Idle,
    LoadingReport,
    RequestingLocationPermission,
    CheckingLocation,
    Submitting,
}
