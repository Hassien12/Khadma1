package com.example.khadma.di

import android.content.Context
import androidx.room.Room
import com.example.khadma.data.local.KhadmaDatabase
import com.example.khadma.data.local.MessageDao
import com.example.khadma.data.local.ProfileDao
import com.example.khadma.ui.theme.api.ApiService
import com.example.khadma.ui.theme.api.RetrofitClient
import com.example.khadma.ui.theme.api.SessionManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideSessionManager(@ApplicationContext context: Context): SessionManager {
        return SessionManager(context)
    }

    @Provides
    @Singleton
    fun provideApiService(@ApplicationContext context: Context): ApiService {
        return RetrofitClient.getClient(context)
    }

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): KhadmaDatabase {
        return Room.databaseBuilder(
            context,
            KhadmaDatabase::class.java,
            "khadma_db"
        ).fallbackToDestructiveMigration() // يسمح بإعادة بناء الداتا عند تغيير الـ Schema لتجنب الـ Crash
        .build()
    }

    @Provides
    fun provideProfileDao(db: KhadmaDatabase): ProfileDao = db.profileDao()

    @Provides
    fun provideMessageDao(db: KhadmaDatabase): MessageDao = db.messageDao()

    @Provides
    fun provideConversationDao(db: KhadmaDatabase) = db.conversationDao()
}
