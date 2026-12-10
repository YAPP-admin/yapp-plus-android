package com.yapp.plus.feature.home.notification

import androidx.lifecycle.viewModelScope
import com.yapp.plus.core.ui.BaseViewModel
import com.yapp.plus.core.ui.formatter.AppDateFormatter
import com.yapp.plus.domain.notification.model.Notification
import com.yapp.plus.domain.notification.repository.NotificationRepository
import com.yapp.plus.feature.home.notification.model.HomeNotificationUiModel
import com.yapp.plus.feature.home.notification.model.HomeNotificationsUiState
import com.yapp.plus.feature.home.notification.model.HomeNotificationsUiState.Content
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class HomeNotificationsViewModel
    @Inject
    constructor(
        private val repository: NotificationRepository,
    ) : BaseViewModel<HomeNotificationsUiState, Nothing>(HomeNotificationsUiState.Loading) {
        private val consumedCursors = mutableSetOf<String>()
        private var request: Job? = null

        init {
            refresh()
        }

        fun refresh() {
            if (request?.isActive == true) return
            val previous = uiState.value as? Content
            updateState {
                previous?.copy(isRefreshing = true, hasRefreshError = false)
                    ?: HomeNotificationsUiState.Loading
            }
            request =
                viewModelScope.launch {
                    try {
                        val page = repository.fetchNotifications()
                        consumedCursors.clear()
                        updateState { Content(page.items.toUniqueUiItems(), page.nextCursor) }
                    } catch (exception: CancellationException) {
                        throw exception
                    } catch (_: Exception) {
                        updateState {
                            previous?.copy(hasRefreshError = true) ?: HomeNotificationsUiState.Error
                        }
                    }
                }
        }

        fun loadMore() {
            if (request?.isActive == true) return
            val previous = uiState.value as? Content ?: return
            val cursor = previous.nextCursor ?: return
            updateState { previous.copy(isLoadingMore = true, hasLoadMoreError = false) }
            request =
                viewModelScope.launch {
                    try {
                        val page = repository.fetchNotifications(cursor)
                        check(page.nextCursor != cursor && page.nextCursor !in consumedCursors)
                        consumedCursors.add(cursor)
                        val items = (previous.items + page.items.toUniqueUiItems()).distinctBy { it.id }
                        updateState {
                            previous.copy(
                                items = items,
                                nextCursor = page.nextCursor,
                                hasLoadMoreError = false,
                            )
                        }
                    } catch (exception: CancellationException) {
                        throw exception
                    } catch (_: Exception) {
                        updateState { previous.copy(hasLoadMoreError = true) }
                    }
                }
        }
    }

private fun List<Notification>.toUniqueUiItems(): List<HomeNotificationUiModel> =
    distinctBy { it.id }.map {
        HomeNotificationUiModel(
            id = it.id,
            message = it.content,
            dateLabel = it.sentDate.format(AppDateFormatter.monthDay),
            postId = it.postId,
            sessionId = it.sessionId,
            settlement = it.settlement,
            opensHome = it.opensHome,
        )
    }
