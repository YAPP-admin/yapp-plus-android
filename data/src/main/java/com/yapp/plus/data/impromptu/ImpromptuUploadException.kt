package com.yapp.plus.data.impromptu

internal class ImpromptuUploadException(
    cause: Exception,
) : Exception("Photo upload failed", cause)
