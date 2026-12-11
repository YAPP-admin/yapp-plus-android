package com.yapp.plus.domain.appversion.repository

import com.yapp.plus.domain.appversion.model.MinimumBuildPolicy

interface AppVersionRepository {
    suspend fun fetchMinimumBuildPolicy(): MinimumBuildPolicy
}
