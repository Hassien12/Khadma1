package com.example.khadma.ui.theme.api

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import org.json.JSONObject

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("khadma_prefs", Context.MODE_PRIVATE)

    companion object {
        const val USER_TOKEN = "auth_token"
        const val REFRESH_TOKEN = "refresh_token"
        const val USER_ID = "user_id"
        const val USER_NAME = "user_name"
        const val FIRST_NAME = "first_name"
        const val LAST_NAME = "last_name"
        const val USER_EMAIL = "user_email"
        const val IS_LOGGED_IN = "is_logged_in"
        const val SELECTED_ROLE = "selected_role"
        const val FCM_TOKEN = "fcm_token"
        const val BASE_URL_KEY = "base_url"
        const val DARK_MODE = "dark_mode"
    }

    fun isDarkMode(): Boolean = prefs.getBoolean(DARK_MODE, false)
    
    fun setDarkMode(isDark: Boolean) {
        prefs.edit().putBoolean(DARK_MODE, isDark).apply()
    }

    fun saveBaseUrl(url: String) {
        prefs.edit().putString(BASE_URL_KEY, url).apply()
    }

    fun getBaseUrl(): String? = prefs.getString(BASE_URL_KEY, null)

    fun saveFCMToken(token: String) {
        prefs.edit().putString(FCM_TOKEN, token).apply()
    }

    fun getFCMToken(): String? = prefs.getString(FCM_TOKEN, null)

    fun saveAuthToken(token: String) {
        val editor = prefs.edit()
        editor.putString(USER_TOKEN, token)
        editor.putBoolean(IS_LOGGED_IN, true)
        editor.apply()
    }

    fun saveRefreshToken(token: String) {
        prefs.edit().putString(REFRESH_TOKEN, token).apply()
    }

    fun fetchRefreshToken(): String? = prefs.getString(REFRESH_TOKEN, null)

    fun saveEmail(email: String) {
        prefs.edit().putString(USER_EMAIL, email).apply()
    }

    fun getEmail(): String? = prefs.getString(USER_EMAIL, null)

    fun fetchAuthToken(): String? {
        return prefs.getString(USER_TOKEN, null)
    }

    @Volatile
    private var cachedUserId: String? = null

    fun saveUserId(userId: String) {
        prefs.edit().putString(USER_ID, userId).apply()
        cachedUserId = userId
        android.util.Log.d("SessionManager", "UserId saved: $userId")
    }

    fun getUserId(token: String? = null): String? {
        if (!cachedUserId.isNullOrEmpty()) return cachedUserId

        val storedId = prefs.getString(USER_ID, null)
        if (!storedId.isNullOrEmpty() && storedId != "null" && storedId != "current_user") {
            cachedUserId = storedId
            android.util.Log.d("SessionManager", "getUserId: returning stored ID: $storedId")
            return storedId
        }
        
        // Fallback: extract from token if available
        val extractedId = getUserIdFromToken(token ?: fetchAuthToken())
        android.util.Log.d("SessionManager", "getUserId: extracted from token: $extractedId")
        
        if (!extractedId.isNullOrEmpty() && extractedId != "null") {
            saveUserId(extractedId)
            cachedUserId = extractedId
            return extractedId
        }
        
        return null
    }

    private fun getUserIdFromToken(token: String?): String? {
        if (token.isNullOrEmpty()) return null
        return try {
            val parts = token.split(".")
            if (parts.size < 2) {
                android.util.Log.e("SessionManager", "JWT Decode Error: Invalid token format (parts: ${parts.size})")
                return null
            }
            
            // Add padding if necessary for Base64 decoding
            var payloadStr = parts[1]
            val paddingNeeded = (4 - (payloadStr.length % 4)) % 4
            for (i in 1..paddingNeeded) { payloadStr += "=" }
            
            val payload = String(Base64.decode(payloadStr, Base64.URL_SAFE))
            val json = JSONObject(payload)
            
            android.util.Log.d("SessionManager", "Token Payload: $payload")

            // Priority list of keys for User ID
            val keysToCheck = listOf(
                "nameid", 
                "http://schemas.xmlsoap.org/ws/2005/05/identity/claims/nameidentifier",
                "unique_name", 
                "sub", 
                "id", 
                "Id", 
                "userId", 
                "UserId", 
                "uid", 
                "UID",
                "http://schemas.microsoft.com/ws/2008/06/identity/claims/primarysid",
                "email",
                "Email"
            )
            
            for (key in keysToCheck) {
                val value = json.optString(key)
                if (value.isNotEmpty() && value != "null") {
                    android.util.Log.d("SessionManager", "Found ID in token: $value ($key)")
                    return value
                }
            }
            android.util.Log.w("SessionManager", "No known ID key found in token payload")
            null
        } catch (e: Exception) {
            android.util.Log.e("SessionManager", "JWT Decode Error: ${e.message}", e)
            null
        }
    }

    fun getUserName(token: String? = null): String? {
        val storedName = prefs.getString(USER_NAME, null)
        if (!storedName.isNullOrEmpty()) return storedName
        
        return getUserNameFromToken(token ?: fetchAuthToken())
    }

    private fun getUserNameFromToken(token: String?): String? {
        if (token.isNullOrEmpty()) return null
        return try {
            val parts = token.split(".")
            if (parts.size < 2) return null
            
            var payloadStr = parts[1]
            while (payloadStr.length % 4 != 0) { payloadStr += "=" }
            
            val payload = String(Base64.decode(payloadStr, Base64.URL_SAFE))
            val json = JSONObject(payload)
            
            val keysToCheck = listOf("UserName", "username", "name", "unique_name")
            for (key in keysToCheck) {
                val value = json.optString(key)
                if (value.isNotEmpty()) return value
            }
            null
        } catch (e: Exception) { null }
    }

    fun saveUserName(userName: String) {
        prefs.edit().putString(USER_NAME, userName).apply()
    }

    fun saveFirstAndLastName(firstName: String, lastName: String) {
        prefs.edit().putString(FIRST_NAME, firstName).putString(LAST_NAME, lastName).apply()
    }

    fun getFirstName(): String? = prefs.getString(FIRST_NAME, null)
    fun getLastName(): String? = prefs.getString(LAST_NAME, null)

    fun getUserName(): String? = prefs.getString(USER_NAME, null)

    fun logout() {
        prefs.edit().clear().apply()
    }

    fun isLoggedIn(): Boolean = prefs.getBoolean(IS_LOGGED_IN, false)
    
    fun saveSelectedRole(role: String) {
        prefs.edit().putString(SELECTED_ROLE, role).apply()
    }

    fun getSelectedRole(): String? = prefs.getString(SELECTED_ROLE, "home")
}
