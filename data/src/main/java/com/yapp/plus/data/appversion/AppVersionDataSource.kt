package com.yapp.plus.data.appversion

interface AppVersionDataSource {
    suspend fun fetchMinimumBuildVersion(): Long
}
