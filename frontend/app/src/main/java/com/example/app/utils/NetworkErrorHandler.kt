package com.example.app.utils

import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

object NetworkErrorHandler {
    
    fun getErrorMessage(throwable: Throwable): String {
        return when (throwable) {
            is UnknownHostException -> {
                "No internet connection. Please check your network settings."
            }
            is SocketTimeoutException -> {
                "Connection timeout. Please check your internet connection and try again."
            }
            is IOException -> {
                "Network error occurred. Please try again."
            }
            is HttpException -> {
                when (throwable.code()) {
                    400 -> "Bad request. Please check your input."
                    401 -> "Unauthorized. Please check your credentials."
                    403 -> "Access forbidden."
                    404 -> "Resource not found."
                    500 -> "Server error. Please try again later."
                    502, 503, 504 -> "Server is temporarily unavailable. Please try again later."
                    else -> "HTTP error ${throwable.code()}: ${throwable.message()}"
                }
            }
            else -> {
                throwable.message ?: "An unexpected error occurred. Please try again."
            }
        }
    }
    
    fun isNetworkError(throwable: Throwable): Boolean {
        return when (throwable) {
            is UnknownHostException,
            is SocketTimeoutException,
            is IOException -> true
            is HttpException -> throwable.code() in 500..599
            else -> false
        }
    }
    
    fun shouldRetry(throwable: Throwable): Boolean {
        return when (throwable) {
            is SocketTimeoutException,
            is IOException -> true
            is HttpException -> throwable.code() in listOf(408, 429, 500, 502, 503, 504)
            else -> false
        }
    }
}