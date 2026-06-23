package com.example.khadma.data.repository

import com.example.khadma.data.local.CachedMessage
import com.example.khadma.data.local.MessageDao
import com.example.khadma.ui.theme.api.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepository @Inject constructor(
    private val apiService: ApiService,
    private val messageDao: MessageDao,
    private val conversationDao: com.example.khadma.data.local.ConversationDao
) {
    fun getLocalMessages(partnerId: String): Flow<List<ChatMessage>> {
        return messageDao.getMessagesForPartner(partnerId).map { cachedList ->
            cachedList.map { it.toChatMessage() }
        }
    }

    suspend fun refreshMessages(partnerId: String, currentUserId: String): BaseResponse<List<ChatMessage>> {
        return try {
            val response = apiService.getMessages(partnerId)
            if (response.isSuccess && response.data != null) {
                // Save to local cache
                val cachedMessages = response.data.map { it.toCachedMessage(partnerId, currentUserId) }
                messageDao.clearMessagesForPartner(partnerId)
                messageDao.insertMessages(cachedMessages)
            }
            response
        } catch (e: Exception) {
            throw e
        }
    }

    suspend fun sendMessage(receiverId: String, content: String): BaseResponse<CommonResponse> {
        // نستخدم الـ receiverId هنا لإرسال الرسالة للمستخدم المطلوب
        return apiService.sendMessage(receiverId, SendMessageRequest(receiverId, content))
    }

    suspend fun saveLocalMessage(message: ChatMessage, partnerId: String, currentUserId: String) {
        // Check if message already exists to avoid duplicates (especially from SignalR vs API refresh)
        val exists = messageDao.messageExists(
            message.conversationId ?: "",
            message.senderId ?: "",
            message.content,
            message.timestamp
        )
        if (!exists) {
            val cached = message.toCachedMessage(partnerId, currentUserId)
            messageDao.insertMessages(listOf(cached))
        }
    }

    // Conversation Caching
    fun getLocalConversations(): Flow<List<ConversationItem>> {
        return conversationDao.getAllConversations().map { cachedList ->
            cachedList.map { it.toConversationItem() }
        }
    }

    suspend fun refreshConversations(): BaseResponse<List<ConversationItem>> {
        return try {
            val response = apiService.getJobOrderConversations()
            if (response.isSuccess && response.data != null) {
                val cached = response.data.map { it.toCachedConversation() }
                conversationDao.clearAllConversations()
                conversationDao.insertConversations(cached)
            }
            response
        } catch (e: Exception) {
            throw e
        }
    }

    // Helper extensions
    private fun ConversationItem.toCachedConversation(): com.example.khadma.data.local.CachedConversation {
        return com.example.khadma.data.local.CachedConversation(
            userId = this.userId,
            userName = this.userName,
            userImage = this.userImage,
            lastMessage = this.lastMessage,
            timestamp = this.timestamp,
            isRead = this.isRead,
            unreadCount = this.unreadCount
        )
    }

    private fun com.example.khadma.data.local.CachedConversation.toConversationItem(): ConversationItem {
        return ConversationItem(
            userId = this.userId,
            userName = this.userName,
            userImage = this.userImage,
            lastMessage = this.lastMessage,
            timestamp = this.timestamp,
            isRead = this.isRead,
            unreadCount = this.unreadCount
        )
    }

    private fun ChatMessage.toCachedMessage(chatPartnerId: String, currentUserId: String): CachedMessage {
        return CachedMessage(
            conversationId = this.conversationId ?: "",
            senderId = this.senderId ?: "",
            content = this.content,
            timestamp = this.timestamp,
            isMe = this.senderId == currentUserId,
            chatPartnerId = chatPartnerId
        )
    }

    private fun CachedMessage.toChatMessage(): ChatMessage {
        return ChatMessage(
            conversationId = this.conversationId,
            senderId = this.senderId,
            content = this.content,
            timestamp = this.timestamp,
            isMe = this.isMe
        )
    }
}
