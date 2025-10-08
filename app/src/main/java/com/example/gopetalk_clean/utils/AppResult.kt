package com.example.gopetalk_clean.utils

sealed class AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>()
    data class Error(val cause: AppError) : AppResult<Nothing>()
}

sealed class AppError {
    object Network : AppError()
    object Unauthorized : AppError()
    data class Server(val code: Int, val body: String?) : AppError()
    data class Unknown(val t: Throwable) : AppError()
}
