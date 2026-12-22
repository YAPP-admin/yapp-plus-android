package com.yapp.plus.feature.community.gathering

import com.yapp.plus.domain.gathering.model.GatheringComment
import com.yapp.plus.domain.gathering.model.GatheringFailure
import com.yapp.plus.domain.gathering.model.GatheringPost

data class GatheringPostState(
    val post: GatheringPost? = null,
    val isLoading: Boolean = false,
    val failure: GatheringFailure? = null,
    val comments: GatheringPageState<GatheringComment> = GatheringPageState(),
    val userId: Long? = null,
    val canWrite: Boolean = false,
    val isChangingLike: Boolean = false,
    val isDeleting: Boolean = false,
    val isDeleted: Boolean = false,
    val actionFailure: GatheringFailure? = null,
    val imageFailure: Boolean = false,
    val imageReloads: Int = 0,
) {
    val canDelete: Boolean get() = userId != null && post?.authorId == userId && canWrite && !isDeleted
}
