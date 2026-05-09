package com.example.khadma.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [CachedProfile::class, CachedMessage::class, CachedConversation::class], version = 3, exportSchema = false)
abstract class KhadmaDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun messageDao(): MessageDao
    abstract fun conversationDao(): ConversationDao
}
