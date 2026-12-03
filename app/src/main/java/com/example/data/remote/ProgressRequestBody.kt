package com.example.data.remote

import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody
import okio.BufferedSink
import java.io.File
import java.io.FileInputStream

class ProgressRequestBody(
    private val file: File,
    private val contentTypeString: String,
    private val onProgress: (bytesWritten: Long, totalBytes: Long) -> Unit,
) : RequestBody() {

    override fun contentType(): MediaType = contentTypeString.toMediaType()

    override fun contentLength(): Long = file.length()

    override fun writeTo(sink: BufferedSink) {
        val total = file.length().coerceAtLeast(1L)
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        var uploaded = 0L
        onProgress(0L, total)
        FileInputStream(file).use { input ->
            var read = input.read(buffer)
            while (read != -1) {
                sink.write(buffer, 0, read)
                uploaded += read
                onProgress(uploaded, total)
                read = input.read(buffer)
            }
        }
    }
}
