package com.example.khadma.util.network

import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import org.json.JSONObject

object ErrorHandler {

    fun parseError(e: Throwable): String {
        return when (e) {
            is SocketTimeoutException -> "The server is taking too long to respond. Please try again."
            is IOException -> {
                if (e.message?.contains("unexpected end of stream", ignoreCase = true) == true) {
                    "Connection closed by server unexpectedly. Check if the server is running on HTTPS."
                } else {
                    "Network error: ${e.localizedMessage ?: "Please check your connection."}"
                }
            }
            is HttpException -> {
                val errorBody = e.response()?.errorBody()?.string()
                if (!errorBody.isNullOrBlank()) {
                    try {
                        val jsonObject = JSONObject(errorBody)
                        if (jsonObject.has("errors")) {
                            val errors = jsonObject.getJSONObject("errors")
                            val firstKey = errors.keys().next()
                            val firstErrorArray = errors.getJSONArray(firstKey)
                            return firstErrorArray.getString(0)
                        } else if (jsonObject.has("message")) {
                            return jsonObject.getString("message")
                        } else if (jsonObject.has("title")) {
                            return jsonObject.getString("title")
                        }
                    } catch (ex: Exception) {
                        // Fallback
                    }
                }
                when (e.code()) {
                    401 -> "Invalid email or password, or account not confirmed."
                    403 -> "You don't have permission to perform this action."
                    404 -> "Requested resource not found on server."
                    429 -> "Too many requests. Please slow down."
                    in 500..599 -> "Server error. We're working on fixing it."
                    else -> "Something went wrong (Error: ${e.code()})"
                }
            }
            else -> "An unexpected error occurred: ${e.localizedMessage}"
        }
    }
}
