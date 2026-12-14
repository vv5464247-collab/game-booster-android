package com.gamebooster.domain.model

sealed interface Result<out T> {
    data class Success<out T>(val data: T) : Result<T>
    data class Error(val exception: Throwable, val message: String? = null) : Result<Nothing>
    object Loading : Result<Nothing>
}

extension <T> Result<T> {
    fun onSuccess(action: (T) -> Unit): Result<T> {
        if (this is Result.Success) action(data)
        return this
    }

    fun onError(action: (Throwable) -> Unit): Result<T> {
        if (this is Result.Error) action(exception)
        return this
    }

    fun <R> map(transform: (T) -> R): Result<R> = when (this) {
        is Result.Success -> Result.Success(transform(data))
        is Result.Error -> this
        is Result.Loading -> Result.Loading
    }

    val isSuccess: Boolean get() = this is Result.Success
    val isError: Boolean get() = this is Result.Error
    val isLoading: Boolean get() = this is Result.Loading
}