package com.example.khadma.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Query("SELECT * FROM profile_cache WHERE userId = :userId")
    suspend fun getProfile(userId: String): CachedProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: CachedProfile)

    @Query("DELETE FROM profile_cache")
    suspend fun clearProfiles()
}

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages_cache WHERE chatPartnerId = :partnerId ORDER BY timestamp ASC")
    fun getMessagesForPartner(partnerId: String): Flow<List<CachedMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<CachedMessage>)

    @Query("SELECT EXISTS(SELECT 1 FROM messages_cache WHERE conversationId = :convId AND senderId = :sId AND content = :content AND timestamp = :ts)")
    suspend fun messageExists(convId: String, sId: String, content: String, ts: String): Boolean

    @Query("DELETE FROM messages_cache WHERE chatPartnerId = :partnerId")
    suspend fun clearMessagesForPartner(partnerId: String)
}

@Dao
interface ConversationDao {
    @Query("SELECT * FROM conversations_cache ORDER BY timestamp DESC")
    fun getAllConversations(): Flow<List<CachedConversation>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConversations(conversations: List<CachedConversation>)

    @Query("DELETE FROM conversations_cache")
    suspend fun clearAllConversations()
}
