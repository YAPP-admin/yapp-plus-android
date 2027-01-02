package com.yapp.plus.feature.community.impromptu

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.domain.impromptu.model.ImpromptuFailure
import com.yapp.plus.domain.impromptu.model.ImpromptuUploadedPhoto
import com.yapp.plus.domain.impromptu.repository.ImpromptuRepository
import com.yapp.plus.domain.result.YappResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject
import kotlin.coroutines.coroutineContext
import com.yapp.plus.feature.community.impromptu.ImpromptuCreateEvent as Event

@HiltViewModel
internal class ImpromptuCreateViewModel(
    private val savedState: SavedStateHandle,
    private val repository: ImpromptuRepository,
    private val photoReader: ImpromptuPhotoReader,
    private val clock: Clock,
) : BaseViewModel<ImpromptuCreateRouteState, ImpromptuMessage>(
        ImpromptuCreateRouteState(
            form =
                savedState.restoreImpromptuForm().copy(
                    isEditable =
                        savedState.get<Boolean>(CREATION_PENDING) != true &&
                            savedState.get<Long>(CREATED_ID) == null,
                ),
            createdId = savedState[CREATED_ID],
            isCreationUnconfirmed = savedState[CREATION_PENDING] ?: false,
        ),
    ) {
    @Inject
    constructor(
        savedState: SavedStateHandle,
        repository: ImpromptuRepository,
        photoReader: ImpromptuPhotoReader,
    ) : this(savedState, repository, photoReader, Clock.systemUTC())

    private var localPhoto: ImpromptuLocalPhoto? = null
    private var uploadedPhoto: ImpromptuUploadedPhoto? = null

    init {
        onVisible()
        if (uiState.value.isCreationUnconfirmed) {
            viewModelScope.launch { sendEvent(ImpromptuMessage.CreationUnconfirmed) }
        }
    }

    fun onEvent(event: Event) {
        when (event) {
            Event.Submit -> submit()
            is Event.PhotoFailed -> {
                if (uiState.value.form.photoUri == event.uri && uiState.value.form.isEditable) {
                    localPhoto = null
                    uploadedPhoto = null
                    updateForm { it.copy(photoUri = null) }
                    viewModelScope.launch { sendEvent(ImpromptuMessage.PhotoFailed) }
                }
            }
            Event.Back -> Unit
            else -> if (uiState.value.form.isEditable) edit(event)
        }
    }

    private fun edit(event: Event) {
        when (event) {
            is Event.TextChanged ->
                updateForm {
                    when (event.field) {
                        Event.Field.Title -> it.copy(title = event.value)
                        Event.Field.Body -> it.copy(body = event.value)
                        Event.Field.Capacity -> it.copy(capacity = event.value)
                        Event.Field.OpenChat -> it.copy(openChatUrl = event.value)
                    }
                }
            is Event.Pick -> {
                if (uiState.value.picker != null) return
                if (event.target == Event.Picker.StartsTime && uiState.value.form.isTimeUndecided) return
                updateState { it.copy(picker = event.target) }
            }
            is Event.TimeUndecidedChanged -> {
                updateForm { it.copy(isTimeUndecided = event.isUndecided) }
                if (event.isUndecided) closePicker(Event.Picker.StartsTime)
            }
            Event.RemovePhoto -> {
                localPhoto = null
                uploadedPhoto = null
                updateForm { it.copy(photoUri = null) }
            }
            else -> Unit
        }
    }

    fun closePicker(target: Event.Picker? = null) {
        if (target != null && uiState.value.picker != target) return
        updateState { it.copy(picker = null) }
    }

    fun selectDate(
        target: Event.Picker,
        date: LocalDate,
    ) {
        if (target !in setOf(Event.Picker.StartsDate, Event.Picker.DeadlineDate)) return
        if (uiState.value.picker != target || !uiState.value.form.isEditable) return
        updateForm {
            if (target == Event.Picker.StartsDate) {
                it.copy(startsDate = date)
            } else {
                it.copy(deadlineDate = date)
            }
        }
        closePicker(target)
    }

    fun selectTime(
        target: Event.Picker,
        time: LocalTime,
    ) {
        if (target !in setOf(Event.Picker.StartsTime, Event.Picker.DeadlineTime)) return
        if (uiState.value.picker != target || !uiState.value.form.isEditable) return
        if (target == Event.Picker.StartsTime && uiState.value.form.isTimeUndecided) return
        updateForm {
            if (target == Event.Picker.StartsTime) {
                it.copy(startsTime = time)
            } else {
                it.copy(deadlineTime = time)
            }
        }
        closePicker(target)
    }

    fun selectPhoto(uri: String?) {
        val picker = uiState.value.picker
        if (picker != null && picker != Event.Picker.Photo) return
        closePicker(Event.Picker.Photo)
        if (uri == null || !uiState.value.form.isEditable) return
        localPhoto = null
        uploadedPhoto = null
        updateForm(isBusy = true) { it.copy(photoUri = null) }
        viewModelScope.launch {
            val result = photoReader.read(uri)
            coroutineContext.ensureActive()
            when (result) {
                is YappResult.Success -> {
                    localPhoto = result.value
                    updateForm { it.copy(photoUri = uri) }
                }
                is YappResult.Failure -> sendEvent(ImpromptuMessage.InvalidPhoto)
            }
            updateForm(isBusy = false) { it }
        }
    }

    private fun submit() {
        val state = uiState.value
        if (!state.form.isEditable || state.picker != null) return
        if (localPhoto == null || !state.form.hasValidFields(clock.instant())) {
            updateForm { it }
            viewModelScope.launch { sendEvent(ImpromptuMessage.InvalidInput) }
            return
        }
        updateForm(isBusy = true) { it }
        viewModelScope.launch {
            val photo = uploadPhoto() ?: return@launch
            coroutineContext.ensureActive()
            if (!uiState.value.form.hasValidFields(clock.instant())) {
                finishFailure(ImpromptuMessage.InvalidInput)
                return@launch
            }
            if (!photo.reservationExpiresAt.isAfter(clock.instant())) {
                uploadedPhoto = null
                finishFailure(ImpromptuMessage.InvalidPhoto)
                return@launch
            }
            savedState[CREATION_PENDING] = true
            val result = repository.createImpromptu(uiState.value.form.toDraft(photo))
            coroutineContext.ensureActive()
            when (result) {
                is YappResult.Success -> {
                    savedState[CREATED_ID] = result.value
                    savedState[CREATION_PENDING] = false
                    updateForm(isBusy = false, createdId = result.value) { it }
                }
                is YappResult.Failure -> {
                    when (result.reason) {
                        ImpromptuFailure.CreationUnconfirmed,
                        ImpromptuFailure.Unavailable,
                        -> {
                            updateForm(isBusy = false, isCreationUnconfirmed = true) { it }
                            sendEvent(ImpromptuMessage.CreationUnconfirmed)
                        }
                        else -> {
                            savedState[CREATION_PENDING] = false
                            if (result.reason == ImpromptuFailure.InvalidPhoto) uploadedPhoto = null
                            finishFailure(result.reason.toCreateMessage())
                        }
                    }
                }
            }
        }
    }

    private suspend fun uploadPhoto(): ImpromptuUploadedPhoto? {
        uploadedPhoto?.takeIf { it.reservationExpiresAt.isAfter(clock.instant()) }?.let { return it }
        uploadedPhoto = null
        val photo = requireNotNull(localPhoto)
        val result = repository.uploadThumbnail(photo.contentType, photo.bytes)
        coroutineContext.ensureActive()
        return when (result) {
            is YappResult.Success -> result.value.also { uploadedPhoto = it }
            is YappResult.Failure -> {
                finishFailure(result.reason.toCreateMessage())
                null
            }
        }
    }

    private suspend fun finishFailure(message: ImpromptuMessage) {
        updateForm(isBusy = false) { it }
        sendEvent(message)
    }

    fun onVisible() {
        val state = uiState.value
        val form = state.form.withValidation()
        if (form != state.form) updateState { it.copy(form = form) }
    }

    fun validationRefreshDelay(): Long = uiState.value.form.validationRefreshDelay(clock.instant())

    private fun ImpromptuCreateState.withValidation(): ImpromptuCreateState {
        val now = clock.instant()
        return copy(
            errors = validationErrors(now),
            canSubmit = isEditable && localPhoto != null && hasValidFields(now),
        )
    }

    private fun updateForm(
        isBusy: Boolean = uiState.value.isBusy,
        createdId: Long? = uiState.value.createdId,
        isCreationUnconfirmed: Boolean = uiState.value.isCreationUnconfirmed,
        transform: (ImpromptuCreateState) -> ImpromptuCreateState,
    ) {
        val form = transform(uiState.value.form)
        savedState.saveImpromptuForm(form)
        val editable = !isBusy && createdId == null && !isCreationUnconfirmed
        updateState {
            it.copy(
                isBusy = isBusy,
                createdId = createdId,
                isCreationUnconfirmed = isCreationUnconfirmed,
                form =
                    form.copy(isEditable = editable).withValidation(),
            )
        }
    }

    internal companion object {
        const val CREATION_PENDING = "impromptuCreationPending"
        const val CREATED_ID = "impromptuCreatedId"
    }
}

private fun ImpromptuFailure.toCreateMessage(): ImpromptuMessage =
    when (this) {
        ImpromptuFailure.InvalidPhoto -> ImpromptuMessage.InvalidPhoto
        ImpromptuFailure.InvalidRequest -> ImpromptuMessage.InvalidInput
        ImpromptuFailure.AuthenticationRequired,
        ImpromptuFailure.Forbidden,
        -> ImpromptuMessage.Forbidden
        else -> ImpromptuMessage.RequestFailed
    }
