package com.yapp.plus.feature.splash

import com.yapp.plus.domain.appversion.model.MinimumBuildPolicy
import com.yapp.plus.domain.appversion.repository.AppVersionRepository

internal class FakeAppVersionRepository(
    private val fetch: suspend () -> MinimumBuildPolicy = { MinimumBuildPolicy(0) },
) : AppVersionRepository {
    override suspend fun fetchMinimumBuildPolicy(): MinimumBuildPolicy = fetch()
}
