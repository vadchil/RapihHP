package com.rapihhp.app.core.result

enum class AppError {
    PermissionDenied,
    PermissionRevoked,
    FileNotFound,
    StorageUnavailable,
    UnsupportedOperation,
    UserCancelled,
    RootUnavailable,
    RootDenied,
    SecurityViolation,
    DatabaseError,
    Unknown,
}

sealed interface AppResult<out T> {
    data class Success<T>(val value: T) : AppResult<T>
    data class Failure(
        val error: AppError,
        val cause: Throwable? = null,
    ) : AppResult<Nothing>
}
