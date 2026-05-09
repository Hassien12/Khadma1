package com.example.khadma.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profile_cache")
data class CachedProfile(
    @PrimaryKey val userId: String,
    val fullName: String,
    val jobTitle: String?,
    val rating: Double,
    val bio: String?,
    val profilePictureUrl: String?
)

@Entity(tableName = "messages_cache")
data class CachedMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val conversationId: String, // Changed to String
    val senderId: String,
    val content: String,
    val timestamp: String,
    val isMe: Boolean,
    val chatPartnerId: String // Used to query messages for a specific conversation/user
)

@Entity(tableName = "conversations_cache")
data class CachedConversation(
    @PrimaryKey val userId: String,
    val userName: String,
    val userImage: String?,
    val lastMessage: String,
    val timestamp: String,
    val isRead: Boolean,
    val unreadCount: Int = 0
)
