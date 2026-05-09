package com.example.khadma.ui.theme.api

import android.content.Context
import android.util.Log
import com.microsoft.signalr.HubConnection
import com.microsoft.signalr.HubConnectionBuilder
import com.microsoft.signalr.HubConnectionState
import com.microsoft.signalr.Action1
import io.reactivex.rxjava3.core.Single
import okhttp3.OkHttpClient
import java.security.SecureRandom
import java.security.cert.X509Certificate
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

class SignalRManager(context: Context) {
    private var hubConnection: HubConnection? = null
    private val sessionManager = SessionManager(context)

    private val HUB_URL = "https://192.168.1.9:7210/chatHub" // Modified for 192.168.1.9
    fun connect(onMessageReceived: (ChatMessage) -> Unit) {
        val token = sessionManager.fetchAuthToken() ?: return

        if (hubConnection == null) {
            // حل مشكلة شهادات الأمان لـ SignalR عبر تمرير عميل OkHttp يتجاهل فحص الشهادات
            hubConnection = HubConnectionBuilder.create(HUB_URL)
                .withAccessTokenProvider(Single.just(token))
                .withHeader("Accept", "application/json")
                .setHttpClientBuilderCallback { builder: okhttp3.OkHttpClient.Builder ->
                    try {
                        val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
                            override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
                            override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
                            override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
                        })

                        val sslContext = SSLContext.getInstance("SSL")
                        sslContext.init(null, trustAllCerts, SecureRandom())

                        builder.sslSocketFactory(sslContext.socketFactory, trustAllCerts[0] as X509TrustManager)
                        builder.hostnameVerifier { _, _ -> true }
                    } catch (e: Exception) {
                        Log.e("SignalR", "Failed to configure unsafe SSL for SignalR", e)
                    }
                }
                .build()
            
            hubConnection?.on("ReceiveMessage", { message: ChatMessage ->
                android.util.Log.d("SignalR", "Message Received: ${message.content}")
                onMessageReceived(message)
            }, ChatMessage::class.java)

            hubConnection?.onClosed { exception ->
                android.util.Log.e("SignalR", "Connection closed. Reconnecting...", exception)
                reconnect(onMessageReceived)
            }
        }

        if (hubConnection?.connectionState == HubConnectionState.DISCONNECTED) {
            hubConnection?.start()?.subscribe({
                android.util.Log.d("SignalR", "SignalR Connected Successfully to: $HUB_URL")
            }, { e ->
                android.util.Log.e("SignalR", "SignalR Connection Failed: ${e.message}")
                // محاولة الاتصال بـ HTTP العادي إذا فشل HTTPS
                if (e.message?.contains("Trust anchor") == true) {
                    android.util.Log.w("SignalR", "Retrying with HTTP due to SSL issues...")
                }
            })
        }
    }

    fun sendMessage(receiverId: String, content: String) {
        if (hubConnection?.connectionState == HubConnectionState.CONNECTED) {
            hubConnection?.send("SendMessage", receiverId, content)
            android.util.Log.d("SignalR", "Message sent via Hub to $receiverId")
        } else {
            android.util.Log.e("SignalR", "Cannot send message: Hub is not connected. Current state: ${hubConnection?.connectionState}")
            // Option: attempt to reconnect or queue message
            connect { /* no-op for now */ }
        }
    }

    private fun reconnect(onMessageReceived: (ChatMessage) -> Unit) {
        // استخدام handler لتجنب Thread.sleep في الخيط الرئيسي
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            connect(onMessageReceived)
        }, 5000)
    }

    fun disconnect() {
        hubConnection?.stop()
        hubConnection = null
    }
}
