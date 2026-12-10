package com.yapp.plus.data.notification

import com.yapp.plus.core.network.invokeRequestOrThrow
import com.yapp.plus.domain.notification.repository.NotificationDeviceRepository

private const val MAX_REGISTRATION_TOKEN_BYTES = 4_096
private val installationIdPattern = Regex("[A-Za-z0-9_-]{1,128}")

class NotificationDeviceRepositoryImpl(
    private val source: NotificationDeviceDataSource,
) : NotificationDeviceRepository {
    override suspend fun register(
        installationId: String,
        registrationToken: String,
    ) {
        requireValidInstallationId(installationId)
        require(registrationToken.encodeToByteArray().size in 1..MAX_REGISTRATION_TOKEN_BYTES)
        require(registrationToken.none { it.isWhitespace() || it.isISOControl() })
        invokeRequestOrThrow { source.register(installationId, registrationToken) }
    }

    override suspend fun unregister(installationId: String) {
        requireValidInstallationId(installationId)
        invokeRequestOrThrow { source.unregister(installationId) }
    }

    private fun requireValidInstallationId(value: String) {
        require(value.matches(installationIdPattern))
    }
}
