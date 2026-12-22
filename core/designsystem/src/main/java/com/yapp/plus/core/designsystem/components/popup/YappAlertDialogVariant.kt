package com.yapp.plus.core.designsystem.components.popup

enum class YappAlertDialogVariant(
    internal val isCompact: Boolean,
) {
    Default(isCompact = false),
    Compact(isCompact = true),
    CompactCritical(isCompact = true),
    CompactConfirmation(isCompact = true),
    CompactCriticalConfirmation(isCompact = true),
    AuthError(isCompact = true),
    ;

    internal val isConfirmation: Boolean
        get() = this == CompactConfirmation || this == CompactCriticalConfirmation

    internal val isCritical: Boolean
        get() = this == CompactCritical || this == CompactCriticalConfirmation
}
