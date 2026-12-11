package com.yapp.plus.data.appversion

import com.yapp.plus.core.network.invokeRequestOrThrow
import com.yapp.plus.domain.appversion.model.MinimumBuildPolicy
import com.yapp.plus.domain.appversion.repository.AppVersionRepository

class AppVersionRepositoryImpl(
    private val source: AppVersionDataSource,
) : AppVersionRepository {
    override suspend fun fetchMinimumBuildPolicy(): MinimumBuildPolicy =
        invokeRequestOrThrow { MinimumBuildPolicy(source.fetchMinimumBuildVersion()) }
}
