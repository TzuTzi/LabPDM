package com.example.labpdm.core

import org.json.JSONObject
import retrofit2.HttpException

// the server explains failures as { "error": "..." } or { "message": "..." }
fun Throwable.userMessage(): String {
    if (this is HttpException) {
        val body = runCatching { JSONObject(response()?.errorBody()?.string().orEmpty()) }.getOrNull()
        val text = body?.optString("error").orEmpty().ifEmpty { body?.optString("message").orEmpty() }
        if (text.isNotEmpty()) return text
    }
    return message ?: "Unexpected error"
}
