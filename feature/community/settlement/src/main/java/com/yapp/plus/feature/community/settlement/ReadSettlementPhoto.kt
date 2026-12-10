package com.yapp.plus.feature.community.settlement

import android.content.ContentResolver
import android.graphics.BitmapFactory
import android.net.Uri
import com.yapp.plus.core.ui.extension.readNonEmptyBytesUpTo
import com.yapp.plus.domain.media.PhotoMimeType
import com.yapp.plus.domain.settlement.model.SettlementDraft
import com.yapp.plus.feature.community.settlement.model.SettlementPhotoInput
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

internal suspend fun readSettlementPhoto(
    resolver: ContentResolver,
    uri: Uri,
): SettlementPhotoInput? =
    withContext(Dispatchers.IO) {
        val bytes =
            try {
                resolver.openInputStream(uri)?.use { it.readNonEmptyBytesUpTo(SettlementDraft.MAX_PHOTO_BYTES) }
            } catch (_: IOException) {
                null
            } catch (_: SecurityException) {
                null
            } ?: return@withContext null
        val metadata = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, metadata)
        val type = metadata.outMimeType ?: return@withContext null
        if (type !in photoTypes || metadata.outWidth <= 0 || metadata.outHeight <= 0) return@withContext null
        SettlementPhotoInput(bytes, type)
    }

private val photoTypes = setOf(PhotoMimeType.JPEG, PhotoMimeType.PNG)
