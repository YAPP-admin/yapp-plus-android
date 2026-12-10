package com.yapp.plus.data.profile

import com.yapp.plus.core.network.invokeRequestOrThrow
import com.yapp.plus.domain.profile.model.UserProfile
import com.yapp.plus.domain.profile.repository.UserProfileReadRepository

class UserProfileReadRepositoryImpl(
    private val source: UserProfileDataSource,
) : UserProfileReadRepository {
    override suspend fun fetchProfile(): UserProfile = invokeRequestOrThrow { source.fetchProfile().toDomain() }
}
