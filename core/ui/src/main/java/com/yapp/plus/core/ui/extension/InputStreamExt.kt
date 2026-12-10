package com.yapp.plus.core.ui.extension

import java.io.ByteArrayOutputStream
import java.io.InputStream

/** Returns null for an empty stream or when it exceeds [maxBytes]. Does not close the stream. */
fun InputStream.readNonEmptyBytesUpTo(maxBytes: Int): ByteArray? {
    require(maxBytes >= 0)
    val output = ByteArrayOutputStream()
    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
    while (true) {
        val count = read(buffer)
        if (count < 0) break
        if (count > maxBytes - output.size()) return null
        output.write(buffer, 0, count)
    }
    return output.toByteArray().takeIf(ByteArray::isNotEmpty)
}
