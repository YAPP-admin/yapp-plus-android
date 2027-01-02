package com.yapp.plus.feature.community.impromptu

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.yapp.plus.core.designsystem.components.main.YappDetailHeader
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.components.toast.YappToastData
import com.yapp.plus.core.designsystem.components.toast.YappToastHost
import com.yapp.plus.core.designsystem.components.toast.YappToastManager
import com.yapp.plus.core.designsystem.components.toast.YappToastVariant
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.core.ui.ObserveAsEvents
import com.yapp.plus.feature.community.impromptu.components.ImpromptuFeedback
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import com.yapp.plus.core.designsystem.R as DSR
import com.yapp.plus.core.designsystem.theme.YappSpacing as Spacing

@Composable
fun ImpromptuCreateRoute(
    onBack: () -> Unit,
    onCreated: () -> Unit,
) {
    val viewModel: ImpromptuCreateViewModel = hiltViewModel()
    ImpromptuCreateContent(viewModel, onBack = onBack, onCreated = onCreated)
}

@Composable
internal fun ImpromptuCreateContent(
    viewModel: ImpromptuCreateViewModel,
    onBack: () -> Unit,
    onCreated: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val resources = LocalResources.current
    val toast = remember { YappToastManager() }
    var handledCreation by remember(viewModel) { mutableStateOf<Long?>(null) }
    val openCreatedList = {
        val id = viewModel.uiState.value.createdId
        if (id != null &&
            id != handledCreation &&
            lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        ) {
            handledCreation = id
            onCreated()
        }
    }
    val photoPicker =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) {
            viewModel.selectPhoto(it?.toString())
        }
    LaunchedEffect(state.picker) {
        if (state.picker == ImpromptuCreateEvent.Picker.Photo) {
            viewModel.closePicker(ImpromptuCreateEvent.Picker.Photo)
            photoPicker.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
            )
        }
    }
    LaunchedEffect(state.createdId) {
        openCreatedList()
    }
    LaunchedEffect(viewModel, lifecycle, state.form.deadlineDate, state.form.deadlineTime, state.form.isEditable) {
        if (state.form.deadline == null || !state.form.isEditable) return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (isActive) {
                viewModel.onVisible()
                delay(viewModel.validationRefreshDelay())
            }
        }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.onVisible()
        openCreatedList()
    }
    ObserveAsEvents(viewModel.events) { event ->
        toast.show(YappToastData(resources.getString(event.resource), showIcon = false))
    }
    BackHandler(enabled = state.isBusy) {}
    Box(Modifier.fillMaxSize()) {
        if (state.isEditLoading || state.editLoadError != null) {
            Column(Modifier.fillMaxSize()) {
                YappDetailHeader(
                    title = stringResource(DSR.string.impromptu_edit_title),
                    backDescription = stringResource(DSR.string.gathering_back),
                    onBack = onBack,
                )
                val reason = state.editLoadError
                if (reason != null) {
                    YappText(
                        stringResource(reason.resource),
                        YappTypography.scaleT4Regular,
                        YappMainColor.textSecondary,
                        Modifier.padding(Spacing.x4),
                    )
                }
                if (state.isEditLoading ||
                    reason == ImpromptuMessage.RequestFailed ||
                    reason == ImpromptuMessage.EditConflict
                ) {
                    ImpromptuFeedback(isLoading = state.isEditLoading, onRetry = viewModel::retryEdit)
                }
            }
        } else {
            ImpromptuCreateScreen(state.form, onEvent = {
                if (it == ImpromptuCreateEvent.Back) {
                    if (!viewModel.uiState.value.isBusy) onBack()
                } else {
                    viewModel.onEvent(it)
                }
            })
        }
        YappToastHost(
            toastManager = toast,
            bottomPadding = Spacing.x16 + Spacing.x6,
            variant = YappToastVariant.Snackbar,
            actionText = stringResource(DSR.string.community_confirm),
        )
    }
    state.picker?.takeUnless { it == ImpromptuCreateEvent.Picker.Photo }?.let {
        ImpromptuDateTimePicker(
            target = it,
            state = state.form,
            onDate = { date -> viewModel.selectDate(it, date) },
            onTime = { time -> viewModel.selectTime(it, time) },
            onDismiss = { viewModel.closePicker(it) },
        )
    }
}
