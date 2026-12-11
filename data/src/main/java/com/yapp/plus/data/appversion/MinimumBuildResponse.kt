package com.yapp.plus.data.appversion

import kotlinx.serialization.Serializable

@Serializable
internal data class MinimumBuildResponse(
    val platform: String,
    val minimumBuildVersion: Long,
) {
    fun toMinimumBuildVersion(): Long {
        require(platform == "android")
        require(minimumBuildVersion >= 0)
        return minimumBuildVersion
    }
}
