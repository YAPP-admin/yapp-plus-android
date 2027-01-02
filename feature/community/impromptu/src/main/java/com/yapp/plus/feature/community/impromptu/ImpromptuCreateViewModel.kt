package com.yapp.plus.feature.community.impromptu

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.domain.impromptu.model.ImpromptuDetail
import com.yapp.plus.domain.impromptu.model.ImpromptuEditFailure
import com.yapp.plus.domain.impromptu.model.ImpromptuEditMode
import com.yapp.plus.domain.impromptu.model.ImpromptuEditRules
import com.yapp.plus.domain.impromptu.model.ImpromptuFailure
import com.yapp.plus.domain.impromptu.model.ImpromptuUploadedPhoto
import com.yapp.plus.domain.impromptu.repository.ImpromptuEditRepository
import com.yapp.plus.domain.impromptu.repository.ImpromptuRepository
import com.yapp.plus.domain.result.YappResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.Duration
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
    private val clock: Clock = Clock.systemUTC(),
    private val editor: ImpromptuEditRepository? = null,
) : BaseViewModel<ImpromptuCreateRouteState, ImpromptuMessage>(
        ImpromptuCreateRouteState(
            form =
                savedState.restoreImpromptuForm().copy(
                    isEditMode = savedState.get<Long>(EDIT_ID) != null,
                    isEditable =
                        savedState.get<Long>(EDIT_ID) == null &&
                            savedState.get<Boolean>(CREATION_PENDING) != true &&
                            savedState.get<Long>(CREATED_ID) == null,
                ),
            createdId = savedState[CREATED_ID],
            isCreationUnconfirmed = savedState[CREATION_PENDING] ?: false,
            isEditLoading = savedState.get<Long>(EDIT_ID) != null && savedState.get<Long>(CREATED_ID) == null,
        ),
    ) {
    @Inject
    constructor(
        savedState: SavedStateHandle,
        repository: ImpromptuRepository,
        photoReader: ImpromptuPhotoReader,
        editor: ImpromptuEditRepository,
    ) : this(savedState, repository, photoReader, Clock.systemUTC(), editor)

    private val editId = savedState.get<Long>(EDIT_ID)
    private var original: ImpromptuDetail? = null
    private var localPhoto: ImpromptuLocalPhoto? = null
    private var uploadedPhoto: ImpromptuUploadedPhoto? = null

    init {
        if (editId != null && uiState.value.createdId == null) loadEdit() else onVisible()
        if (uiState.value.isCreationUnconfirmed) {
            viewModelScope.launch {
                sendEvent(
                    if (editId ==
                        null
                    ) {
                        ImpromptuMessage.CreationUnconfirmed
                    } else {
                        ImpromptuMessage.EditUnconfirmed
                    },
                )
            }
        }
    }

    fun retryEdit() {
        if (editId != null && !uiState.value.isEditLoading) loadEdit()
    }

    private fun loadEdit() {
        val id = requireNotNull(editId)
        updateState {
            it.copy(
                isEditLoading = true,
                editLoadError = null,
                form = it.form.copy(isEditable = false, canSubmit = false),
            )
        }
        viewModelScope.launch {
            val detail = repository.fetchDetail(id)
            coroutineContext.ensureActive()
            if (detail is YappResult.Failure) {
                failEditLoad(detail.reason.toCreateMessage())
                return@launch
            }
            val members = repository.fetchParticipants(id)
            coroutineContext.ensureActive()
            if (members is YappResult.Failure) {
                failEditLoad(members.reason.toCreateMessage())
                return@launch
            }
            val value = (detail as YappResult.Success).value
            if (!ImpromptuEditRules.isHost((members as YappResult.Success).value.participants)) {
                failEditLoad(ImpromptuMessage.Forbidden)
                return@launch
            }
            if (ImpromptuEditRules.mode(value, clock.instant()) == ImpromptuEditMode.Started) {
                failEditLoad(ImpromptuMessage.EditStarted)
                return@launch
            }
            val existingPhoto =
                value.card.thumbnailUrl ?: when (val image = repository.fetchThumbnailImage(id)) {
                    is YappResult.Success -> image.value.url
                    is YappResult.Failure -> null
                }
            coroutineContext.ensureActive()
            original = value
            val form =
                if (savedState.get<Boolean>(EDIT_INITIALIZED) == true) {
                    savedState.restoreImpromptuForm()
                } else {
                    ImpromptuCreateState(
                        title = value.card.title,
                        body = value.card.body,
                        openChatUrl = value.openChatUrl.orEmpty(),
                    ).withOriginalSchedule(value)
                }
            savedState[EDIT_INITIALIZED] = true
            updateState { it.copy(isEditLoading = false) }
            updateForm { form.copy(isEditMode = true, existingPhotoUrl = existingPhoto) }
        }
    }

    private fun failEditLoad(message: ImpromptuMessage) {
        original = null
        updateState {
            it.copy(
                isEditLoading = false,
                editLoadError = message,
                form = it.form.copy(isEditable = false, canSubmit = false),
            )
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
                        Event.Field.Capacity -> if (it.isScheduleEditable) it.copy(capacity = event.value) else it
                        Event.Field.OpenChat -> it.copy(openChatUrl = event.value)
                    }
                }
            is Event.Pick -> {
                if (uiState.value.picker != null) return
                if (event.target != Event.Picker.Photo && !uiState.value.form.isScheduleEditable) return
                if (event.target == Event.Picker.StartsTime && uiState.value.form.isTimeUndecided) return
                updateState { it.copy(picker = event.target) }
            }
            is Event.TimeUndecidedChanged -> {
                if (!uiState.value.form.isScheduleEditable) return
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
        if (uiState.value.picker != target ||
            !uiState.value.form.isEditable ||
            !uiState.value.form.isScheduleEditable
        ) {
            return
        }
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
        if (uiState.value.picker != target ||
            !uiState.value.form.isEditable ||
            !uiState.value.form.isScheduleEditable
        ) {
            return
        }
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
        if ((original == null && localPhoto == null) || !state.form.validForSubmission(clock.instant())) {
            updateForm { it }
            viewModelScope.launch { sendEvent(ImpromptuMessage.InvalidInput) }
            return
        }
        updateForm(isBusy = true) { it }
        viewModelScope.launch {
            val photo = if (localPhoto != null) uploadPhoto() ?: return@launch else null
            coroutineContext.ensureActive()
            if (!uiState.value.form.validForSubmission(clock.instant())) {
                finishFailure(ImpromptuMessage.InvalidInput)
                return@launch
            }
            if (photo != null && !photo.reservationExpiresAt.isAfter(clock.instant())) {
                uploadedPhoto = null
                finishFailure(ImpromptuMessage.InvalidPhoto)
                return@launch
            }
            savedState[CREATION_PENDING] = true
            val baseline = original
            if (baseline != null) {
                completeEdit(baseline, photo)
                return@launch
            }
            val result = repository.createImpromptu(uiState.value.form.toDraft(requireNotNull(photo)))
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

    private suspend fun completeEdit(
        baseline: ImpromptuDetail,
        photo: ImpromptuUploadedPhoto?,
    ) {
        val result = requireNotNull(editor).editImpromptu(baseline, uiState.value.form.toEditDraft(photo))
        coroutineContext.ensureActive()
        when (result) {
            is YappResult.Success -> {
                savedState[CREATED_ID] = baseline.card.id
                savedState[CREATION_PENDING] = false
                updateForm(isBusy = false, createdId = baseline.card.id) { it }
            }
            is YappResult.Failure -> {
                if (result.reason == ImpromptuEditFailure.Unconfirmed) {
                    updateForm(isBusy = false, isCreationUnconfirmed = true) { it }
                    sendEvent(ImpromptuMessage.EditUnconfirmed)
                    return
                }
                savedState[CREATION_PENDING] = false
                when (result.reason) {
                    ImpromptuEditFailure.Conflict,
                    ImpromptuEditFailure.Forbidden,
                    ImpromptuEditFailure.AuthenticationRequired,
                    ImpromptuEditFailure.NotFound,
                    -> {
                        localPhoto = null
                        uploadedPhoto = null
                        val message =
                            if (result.reason == ImpromptuEditFailure.Conflict) {
                                ImpromptuMessage.EditConflict
                            } else {
                                ImpromptuMessage.Forbidden
                            }
                        updateForm(isBusy = false) { it.copy(photoUri = null) }
                        savedState[EDIT_INITIALIZED] = false
                        failEditLoad(message)
                    }
                    ImpromptuEditFailure.InvalidPhoto -> {
                        uploadedPhoto = null
                        finishFailure(ImpromptuMessage.InvalidPhoto)
                    }
                    else -> finishFailure(ImpromptuMessage.InvalidInput)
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

    fun validationRefreshDelay(): Long {
        val now = clock.instant()
        val formDelay = uiState.value.form.validationRefreshDelay(now)
        val boundary = original?.let { ImpromptuEditRules.nextBoundary(it, now) } ?: return formDelay
        return minOf(formDelay, Duration.between(now, boundary).toMillis().coerceAtLeast(1L))
    }

    private fun ImpromptuCreateState.validForSubmission(now: java.time.Instant): Boolean =
        original?.let { hasValidEditFields(it, now) } ?: (editId == null && hasValidFields(now))

    private fun ImpromptuCreateState.withValidation(): ImpromptuCreateState {
        val now = clock.instant()
        val baseline = original
        val mode = baseline?.let { ImpromptuEditRules.mode(it, now) }
        val scheduleLocked = mode == ImpromptuEditMode.Closed
        val started = mode == ImpromptuEditMode.Started
        val form = if (scheduleLocked && baseline != null) withOriginalSchedule(baseline) else this
        val editable = form.isEditable && !started && (editId == null || baseline != null)
        val errors = form.validationErrors(now)
        return form.copy(
            isEditable = editable,
            isScheduleEditable = editable && !scheduleLocked,
            isStarted = started,
            errors = if (scheduleLocked) errors.copy(deadline = null) else errors,
            canSubmit = editable && (baseline != null || localPhoto != null) && form.validForSubmission(now),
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
        const val EDIT_ID = "id"
        private const val EDIT_INITIALIZED = "impromptuEditInitialized"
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
