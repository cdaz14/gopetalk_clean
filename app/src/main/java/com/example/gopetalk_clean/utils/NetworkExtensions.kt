package com.example.gopetalk_clean.utils

import okhttp3.ResponseBody
import retrofit2.Response
import java.io.IOException

fun ResponseBody?.asStringOrNull(): String? = try { this?.string() } catch (_: Exception) { null }

/** Mapea retrofit Response<T> -> AppResult<T> con errores comunes. */
fun <T> Response<T>.toAppResult(): AppResult<T> {
    return if (isSuccessful) {
        val body = body()
        if (body != null) AppResult.Success(body)
        else AppResult.Error(AppError.Server(code(), errorBody().asStringOrNull()))
    } else {
        when (code()) {
            401 -> AppResult.Error(AppError.Unauthorized)
            else -> AppResult.Error(AppError.Server(code(), errorBody().asStringOrNull()))
        }
    }
}

/** Mapea Throwable -> AppError */
fun Throwable.toAppError(): AppError = when (this) {
    is IOException -> AppError.Network
    else -> AppError.Unknown(this)
}
