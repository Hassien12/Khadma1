package com.example.khadma.ui.theme.api

import android.content.Context
import android.util.Log
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Interceptor that adds the Authorization header with Bearer token to requests.
 * It also adds common headers like Accept and Content-Type.
 */
class AuthInterceptor(private val context: Context) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val sessionManager = SessionManager(context)
        val request = chain.request()
        val requestBuilder = request.newBuilder()

        // 1. Add common headers
        requestBuilder.addHeader("Accept", "application/json")
        if (request.header("Content-Type") == null) {
            requestBuilder.addHeader("Content-Type", "application/json")
        }

        // 2. Check if the path needs Authorization
        // Skip adding the token for Auth-related paths (Login, Register, Refresh, etc.)
        val isAuthPath = request.url.encodedPath.contains("Auth", ignoreCase = true)
        
        if (!isAuthPath) {
            val token = sessionManager.fetchAuthToken()
            if (!token.isNullOrEmpty()) {
                val tokenPreview = if (token.length > 10) token.substring(0, 10) + "..." else "short_token"
                Log.d("AuthInterceptor", "Adding Auth Header [$tokenPreview] for: ${request.url.encodedPath}")
                requestBuilder.header("Authorization", "Bearer $token")
            } else {
                Log.w("AuthInterceptor", "No token found for authorized request to: ${request.url.encodedPath}")
            }
        } else {
            Log.d("AuthInterceptor", "Skipping Auth Header for path: ${request.url.encodedPath}")
        }

        return chain.proceed(requestBuilder.build())
    }
}
