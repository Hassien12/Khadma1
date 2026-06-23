package com.example.khadma.ui.theme.api

import android.content.Context
import android.os.Build
import okhttp3.Authenticator
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

object RetrofitClient {
    private const val EMULATOR_URL = "https://10.0.2.2:7210/"
    private const val PHYSICAL_DEVICE_URL = "https://192.168.1.6:7210/"

    @Volatile
    private var CURRENT_BASE_URL = EMULATOR_URL
    
    private fun isEmulator(): Boolean {
        return (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic"))
                || Build.FINGERPRINT.contains("generic")
                || Build.FINGERPRINT.contains("vbox")
                || Build.FINGERPRINT.contains("emulator")
                || Build.MODEL.contains("google_sdk")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("Android SDK built for x86")
                || Build.MANUFACTURER.contains("Genymotion")
                || Build.PRODUCT.contains("sdk_google")
                || Build.PRODUCT.contains("google_sdk")
                || Build.PRODUCT.contains("sdk")
                || Build.PRODUCT.contains("sdk_x86")
                || Build.PRODUCT.contains("vbox86p")
                || Build.PRODUCT.contains("emulator")
                || Build.PRODUCT.contains("simulator")
    }

    val BASE_URL: String
        get() = CURRENT_BASE_URL

    init {
        val emulator = isEmulator()
        android.util.Log.d("RetrofitClient", "Device check: isEmulator=$emulator, Fingerprint=${Build.FINGERPRINT}, Model=${Build.MODEL}")
        CURRENT_BASE_URL = if (emulator) EMULATOR_URL else PHYSICAL_DEVICE_URL
    }

    @Synchronized
    fun updateBaseUrl(newUrl: String) {
        val formattedUrl = if (newUrl.endsWith("/")) newUrl else "$newUrl/"
        if (CURRENT_BASE_URL != formattedUrl) {
            CURRENT_BASE_URL = formattedUrl
            sharedRetrofit = null // Reset retrofit to use new URL
        }
    }
    
    @Volatile
    private var _authToken: String? = null
    var authToken: String? 
        get() = _authToken
        set(value) { _authToken = value }

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    @Volatile
    private var sharedRetrofit: Retrofit? = null
    private var appContext: Context? = null

    // Cache SSL context and trust manager to avoid repeated heavy initialization
    private val unsafeSslSocketFactory by lazy {
        val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
            override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
            override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
            override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
        })
        val sslContext = SSLContext.getInstance("SSL")
        sslContext.init(null, trustAllCerts, SecureRandom())
        Pair(sslContext.socketFactory, trustAllCerts[0] as X509TrustManager)
    }

    private class TokenAuthenticator(val context: Context) : Authenticator {
        override fun authenticate(route: Route?, response: Response): Request? {
            // Avoid infinite loops for Auth endpoints and limit retries
            if (response.request.url.encodedPath.contains("Auth", ignoreCase = true) || response.priorResponse != null) {
                return null
            }

            val sessionManager = SessionManager(context)
            val refreshToken = sessionManager.fetchRefreshToken() ?: return null

            synchronized(this) {
                val currentToken = sessionManager.fetchAuthToken()
                
                // If token was already updated by another thread
                if (response.request.header("Authorization") != "Bearer $currentToken") {
                    return response.request.newBuilder()
                        .header("Authorization", "Bearer $currentToken")
                        .build()
                }

                return try {
                    // Use a fresh client for refresh to avoid interceptor side effects
                    val refreshService = Retrofit.Builder()
                        .baseUrl(BASE_URL)
                        .addConverterFactory(GsonConverterFactory.create())
                        .client(OkHttpClient.Builder()
                            .sslSocketFactory(unsafeSslSocketFactory.first, unsafeSslSocketFactory.second)
                            .hostnameVerifier { _, _ -> true }
                            .build())
                        .build()
                        .create(ApiService::class.java)

                    val refreshResponse = refreshService.refreshTokenSync(RefreshTokenRequest(refreshToken)).execute()
                    val body = refreshResponse.body()
                    
                    if (refreshResponse.isSuccessful && body != null) {
                        val newToken = body.jwtToken?.token ?: ""
                        val newRefreshToken = body.refreshToken?.token ?: ""

                        if (newToken.isNotEmpty()) {
                            sessionManager.saveAuthToken(newToken)
                            if (newRefreshToken.isNotEmpty()) {
                                sessionManager.saveRefreshToken(newRefreshToken)
                            }
                            authToken = newToken
                            
                            response.request.newBuilder()
                                .header("Authorization", "Bearer $newToken")
                                .build()
                        } else {
                            handleLogout(sessionManager)
                            null
                        }
                    } else {
                        handleLogout(sessionManager)
                        null
                    }
                } catch (e: Exception) {
                    android.util.Log.e("RetrofitClient", "Token refresh failed", e)
                    null
                }
            }
        }

        private fun handleLogout(sessionManager: SessionManager) {
            sessionManager.logout()
            authToken = null
        }
    }

    fun getUnsafeOkHttpClient(): OkHttpClient {
        try {
            val (sslSocketFactory, trustManager) = unsafeSslSocketFactory

            val builder = OkHttpClient.Builder()
                .sslSocketFactory(sslSocketFactory, trustManager)
                .hostnameVerifier { _, _ -> true }
                .addInterceptor(logging)
                .addInterceptor(AuthInterceptor(appContext ?: return OkHttpClient.Builder().build()))
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)

            appContext?.let {
                builder.authenticator(TokenAuthenticator(it))
            }

            return builder.build()
        } catch (e: Exception) {
            android.util.Log.e("RetrofitClient", "Failed to create unsafe client", e)
            return OkHttpClient.Builder().build()
        }
    }

    fun getClient(context: Context): ApiService {
        if (appContext == null) {
            appContext = context.applicationContext
        }
        
        // Use preference-stored URL if available, otherwise fallback to emulator default
        val sessionManager = SessionManager(context)
        val savedUrl = sessionManager.getBaseUrl() ?: BASE_URL
        
        android.util.Log.d("RetrofitClient", "Using API URL: $savedUrl")
        updateBaseUrl(savedUrl)
        
        // Sync token to memory if it's there but memory is empty
        if (authToken.isNullOrEmpty()) {
            authToken = sessionManager.fetchAuthToken()
        }

        return sharedRetrofit?.create(ApiService::class.java) ?: synchronized(this) {
            sharedRetrofit?.create(ApiService::class.java) ?: run {
                val retrofit = Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(getUnsafeOkHttpClient())
                    .build()
                sharedRetrofit = retrofit
                retrofit.create(ApiService::class.java)
            }
        }
    }

    fun getInstance(context: Context): ApiService {
        return getClient(context)
    }

    // Keep instance for backward compatibility but make it safer
    val instance: ApiService 
        get() = sharedRetrofit?.create(ApiService::class.java) ?: synchronized(this) {
            sharedRetrofit?.create(ApiService::class.java) ?: run {
                Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(getUnsafeOkHttpClient())
                    .build()
                    .also { sharedRetrofit = it }
                    .create(ApiService::class.java)
            }
        }

    fun formatImageUrl(url: Any?): String? {
        if (url == null) return null
        var path = url.toString()
        if (path.isBlank() || path == "null" || path == "string") return null
        if (path.startsWith("http")) return path
        
        // SMART FIX: If backend returns local disk path like C:\Users\...
        // Extract only the part after 'wwwroot' or 'Uploads'
        val uploadsIndex = path.indexOf("Uploads", ignoreCase = true)
        val wwwrootIndex = path.indexOf("wwwroot", ignoreCase = true)
        
        path = when {
            wwwrootIndex != -1 -> path.substring(wwwrootIndex + "wwwroot".length)
            uploadsIndex != -1 -> path.substring(uploadsIndex)
            else -> path
        }
        
        // Handling backslashes and ensuring clean path
        val cleanPath = path.replace("\\", "/").trimStart('/')
        val base = BASE_URL.removeSuffix("/")
        val finalUrl = "$base/$cleanPath"
        
        android.util.Log.d("RetrofitClient", "Image URL formatted: Input='$url' -> Output='$finalUrl'")
        
        return finalUrl
    }
}
