package com.yapp.plus.feature.setting

internal enum class SettingsSessionState {
    Idle,
    LoggingOut,
    Withdrawing,
    LogoutFailed,
    WithdrawalFailed,
    SignedOut,
}
