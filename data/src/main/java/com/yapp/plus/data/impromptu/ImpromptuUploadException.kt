package com.yapp.plus.data.impromptu

private const val UPLOAD_FAILURE_MESSAGE = "Photo upload failed"

internal class ImpromptuUploadException(
    cause: Exception,
) : Exception(UPLOAD_FAILURE_MESSAGE, cause)
