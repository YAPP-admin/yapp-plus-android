package com.yapp.plus.data.profile

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

private const val USER_PROFILE_PATH = "users/me"

class UserProfileRemoteDataSource(
    private val client: HttpClient,
) : UserProfileDataSource {
    override suspend fun fetchProfile(): UserProfileData =
        client
            .get(USER_PROFILE_PATH)
            .body<UserProfileResponse>()
            .toData()
}
