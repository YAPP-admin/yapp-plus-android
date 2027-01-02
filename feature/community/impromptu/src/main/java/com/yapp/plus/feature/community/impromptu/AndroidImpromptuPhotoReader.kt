package com.yapp.plus.feature.community.impromptu

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.net.toUri
import com.yapp.plus.domain.impromptu.model.ImpromptuCreationRules
import com.yapp.plus.domain.impromptu.model.ImpromptuFailure
import com.yapp.plus.domain.media.PhotoMimeType
import com.yapp.plus.domain.result.YappResult
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import javax.inject.Inject
import kotlin.coroutines.coroutineContext

internal class AndroidImpromptuPhotoReader
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) : ImpromptuPhotoReader {
        override suspend fun read(uri: String): YappResult<ImpromptuLocalPhoto, ImpromptuFailure> =
            withContext(Dispatchers.IO) {
                try {
                    val source = uri.toUri()
                    val type = context.contentResolver.getType(source)
                    require(type == PhotoMimeType.JPEG || type == PhotoMimeType.PNG)
                    val bytes = readBytes(source)
                    require(
                        bytes.isNotEmpty() && bytes.size <= ImpromptuCreationRules.MAX_PHOTO_BYTES,
                    )
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
                    require(bounds.outWidth > 0 && bounds.outHeight > 0 && bounds.outMimeType == type)
                    YappResult.Success(ImpromptuLocalPhoto(type, bytes))
                } catch (exception: CancellationException) {
                    throw exception
                } catch (_: Exception) {
                    YappResult.Failure(ImpromptuFailure.InvalidPhoto)
                }
            }

        private suspend fun readBytes(uri: Uri): ByteArray {
            val limit = ImpromptuCreationRules.MAX_PHOTO_BYTES + 1
            return requireNotNull(context.contentResolver.openInputStream(uri)).use { input ->
                val output = ByteArrayOutputStream()
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                while (output.size() < limit) {
                    coroutineContext.ensureActive()
                    val read = input.read(buffer, 0, minOf(buffer.size, limit - output.size()))
                    if (read < 0) break
                    output.write(buffer, 0, read)
                }
                output.toByteArray()
            }
        }
    }
