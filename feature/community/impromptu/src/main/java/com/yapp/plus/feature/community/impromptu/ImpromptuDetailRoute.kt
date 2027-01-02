package com.yapp.plus.feature.community.impromptu

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.currentStateAsState
import com.yapp.plus.core.designsystem.components.toast.YappToastData
import com.yapp.plus.core.designsystem.components.toast.YappToastHost
import com.yapp.plus.core.designsystem.components.toast.YappToastManager
import com.yapp.plus.core.designsystem.components.toast.YappToastVariant
import com.yapp.plus.core.ui.ObserveAsEvents
import com.yapp.plus.feature.community.impromptu.components.ImpromptuParticipationDialog
import java.time.Instant
import com.yapp.plus.core.designsystem.R as DSR
import com.yapp.plus.core.designsystem.theme.YappSpacing as Spacing

@Composable
fun ImpromptuDetailRoute(
    onBack: () -> Unit,
    onEdit: (() -> Unit)? = null,
    editRequest: Long = 0L,
) {
    val viewModel: ImpromptuDetailViewModel = hiltViewModel()
    ImpromptuDetailContent(viewModel, onBack, onEdit, editRequest)
}

@Composable
internal fun ImpromptuDetailContent(
    viewModel: ImpromptuDetailViewModel,
    onBack: () -> Unit,
    onEdit: (() -> Unit)? = null,
    editRequest: Long = 0L,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val toast = remember { YappToastManager() }
    var handledEdit by rememberSaveable { mutableStateOf(0L) }
    val uriHandler = LocalUriHandler.current
    val resources = LocalResources.current
    val photo = state.coverUrl
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onVisible() }
    LaunchedEffect(editRequest, lifecycleState) {
        if (editRequest > handledEdit && lifecycleState == Lifecycle.State.RESUMED) {
            withFrameNanos { }
            handledEdit = editRequest
            toast.show(YappToastData(resources.getString(DSR.string.impromptu_edited), showIcon = false))
        }
    }
    ObserveAsEvents(viewModel.events) { event ->
        toast.show(YappToastData(resources.getString(event.resource), showIcon = false))
    }
    Box(Modifier.fillMaxSize()) {
        ImpromptuDetailScreen(
            state =
                state.screen.let { screen ->
                    if (screen is ImpromptuDetailState.Content &&
                        onEdit == null
                    ) {
                        screen.copy(canManage = false)
                    } else {
                        screen
                    }
                },
            onBack = onBack,
            onManage = {
                if (viewModel.uiState.value.canEdit(Instant.now())) onEdit?.invoke()
            },
            onAction = viewModel::requestAction,
            onOpenChat = { url ->
                runCatching { uriHandler.openUri(url) }.onFailure {
                    toast.tryShow(
                        YappToastData(
                            resources.getString(ImpromptuMessage.ChatFailed.resource),
                            showIcon = false,
                        ),
                    )
                }
            },
            onDetailRetry = viewModel::fetchDetail,
            onMembersRetry = viewModel::fetchMembers,
            onPhotoError = { viewModel.photoFailed(photo) },
        )
        YappToastHost(
            toastManager = toast,
            bottomPadding =
                if ((state.screen as? ImpromptuDetailState.Content)?.action == null) {
                    Spacing.x4
                } else {
                    Spacing.x16 + Spacing.x6
                },
            variant = YappToastVariant.Snackbar,
            actionText = stringResource(DSR.string.community_confirm),
        )
    }
    state.pendingAction?.let {
        ImpromptuParticipationDialog(
            action = it,
            onConfirm = viewModel::confirmAction,
            onDismiss = viewModel::dismissAction,
        )
    }
}
