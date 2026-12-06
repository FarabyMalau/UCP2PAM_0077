package com.example.ternakku.data.repository

sealed class NetworkResult<out T> {
    data class Success<T>(val data: T) : NetworkResult<T>()
    data class Error(val message: String, val isUnauthorized: Boolean = false) : NetworkResult<Nothing>()
    object Loading : NetworkResult<Nothing>()
}
