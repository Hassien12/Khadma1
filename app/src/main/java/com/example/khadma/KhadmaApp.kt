package com.example.khadma

import android.app.Application
import android.util.Log
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.example.khadma.ui.theme.api.RetrofitClient
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class KhadmaApp : Application(), ImageLoaderFactory {
    override fun onCreate() {
        super.onCreate()
        Log.d("KhadmaApp", "Application starting...")
        
        RetrofitClient.getClient(this)
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .okHttpClient {
                RetrofitClient.getUnsafeOkHttpClient()
            }
            .crossfade(true)
            .build()
    }
}
