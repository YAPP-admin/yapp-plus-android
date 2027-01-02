package com.yapp.plus.feature.community.impromptu

import android.content.ContentValues
import android.graphics.Bitmap
import android.net.Uri
import android.provider.MediaStore
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import com.yapp.plus.domain.impromptu.model.ImpromptuCreationRules
import com.yapp.plus.domain.impromptu.model.ImpromptuFailure
import com.yapp.plus.domain.media.PhotoMimeType
import com.yapp.plus.domain.result.YappResult
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayOutputStream
import java.util.UUID

@RunWith(AndroidJUnit4::class)
@SdkSuppress(minSdkVersion = 29)
class AndroidImpromptuPhotoReaderTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val ownedPhotos = mutableListOf<Uri>()

    @After fun cleanOwnedPhotos() {
        ownedPhotos.forEach { context.contentResolver.delete(it, null, null) }
    }

    @Test fun acceptsJpegAndPngAndRejectsUnsupportedEmptyOversizedAndMissingPhotos() =
        runBlocking {
            val reader = AndroidImpromptuPhotoReader(context)
            for (type in listOf(PhotoMimeType.JPEG, PhotoMimeType.PNG)) {
                val bytes =
                    ByteArrayOutputStream().use { output ->
                        val format =
                            if (type ==
                                PhotoMimeType.JPEG
                            ) {
                                Bitmap.CompressFormat.JPEG
                            } else {
                                Bitmap.CompressFormat.PNG
                            }
                        val bitmap = Bitmap.createBitmap(2, 2, Bitmap.Config.ARGB_8888)
                        bitmap.compress(format, 100, output)
                        bitmap.recycle()
                        output.toByteArray()
                    }
                val selected = writePhoto(type, bytes)
                val result = reader.read(selected.toString()) as YappResult.Success
                assertEquals(type, result.value.contentType)
                assertArrayEquals(bytes, result.value.bytes)
            }
            val invalid =
                listOf(
                    writePhoto("image/webp", byteArrayOf(1)),
                    writePhoto(PhotoMimeType.PNG, byteArrayOf(1)),
                    writePhoto(PhotoMimeType.PNG, byteArrayOf()),
                    writePhoto(
                        PhotoMimeType.PNG,
                        ByteArray(
                            ImpromptuCreationRules.MAX_PHOTO_BYTES + 1,
                        ),
                    ),
                    Uri.parse("content://media/external/images/media/0"),
                )
            for (selected in invalid) {
                assertEquals(
                    YappResult.Failure(ImpromptuFailure.InvalidPhoto),
                    reader.read(selected.toString()),
                )
            }
        }

    private fun writePhoto(
        mimeType: String,
        bytes: ByteArray,
    ): Uri {
        val values =
            ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "yapp-test-${UUID.randomUUID()}")
                put(MediaStore.Images.Media.MIME_TYPE, mimeType)
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/YappTests")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        val resolver = context.contentResolver
        val uri =
            requireNotNull(resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values))
        ownedPhotos += uri
        requireNotNull(resolver.openOutputStream(uri)).use { it.write(bytes) }
        values.clear()
        values.put(MediaStore.Images.Media.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
        return uri
    }
}
