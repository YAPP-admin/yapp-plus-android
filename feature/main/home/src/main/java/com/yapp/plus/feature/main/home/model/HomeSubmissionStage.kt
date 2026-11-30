package com.yapp.plus.feature.main.home.model

enum class HomeSubmissionStage {
    Idle,
    LoadingReport,
    RequestingLocationPermission,
    CheckingLocation,
    Submitting,
}
