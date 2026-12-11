package com.yapp.plus.domain.appversion.model

data class MinimumBuildPolicy(
    val minimumBuildVersion: Long,
) {
    init {
        require(minimumBuildVersion >= 0)
    }

    fun requiresUpdate(installedBuildVersion: Long): Boolean = installedBuildVersion < minimumBuildVersion
}
