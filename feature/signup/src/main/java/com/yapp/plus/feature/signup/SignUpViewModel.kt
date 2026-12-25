package com.yapp.plus.feature.signup

import androidx.lifecycle.SavedStateHandle
import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.domain.auth.model.AuthFailure
import com.yapp.plus.domain.auth.model.AuthResult
import com.yapp.plus.domain.auth.model.RegistrationFieldError
import com.yapp.plus.domain.auth.repository.AuthRepository
import com.yapp.plus.domain.signup.model.Name
import com.yapp.plus.domain.signup.model.PhoneNumber
import com.yapp.plus.feature.signup.model.SignUpStep
import com.yapp.plus.feature.signup.model.SignUpUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

@HiltViewModel
class SignUpViewModel
    @Inject
    constructor(
        private val savedStateHandle: SavedStateHandle,
        private val authRepository: AuthRepository,
    ) : BaseViewModel<SignUpUiState, Nothing>(restoreState(savedStateHandle)) {
        fun updateName(value: String) {
            if (uiState.value.isSubmitting || uiState.value.name == value) return
            savedStateHandle[NAME_KEY] = value
            updateState { it.copy(name = value, nameError = null, failure = null) }
        }

        fun updatePhoneNumber(value: String) {
            val state = uiState.value
            if (state.isSubmitting || state.phoneNumber == value) return
            savedStateHandle[PHONE_NUMBER_KEY] = value
            savedStateHandle[CAN_SUBMIT_FROM_NAME_KEY] = false
            updateState {
                it.copy(
                    phoneNumber = value,
                    phoneNumberError = null,
                    canSubmitFromName = false,
                    failure = null,
                )
            }
        }

        fun goToNextStep() {
            val state = uiState.value
            if (state.step != SignUpStep.Name || state.isSubmitting) return
            if (state.canSubmitFromName) return
            if (!Name(state.name).isProvided || state.nameError != null) return
            setStep(SignUpStep.Phone)
        }

        suspend fun submit(registrationToken: String?) {
            val state = uiState.value
            val token = registrationToken?.takeIf(String::isNotBlank) ?: return
            val phoneNumber = PhoneNumber(state.phoneNumber).toE164OrNull() ?: return
            val isSubmissionStep =
                state.step == SignUpStep.Phone ||
                    (state.step == SignUpStep.Name && state.canSubmitFromName)
            if (!isSubmissionStep || state.isSubmitting || !Name(state.name).isProvided) return
            if (state.nameError != null || state.phoneNumberError != null) return

            updateState { it.copy(isSubmitting = true, failure = null) }
            val result =
                try {
                    authRepository.register(
                        registrationToken = token,
                        name = Name(state.name.trim()),
                        phoneNumber = PhoneNumber(phoneNumber),
                    )
                } catch (exception: CancellationException) {
                    updateState { it.copy(isSubmitting = false) }
                    throw exception
                } catch (exception: Exception) {
                    AuthResult.Failed(AuthFailure.Unavailable)
                }

            applyResult(result)
        }

        fun dismissFailure() {
            updateState { it.copy(failure = null) }
        }

        fun goBack() {
            val state = uiState.value
            if (state.step == SignUpStep.Phone && !state.isSubmitting) setStep(SignUpStep.Name)
        }

        fun clearSignUpInputs() {
            savedStateHandle.remove<String>(NAME_KEY)
            savedStateHandle.remove<String>(PHONE_NUMBER_KEY)
            savedStateHandle.remove<String>(STEP_KEY)
            savedStateHandle.remove<Boolean>(CAN_SUBMIT_FROM_NAME_KEY)
            updateState { SignUpUiState() }
        }

        private fun applyResult(result: AuthResult) {
            when (result) {
                AuthResult.SignedIn -> {
                    savedStateHandle[STEP_KEY] = SignUpStep.Complete.name
                    savedStateHandle[CAN_SUBMIT_FROM_NAME_KEY] = false
                    updateState {
                        it.copy(
                            step = SignUpStep.Complete,
                            isSubmitting = false,
                            canSubmitFromName = false,
                        )
                    }
                }

                is AuthResult.ReviewRequired -> {
                    updateState {
                        SignUpUiState(reviewAccess = result.access)
                    }
                    savedStateHandle.remove<String>(NAME_KEY)
                    savedStateHandle.remove<String>(PHONE_NUMBER_KEY)
                    savedStateHandle.remove<String>(STEP_KEY)
                    savedStateHandle.remove<Boolean>(CAN_SUBMIT_FROM_NAME_KEY)
                }

                is AuthResult.SignupRequired ->
                    applyFailure(AuthResult.Failed(AuthFailure.AuthenticationRejected))

                is AuthResult.Failed -> applyFailure(result)
            }
        }

        private fun applyFailure(result: AuthResult.Failed) {
            val nameError =
                result.fieldErrors
                    .filterIsInstance<RegistrationFieldError.Name>()
                    .firstOrNull()
                    ?.reason
            val phoneNumberError =
                result.fieldErrors
                    .filterIsInstance<RegistrationFieldError.PhoneNumber>()
                    .firstOrNull()
                    ?.reason
            if (nameError == null && phoneNumberError == null) {
                updateState { it.copy(isSubmitting = false, failure = result.reason) }
                return
            }

            val step = if (nameError != null) SignUpStep.Name else SignUpStep.Phone
            val canSubmitFromName = nameError != null && phoneNumberError == null
            savedStateHandle[STEP_KEY] = step.name
            savedStateHandle[CAN_SUBMIT_FROM_NAME_KEY] = canSubmitFromName
            updateState {
                it.copy(
                    step = step,
                    isSubmitting = false,
                    failure = null,
                    nameError = nameError,
                    phoneNumberError = phoneNumberError,
                    canSubmitFromName = canSubmitFromName,
                )
            }
        }

        private fun setStep(step: SignUpStep) {
            savedStateHandle[STEP_KEY] = step.name
            updateState { it.copy(step = step) }
        }

        companion object {
            const val NAME_KEY = "signUpName"
            const val PHONE_NUMBER_KEY = "signUpPhoneNumber"
            const val STEP_KEY = "signUpStep"
            const val CAN_SUBMIT_FROM_NAME_KEY = "signUpCanSubmitFromName"

            private const val LEGACY_NAME_KEY = "authDemoName"
            private const val LEGACY_PHONE_NUMBER_KEY = "authDemoPhoneNumber"

            private fun restoreStep(savedStateHandle: SavedStateHandle): SignUpStep =
                when (savedStateHandle.get<String>(STEP_KEY)) {
                    SignUpStep.Phone.name, SignUpStep.Complete.name -> SignUpStep.Phone
                    else -> SignUpStep.Name
                }

            private fun restoreState(savedStateHandle: SavedStateHandle): SignUpUiState {
                val name = restoreInput(savedStateHandle, NAME_KEY, LEGACY_NAME_KEY)
                val phoneNumber = restoreInput(savedStateHandle, PHONE_NUMBER_KEY, LEGACY_PHONE_NUMBER_KEY)
                return SignUpUiState(
                    name = name,
                    phoneNumber = phoneNumber,
                    step = restoreStep(savedStateHandle),
                    canSubmitFromName =
                        savedStateHandle.get<Boolean>(CAN_SUBMIT_FROM_NAME_KEY) == true &&
                            PhoneNumber(phoneNumber).toE164OrNull() != null,
                )
            }

            private fun restoreInput(
                savedStateHandle: SavedStateHandle,
                key: String,
                legacyKey: String,
            ): String {
                val value = savedStateHandle.get<String>(key) ?: savedStateHandle.get<String>(legacyKey)
                savedStateHandle.remove<String>(legacyKey)
                if (value != null) savedStateHandle[key] = value
                return value.orEmpty()
            }
        }
    }
