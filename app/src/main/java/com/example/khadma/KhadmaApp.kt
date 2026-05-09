package com.example.khadma

import android.app.Application
import android.util.Log
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class KhadmaApp : Application() {
    override fun onCreate() {
        super.onCreate()
        
        // التقاط أي أخطاء تسبب إغلاق التطبيق وطباعتها في الـ Logcat بوضوح
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            Log.e("FATAL_CRASH", "Crash in thread ${thread.name}: ${throwable.message}")
            throwable.printStackTrace()
            // اترك النظام يتعامل مع الإغلاق بعد تسجيل الخطأ
        }
    }
}
