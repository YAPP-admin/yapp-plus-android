package com.yapp.plus.domain.auth.repository

fun interface UserProfileRepository {
    suspend fun fetchName(): String?
}
