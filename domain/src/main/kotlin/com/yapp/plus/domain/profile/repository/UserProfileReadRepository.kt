package com.yapp.plus.domain.profile.repository

import com.yapp.plus.domain.profile.model.UserProfile

fun interface UserProfileReadRepository {
    suspend fun fetchProfile(): UserProfile
}
