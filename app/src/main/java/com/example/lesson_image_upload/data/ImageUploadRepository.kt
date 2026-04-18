package com.example.lesson_image_upload.data

import android.content.Context
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

class ImageUploadRepository(private val api: ImgBBApi = RetrofitClient.api) {
    suspend fun uploadImage(
        context: Context,
        uri: Uri,
        apiKey: String
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val bytes = readBytesFromUri(context, uri)
                ?: error("Не удалось прочитать файл по Uri: $uri")

            val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)

            val response = api.uploadImage(apiKey = apiKey, imageBase64 = base64)

            if (!response.success) {
                error("ImgBB вернул ошибку, status=${response.status}")
            }

            response.data?.displayUrl
                ?: response.data?.url
                ?: error("Пустой ответ от ImgBB")
        }
    }

    private fun readBytesFromUri(context: Context, uri: Uri): ByteArray? {
        return context.contentResolver.openInputStream(uri)?.use { input ->
            val buffer = ByteArrayOutputStream()
            input.copyTo(buffer)
            buffer.toByteArray()
        }
    }
}
