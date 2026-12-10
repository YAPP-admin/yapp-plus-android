package com.yapp.plus.feature.signup

import androidx.annotation.StringRes
import com.yapp.plus.domain.auth.model.RegistrationFieldError
import com.yapp.plus.core.designsystem.R as DesignSystemR

object SignUpErrorMapper {
    @StringRes
    fun toNameErrorMessageRes(reason: RegistrationFieldError.Reason): Int =
        when (reason) {
            RegistrationFieldError.Reason.Required -> DesignSystemR.string.auth_name_required
            RegistrationFieldError.Reason.TooLong -> DesignSystemR.string.auth_name_too_long
            else -> DesignSystemR.string.auth_name_invalid
        }

    @StringRes
    fun toPhoneNumberErrorMessageRes(reason: RegistrationFieldError.Reason): Int =
        when (reason) {
            RegistrationFieldError.Reason.Required -> DesignSystemR.string.auth_phone_required
            RegistrationFieldError.Reason.AlreadyExists -> DesignSystemR.string.auth_phone_already_exists
            else -> DesignSystemR.string.auth_phone_invalid
        }
}

@StringRes
fun RegistrationFieldError.Reason.toNameErrorMessageRes(): Int = SignUpErrorMapper.toNameErrorMessageRes(this)

@StringRes
fun RegistrationFieldError.Reason.toPhoneNumberErrorMessageRes(): Int =
    SignUpErrorMapper.toPhoneNumberErrorMessageRes(this)
