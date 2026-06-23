package com.example.khadma.ui.theme.api

import com.google.gson.annotations.SerializedName
import retrofit2.http.*

interface ApiService {
    @POST("api/Auth/Register")
    suspend fun register(@Body request: RegisterRequest): RegisterResponse

    @POST("api/Auth")
    suspend fun login(@Body request: LoginRequest): BaseResponse<LoginResponse>

    @POST("api/Auth/refresh")
    fun refreshTokenSync(@Body request: RefreshTokenRequest): retrofit2.Call<LoginResponse>

    @POST("api/Auth/refresh")
    suspend fun refreshToken(@Body request: RefreshTokenRequest): LoginResponse

    @GET("api/Auth/Confirm")
    suspend fun confirmEmail(
        @Query("UserId") userId: String,
        @Query("Code") code: String
    ): CommonResponse

    @POST("api/Auth/resend-confirmation-email")
    suspend fun resendConfirmationEmail(@Body request: ResendEmailRequest): CommonResponse

    @POST("api/Auth/set-password")
    suspend fun setPassword(@Body request: SetPasswordRequest): CommonResponse

    @POST("api/Auth/forget-password")
    suspend fun forgetPassword(@Query("email") email: String): CommonResponse

    @POST("api/Auth/verify-code")
    suspend fun verifyCode(@Body request: VerifyCodeRequest): CommonResponse

    @PUT("api/ServiceProvider/update-basic-info")
    suspend fun updateBasicInfo(@Body request: UpdateBasicInfoRequest): CommonResponse

    @POST("api/ServiceProvider/update-basic-info")
    suspend fun createBasicInfo(@Body request: UpdateBasicInfoRequest): CommonResponse

    @GET("api/profile")
    suspend fun getProfile(): BaseResponse<ProfileResponse>

    @POST("api/profile")
    suspend fun updateProfile(@Body request: ProfileRequest): CommonResponse

    @GET("api/UserDashboard/users")
    suspend fun getUsers(
        @Query("search") search: String? = null,
        @Query("role") role: String? = null,
        @Query("status") status: String? = null
    ): BaseResponse<List<UserListItem>>

    @POST("api/ServiceProvider/portfolio")
    suspend fun addPortfolioItem(@Body request: PortfolioRequest): BaseResponse<CommonResponse>

    @POST("api/ServiceProvider/add-certificate")
    suspend fun addCertificate(@Body request: AddCertificateRequest): BaseResponse<CommonResponse>

    @PUT("api/ServiceProvider/portfolio/{itemId}")
    suspend fun updatePortfolioItem(@Path("itemId") itemId: Int, @Body request: PortfolioRequest): BaseResponse<CommonResponse>

    @DELETE("api/ServiceProvider/portfolio/{itemId}")
    suspend fun deletePortfolioItem(@Path("itemId") itemId: Int): BaseResponse<CommonResponse>

    @GET("api/ServiceProvider/freelancer-profile/{userId}")
    suspend fun getFreelancerProfile(@Path("userId") userId: String): BaseResponse<FreelancerProfileResponse>

    @GET("api/ServiceProvider/skills")
    suspend fun getSkills(): BaseResponse<List<SkillItem>>

    @GET("api/ServiceProvider/Freelancers")
    suspend fun getFreelancers(
        @Query("Type") type: String? = null,
        @Query("Value") value: String? = null
    ): BaseResponse<FreelancersResponse>

    @POST("api/ServiceProvider/add-education")
    suspend fun addEducation(@Body request: AddEducationRequest): CommonResponse

    @DELETE("api/ServiceProvider/education/{id}")
    suspend fun deleteEducation(@Path("id") id: Int): CommonResponse

    @POST("api/ServiceProvider/add-experience")
    suspend fun addExperience(@Body request: AddExperienceRequest): CommonResponse

    @PUT("api/ServiceProvider/update-skills")
    suspend fun updateSkills(@Body request: UpdateSkillsRequest): CommonResponse

    @GET("api/Home")
    suspend fun getHomeData(): BaseResponse<HomeResponse>

    @GET("api/Home/Discover")
    suspend fun getDiscoverData(): HomeResponse

    @GET("api/Jobs")
    suspend fun getJobs(
        @Query("Search") search: String? = null,
        @Query("ServiceId") serviceId: Int? = null,
        @Query("ExperienceLevel") experienceLevel: String? = null,
        @Query("Page") page: Int = 1,
        @Query("PageSize") pageSize: Int = 10
    ): JobsResponse

    @Multipart
    @POST("api/JobOrder/Jobs")
    suspend fun createJob(
        @Part("UserId") userId: okhttp3.RequestBody,
        @Part("Title") title: okhttp3.RequestBody,
        @Part("CategoryName") categoryName: okhttp3.RequestBody,
        @Part("Description") description: okhttp3.RequestBody,
        @Part skills: List<okhttp3.MultipartBody.Part>,
        @Part("BudgetMin") budgetMin: okhttp3.RequestBody,
        @Part("BudgetMax") budgetMax: okhttp3.RequestBody,
        @Part("TimeCommitment") timeCommitment: okhttp3.RequestBody,
        @Part("ExperienceLevel") experienceLevel: okhttp3.RequestBody,
        @Part media: List<okhttp3.MultipartBody.Part>? = null,
        @Part("Deadline") deadline: okhttp3.RequestBody
    ): CommonResponse

    @GET("api/Jobs/{id}")
    suspend fun getJobDetails(@Path("id") id: String): JobItem

    @Multipart
    @POST("api/JobOrder/Jobs/{jobId}/Offers/")
    suspend fun submitOffer(
        @Path("jobId") jobId: String,
        @Part("ProviderServiceId") providerServiceId: okhttp3.RequestBody,
        @Part("OfferAmount") offerAmount: okhttp3.RequestBody,
        @Part("Description") description: okhttp3.RequestBody,
        @Part("Deadline") deadline: okhttp3.RequestBody,
        @Part("TimeCommitment") timeCommitment: okhttp3.RequestBody,
        @Part("ExperienceLevel") experienceLevel: okhttp3.RequestBody,
        @Part("SimilarWorkExamplesURL") similarWorkExamplesURL: okhttp3.RequestBody? = null
    ): CommonResponse

    @GET("api/JobOrder/jobs/{jobId}/Offers/")
    suspend fun getJobOffers(@Path("jobId") jobId: String): BaseResponse<List<OfferItem>>

    @GET("api/JobOrder/Jobs/{jobId}/Offer/{offerId}")
    suspend fun getOfferDetails(
        @Path("jobId") jobId: String,
        @Path("offerId") offerId: String
    ): BaseResponse<OfferItem>

    @PUT("api/JobOrder/Jobs/{jobId}/Offers/{offerId}/Start")
    suspend fun startJob(
        @Path("jobId") jobId: String,
        @Path("offerId") offerId: String
    ): CommonResponse

    @PUT("api/JobOrder/Jobs/{jobId}/Offers/{offerId}/ChangeSelectionTo/{newOfferId}")
    suspend fun changeOfferSelection(
        @Path("jobId") jobId: String,
        @Path("offerId") offerId: String,
        @Path("newOfferId") newOfferId: String
    ): CommonResponse

    @PUT("api/JobOrder/Jobs/{jobId}/Offers/{offerId}/reject/")
    suspend fun rejectOffer(
        @Path("jobId") jobId: String,
        @Path("offerId") offerId: String
    ): CommonResponse

    @PUT("api/JobOrder/JobOrders/{orderId}/Cancel/")
    suspend fun cancelJobOrder(
        @Path("orderId") orderId: String,
        @Query("userId") userId: String
    ): CommonResponse

    @GET("api/JobOrder/JobOrders/{orderId}/Summary/")
    suspend fun getJobOrderSummary(@Path("orderId") orderId: String): BaseResponse<JobOrderSummary>

    @GET("api/JobOrder/JobOrders/{orderId}/")
    suspend fun getJobOrderDetails(@Path("orderId") orderId: String): BaseResponse<JobOrderItem>

    @GET("api/JobOrder/my-orders")
    suspend fun getMyOrders(): BaseResponse<List<JobItem>>

    @POST("api/JobOrder/JobOrders/{orderId}/SubmitWorkAndMessage/")
    suspend fun submitWork(
        @Path("orderId") orderId: String,
        @Body request: SubmitWorkRequest
    ): CommonResponse

    @GET("api/JobOrder/JobOrders/{orderId}/ConversationMessages/")
    suspend fun getJobOrderMessages(@Path("orderId") orderId: String): BaseResponse<List<ChatMessage>>

    @GET("api/JobOrder/JobOrders/Conversations/")
    suspend fun getJobOrderConversations(): BaseResponse<List<ConversationItem>>

    @POST("api/Orders/{orderId}/pay-service")
    suspend fun payService(@Path("orderId") orderId: Int, @Body request: PayServiceRequest): CommonResponse

    @POST("api/Orders/jobs/{jobOrderId}/pay")
    suspend fun payJobOrder(@Path("jobOrderId") jobOrderId: Int): CommonResponse

    @POST("api/Orders/{orderId}/complete")
    suspend fun completeOrder(@Path("orderId") orderId: Int, @Body request: CompleteJobOrderRequest): CommonResponse

    @POST("api/Orders/disputes")
    suspend fun openDispute(@Body request: DisputeRequest): CommonResponse

    @POST("api/Jobs/{id}/apply")
    suspend fun applyToJob(@Path("id") id: String, @Body request: ApplyJobRequest): CommonResponse

    @GET("api/JobOrder/Jobs/{id}/proposals")
    suspend fun getJobProposals(@Path("id") id: String): BaseResponse<List<ProposalItem>>

    @POST("api/Proposals/{id}/accept")
    suspend fun acceptProposal(@Path("id") id: String): CommonResponse

    @GET("api/ReportDashboard/summary")
    suspend fun getReportSummary(): BaseResponse<ReportSummaryResponse>

    @GET("api/ServiceProvider/freelancer-profile/{userId}")
    suspend fun getFreelancerSummary(@Path("userId") userId: String): BaseResponse<FreelancerProfileResponse>

    @GET("api/ReportDashboard/list")
    suspend fun getReportList(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null,
        @Query("type") type: String? = null,
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 5
    ): ReportListResponse

    @GET("api/ReportDashboard/{id}/details")
    suspend fun getReportDetails(@Path("id") id: String): ReportDetailsResponse

    @POST("api/ReportDashboard/{id}/send-message")
    suspend fun sendReportMessage(@Path("id") id: String, @Body message: String): CommonResponse

    @POST("api/ReportDashboard/action")
    suspend fun takeReportAction(@Body request: ReportActionRequest): CommonResponse

    @GET("api/ReportDashboard/{id}/final-summary")
    suspend fun getFinalSummary(@Path("id") id: String): FinalSummaryResponse

    @POST("api/ReportDashboard/submit-decision")
    suspend fun submitReportDecision(@Body request: ReportDecisionRequest): CommonResponse

    @GET("api/AdminDashboard/admin")
    suspend fun getAdminDashboard(): AdminDashboardResponse

    @GET("api/JobOrder/JobOrders/Conversations")
    suspend fun getConversations(): BaseResponse<List<ConversationItem>>

    @GET("api/JobOrder/JobOrders/{orderId}/ConversationMessages")
    suspend fun getMessages(@Path("orderId") orderId: String): BaseResponse<List<ChatMessage>>

    @POST("api/JobOrder/JobOrders/{orderId}/ConversationMessages")
    suspend fun sendMessage(
        @Path("orderId") orderId: String,
        @Body request: SendMessageRequest
    ): BaseResponse<CommonResponse>

    @POST("api/JobOrder/JobOrders/{orderId}/OpenDispute")
    suspend fun openJobOrderDispute(@Path("orderId") orderId: String, @Body message: String): CommonResponse

    @GET("api/Notifications")
    suspend fun getNotifications(): BaseResponse<List<NotificationItem>>

    @PUT("api/Notifications/{id}/read")
    suspend fun markNotificationAsRead(@Path("id") id: Int): CommonResponse

    @Multipart
    @POST("api/Upload/file")
    suspend fun uploadFile(@Part file: okhttp3.MultipartBody.Part): BaseResponse<UploadResponse>

    @POST("api/ServiceProvider/services")
    suspend fun addService(@Body request: AddServiceRequest): CommonResponse

    @GET("api/ServiceProvider/my-services")
    suspend fun getMyServices(): BaseResponse<List<ServiceItemResponse>>

    @GET("api/Wallet/balance")
    suspend fun getWalletBalance(): BaseResponse<WalletBalanceResponse>

    @GET("api/Wallet/transactions")
    suspend fun getTransactions(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 10,
        @Query("type") type: String? = null,
        @Query("status") status: String? = null,
        @Query("search") search: String? = null
    ): BaseResponse<TransactionListResponse>

    @POST("api/Upload/image")
    suspend fun uploadImage(@Part image: okhttp3.MultipartBody.Part): BaseResponse<UploadResponse>

    @POST("api/fawaterak/webhooks/paid_json")
    suspend fun handlePaidWebhook(@Body request: FawaterakPaidWebhookRequest): CommonResponse

    @POST("api/fawaterak/webhooks/cancel_json")
    suspend fun handleCancelWebhook(@Body request: FawaterakCancelWebhookRequest): CommonResponse

    @POST("api/fawaterak/webhooks/failed_json")
    suspend fun handleFailedWebhook(@Body request: FawaterakFailedWebhookRequest): CommonResponse
}

data class BaseResponse<T>(
    @SerializedName("data", alternate = ["Data", "value", "Value", "result", "Result"])
    val data: T?,
    @SerializedName("isSuccess", alternate = ["success", "Success", "is_success"])
    val isSuccess: Boolean = false,
    @SerializedName("status", alternate = ["Status", "statusCode", "code"])
    val status: Int? = null,
    @SerializedName("message", alternate = ["Message", "title", "Title"])
    val message: String? = null,
    @SerializedName("errors", alternate = ["Errors", "error", "Error"])
    val errors: List<Any>? = null
)

data class FreelancerListItem(
    @SerializedName("id", alternate = ["Id", "userId", "UserId"])
    val id: String?,
    @SerializedName("userName", alternate = ["fullName", "FullName", "name", "Name", "Username"])
    val fullName: String?,
    @SerializedName("jobTitle", alternate = ["Title", "title", "Role", "role"])
    val jobTitle: String?,
    @SerializedName("profilePictureUrl", alternate = ["Pic", "imageUrl", "ImageUrl", "pic"])
    val rawImageUrl: Any? = null,
    @SerializedName("rating", alternate = ["Rating", "rate", "Rate"])
    val rating: Double? = 0.0,
    @SerializedName("hourlyRate", alternate = ["HourlyRate", "price", "Price", "rate_per_hour"])
    val hourlyRate: Double? = 0.0,
    val country: String? = null
) {
    val profileImageUrl: String?
        get() {
            val url = rawImageUrl as? String ?: return null
            return RetrofitClient.formatImageUrl(url)
        }
}

data class FreelancersResponse(
    @SerializedName("providers", alternate = ["Providers", "freelancers", "Freelancers"])
    val providers: List<FreelancerListItem>? = emptyList(),
    @SerializedName("servicesCard", alternate = ["Services", "services"])
    val servicesCard: List<ServiceCardItem>? = null
)

data class ServiceCardItem(
    @SerializedName("serviceId", alternate = ["id", "Id"])
    val serviceId: String?,
    @SerializedName("nameService", alternate = ["name", "Name"])
    val nameService: String?
)

data class ConversationItem(
    @SerializedName("orderId", alternate = ["jobOrderId", "Id", "id"])
    val orderId: String,
    @SerializedName("userId", alternate = ["senderId", "receiverId"])
    val userId: String,
    @SerializedName("userName", alternate = ["Name", "name", "senderName", "receiverName"])
    val userName: String = "User",
    @SerializedName("userImageUrl", alternate = ["imageUrl", "Pic", "image", "pic"])
    val userImage: String? = null,
    @SerializedName("lastMessageText", alternate = ["lastMessage", "content", "Content"])
    val lastMessage: String = "",
    @SerializedName("sentAt", alternate = ["timestamp", "CreatedAt", "createdAt"])
    val timestamp: String = "",
    @SerializedName("isRead", alternate = ["IsRead", "read"])
    val isRead: Boolean = true,
    @SerializedName("unreadCount", alternate = ["UnreadCount"])
    val unreadCount: Int = 0
)

data class ChatMessage(
    @SerializedName("ConversationId", alternate = ["conversationId", "id", "Id"])
    val conversationId: String?,
    @SerializedName("SenderId", alternate = ["senderId", "uid", "UserId"])
    val senderId: String?,
    @SerializedName("Content", alternate = ["content", "message", "MessageText"])
    val content: String = "",
    @SerializedName("IsRead", alternate = ["isRead", "read"])
    val isRead: Boolean = false,
    @SerializedName("sentAt", alternate = ["CreatedAt", "timestamp", "createdAt", "Timestamp"])
    val timestamp: String = "",
    val isMe: Boolean = false
)

data class NotificationItem(
    val id: Int? = 0,
    val title: String? = "",
    val message: String? = "",
    val type: String? = "",
    val createdAt: String? = "",
    val isRead: Boolean = false
)

data class UploadResponse(
    @SerializedName("imageUrl", alternate = ["url", "ImageUrl", "fileUrl"])
    val imageUrl: String? = "",
    val success: Boolean = false
)

data class ReportSummaryResponse(
    @SerializedName("totalEarnings", alternate = ["totalReports", "earnings", "Earnings"])
    val totalEarnings: Double? = 0.0,
    @SerializedName("completedJobs", alternate = ["resolvedReports", "completedCount"])
    val completedJobs: Int? = 0,
    @SerializedName("ongoingJobs", alternate = ["openReports", "ongoingCount"])
    val ongoingJobs: Int? = 0,
    @SerializedName("rating", alternate = ["Rating", "rate"])
    val rating: Double? = 0.0,
    val reviewsCount: Int? = 0
)

data class ServiceItemResponse(
    val id: Int? = 0,
    val name: String? = ""
)

data class JobsResponse(
    @SerializedName("services", alternate = ["Services", "categories", "Categories"])
    val services: List<ServiceItemResponse>? = emptyList(),
    @SerializedName("jobCards", alternate = ["JobCards", "jobs", "Jobs", "jobItems", "items"])
    val jobCards: List<JobItem>? = emptyList()
)

data class JobItem(
    @SerializedName("id", alternate = ["Id", "jobId", "JobId"])
    val id: Int? = 0,
    @SerializedName("title", alternate = ["jobTitle", "Title", "job_title"])
    val title: String? = "",
    @SerializedName("description", alternate = ["jobDescription", "Description", "job_description"])
    val description: String? = "",
    @SerializedName("budgetMin", alternate = ["budget", "BudgetMin", "min_budget", "price"])
    val budget: Any? = 0.0, 
    @SerializedName("budgetMax", alternate = ["BudgetMax", "max_budget"])
    val budgetMax: Double? = 0.0,
    @SerializedName("status", alternate = ["Status", "jobStatus"])
    val status: String? = "Open",
    @SerializedName("postedDate", alternate = ["createdAt", "CreatedAt", "PostedDate"])
    val createdAt: String? = "",
    @SerializedName("category", alternate = ["Category", "categoryName"])
    val category: String? = "General",
    @SerializedName("jobSkillRequirement", alternate = ["skills", "Skills"])
    val skills: List<String>? = emptyList()
)

data class HomeResponse(
    @SerializedName("servicesCategories", alternate = ["ServicesCategories", "categories"])
    val servicesCategories: List<String>? = emptyList(),
    @SerializedName("topFreelancers", alternate = ["providers", "Providers", "serviceProviders"])
    val topFreelancers: List<FreelancerDTO>? = emptyList(),
    @SerializedName("featuredServices", alternate = ["ServicesCard", "services"])
    val featuredServices: List<ServiceDTO>? = emptyList(),
    @SerializedName("clientReviews", alternate = ["Reviews", "reviews"])
    val clientReviews: List<ClientReviewDTO>? = emptyList(),
    @SerializedName("jobCards", alternate = ["Jobs", "job_posts"])
    val jobCards: List<JobItem>? = emptyList()
)

data class FreelancerDTO(
    @SerializedName("id", alternate = ["Id", "userId"])
    val id: String?,
    @SerializedName("userName", alternate = ["Name", "name", "fullName"])
    val name: String = "Freelancer",
    @SerializedName("jobTitle", alternate = ["Title", "title"])
    val jobTitle: String? = null,
    @SerializedName("hourlyRate", alternate = ["rate", "Rate"])
    val hourlyRate: Double? = 0.0,
    val skills: List<String>? = emptyList(),
    @SerializedName("profilePictureUrl", alternate = ["Pic", "imageUrl"])
    val imageUrl: Any? = null,
    val rating: Double? = 0.0
)

data class ClientReviewDTO(
    @SerializedName("clientName", alternate = ["name", "Name"])
    val clientName: String?,
    @SerializedName("reviewText", alternate = ["comment", "Content"])
    val reviewText: String?,
    val rating: Double? = 0.0,
    val jobtitle: String? = "Client",
    val clientProfilePictureUrl: Any? = null
)

data class ServiceDTO(
    val title: String? = "",
    val subtitle: String? = ""
)

data class FreelancerProfileResponse(
    @SerializedName("userId", alternate = ["id", "Id"])
    val userId: String,
    @SerializedName("name", alternate = ["fullName", "FullName", "Name"])
    val fullName: String = "User",
    @SerializedName("jobTitle", alternate = ["Title", "title"])
    val jobTitle: String? = null,
    val location: String? = null,
    val memberSince: String? = null,
    val rating: Double? = 0.0,
    @SerializedName("yearsOfExperience", alternate = ["experienceYears"])
    val experienceYears: Int? = 0,
    @SerializedName("availability", alternate = ["workingHours"])
    val workingHours: String? = null,
    val bio: String? = null,
    @SerializedName("hourlyRate", alternate = ["rate"])
    val hourlyRate: Double? = 0.0,
    @SerializedName("skills", alternate = ["Skills"])
    val skills: List<Any>? = emptyList(),
    @SerializedName("portfolio", alternate = ["portfolioItems"])
    val portfolio: List<PortfolioItem>? = emptyList(),
    @SerializedName("education", alternate = ["educationItems"])
    val education: List<EducationItem>? = emptyList(),
    @SerializedName("certifications", alternate = ["certificates"])
    val certificates: List<CertificationItem>? = emptyList(),
    @SerializedName("experiences", alternate = ["experienceItems"])
    val experience: List<ExperienceItem>? = emptyList(),
    val profilePictureUrl: String? = null,
    val coverPictureUrl: String? = null,
    val facebookUrl: String? = null,
    val githubUrl: String? = null
)

data class PortfolioItem(
    val id: Int = 0,
    @SerializedName("projectName", alternate = ["title", "Title"])
    val title: String = "Project",
    val description: String? = null,
    @SerializedName("imageUrl", alternate = ["ImageUrl", "image_url"])
    val imageUrl: String? = null,
    val projectUrl: String? = null,
    val completionDate: String? = null,
    val tags: List<String>? = emptyList()
)

data class EducationItem(
    @SerializedName("institutionName", alternate = ["schoolName"])
    val schoolName: String = "",
    @SerializedName("specialty", alternate = ["degree"])
    val degree: String = "",
    val description: String? = null,
    @SerializedName("dateRange", alternate = ["startDate"])
    val startDate: String = "",
    val endDate: String? = null
)

data class CertificationItem(
    val title: String = "",
    val description: String? = null,
    val date: String? = null
)

data class ExperienceItem(
    @SerializedName("jobTitle", alternate = ["role"])
    val role: String = "",
    val description: String? = null
)

data class SkillItem(
    val id: Int = 0,
    val name: String = ""
)

data class WalletBalanceResponse(
    @SerializedName("totalBalance") val totalBalance: Double = 0.0,
    @SerializedName("availableBalance") val availableBalance: Double = 0.0,
    @SerializedName("pendingBalance") val pendingBalance: Double = 0.0,
    @SerializedName("withdrawableBalance") val withdrawableBalance: Double = 0.0
)

data class TransactionListResponse(
    @SerializedName("items") val items: List<TransactionItemData> = emptyList(),
    @SerializedName("totalCount") val totalCount: Int = 0,
    @SerializedName("page") val page: Int = 1,
    @SerializedName("pageSize") val pageSize: Int = 10
)

data class TransactionItemData(
    @SerializedName("id") val id: String = "",
    @SerializedName("type") val type: String = "",
    @SerializedName("userName") val userName: String = "",
    @SerializedName("amount") val amount: Double = 0.0,
    @SerializedName("status") val status: String = "",
    @SerializedName("createdAt") val createdAt: String = "",
    @SerializedName("userImageUrl") val userImageUrl: String? = null
)

data class LoginResponse(
    val jwtToken: TokenDetail?,
    val refreshToken: TokenDetail?,
    @SerializedName("userId", alternate = ["UserId", "id", "Id"])
    val userId: String? = null
)

data class TokenDetail(
    val token: String?,
    val expireAt: Any?
)

data class CommonResponse(
    @SerializedName("isSuccess", alternate = ["success"])
    val success: Boolean = false,
    val message: String? = ""
)

data class JobOrderItem(
    @SerializedName("id", alternate = ["Id", "orderId"])
    val id: String,
    @SerializedName("jobId", alternate = ["Id"])
    val jobId: String?,
    @SerializedName("title", alternate = ["Title"])
    val title: String = "",
    @SerializedName("description", alternate = ["Description"])
    val description: String = "",
    @SerializedName("status", alternate = ["Status"])
    val status: String = "Open",
    @SerializedName("amount", alternate = ["price", "Amount"])
    val amount: Double = 0.0,
    val date: String? = null,
    val category: String? = null
)

data class ProposalItem(
    val id: String?,
    val freelancerId: String?,
    val freelancerName: String?,
    val coverLetter: String?,
    val bidAmount: Double?,
    val estimatedDays: Int?,
    val status: String?,
    val createdAt: String?
)

data class ReportListResponse(
    val items: List<ReportItem>? = emptyList(),
    val totalCount: Int? = 0,
    val page: Int? = 1,
    val pageSize: Int? = 5
)

data class ReportItem(
    val id: Int? = 0,
    val title: String? = "",
    val status: String? = "",
    val type: String? = "",
    val date: String? = "",
    val amount: Double? = 0.0
)

data class ReportDetailsResponse(
    val id: Int? = 0,
    val title: String? = "",
    val description: String? = "",
    val status: String? = "",
    val amount: Double? = 0.0,
    val date: String? = "",
    val customerName: String? = null,
    val freelancerName: String? = null,
    val category: String? = null
)

data class FinalSummaryResponse(
    val id: Int? = 0,
    val summaryText: String? = "",
    val resolution: String? = null,
    val closedAt: String? = null,
    val totalInvolvedAmount: Double? = null
)

// Requests
data class LoginRequest(val email: String, val password: String)
data class RefreshTokenRequest(val token: String)
data class RegisterRequest(val userName: String, val email: String, val password: String, val phoneNumber: String? = null, val firstName: String? = null, val lastName: String? = null)
data class RegisterResponse(val success: Boolean, val message: String? = null)
data class ProfileResponse(val name: String, val title: String, val rate: String, val about: String)
data class ProfileRequest(val name: String, val title: String, val rate: String, val about: String)
data class ResendEmailRequest(val email: String)
data class SetPasswordRequest(val email: String, val currentPassword: String, val newPassword: String)
data class VerifyCodeRequest(val email: String, val password: String, val codeType: Int, val value: Int)
data class SetRoleRequest(val userId: String, val newRole: String)
data class UpdateUserStatusRequest(val userId: String, val newStatus: String)
data class UserListItem(val userId: String, val userName: String, val email: String, val role: String, val status: String? = null)
data class UpdateBasicInfoRequest(val jobTitle: String, val bio: String, val hourlyRate: Double, val experienceYears: Int, val facebookUrl: String? = null, val linkedInUrl: String? = null, val githubUrl: String? = null, val twitterUrl: String? = null)
data class PortfolioRequest(val title: String, val description: String, val imageUrl: String, val projectUrl: String? = "", val completionDate: String = "2024-01-01T00:00:00", val schoolName: String = "N/A", val degree: String = "N/A", val fieldOfStudy: String = "N/A", val company: String = "N/A", val startDate: String = "2024-01-01T00:00:00")
data class AddCertificateRequest(
    @SerializedName("title", alternate = ["Title"]) val title: String, 
    @SerializedName("issuer", alternate = ["Issuer"]) val issuer: String, 
    @SerializedName("type", alternate = ["Type"]) val type: String, 
    @SerializedName("yearAcquired", alternate = ["YearAcquired"]) val yearAcquired: Int
)
data class DisputeRequest(val serviceOrderId: Int, val type: Int, val amountUnderDispute: Double, val reasonDetails: String, val isRaiserCustomer: Boolean, val raiserConversationId: Int, val targetConversationId: Int)
data class PayServiceRequest(val order: OrderData, val additionalDetails: String? = null, val attachments: List<String>? = null, val serviceId: Int)
data class OrderData(val currency: String, val due_date: String, val sendEmail: Boolean, val cartTotal: Double, val customer: CustomerData, val cartItems: List<CartItemData>, val payLoad: PayloadData, val redirectionUrls: RedirectionUrlsData, val status: Int)
data class CustomerData(val customer_unique_id: String? = null, val first_name: String, val last_name: String, val email: String? = null, val phone: String? = null)
data class CartItemData(val name: String, val price: Double, val quantity: Int)
data class PayloadData(val orderId: Int, val orderType: Int, val provider: ProviderData)
data class ProviderData(val id: String, val username: String, val email: String)
data class RedirectionUrlsData(val successUrl: String? = null, val failUrl: String? = null, val pendingUrl: String? = null)
data class CreateJobRequest(
    @SerializedName("UserId") val userId: String,
    @SerializedName("CustomerId") val customerId: String,
    @SerializedName("CategoryId") val categoryId: Int,
    @SerializedName("Title") val title: String,
    @SerializedName("CategoryName") val categoryName: String,
    @SerializedName("Description") val description: String,
    @SerializedName("Skills") val skills: List<String>,
    @SerializedName("BudgetMin") val budgetMin: Double,
    @SerializedName("BudgetMax") val budgetMax: Double,
    @SerializedName("TimeCommitment") val timeCommitment: Int,
    @SerializedName("ExperienceLevel") val experienceLevel: Int,
    @SerializedName("Status") val status: String,
    @SerializedName("ProjectLength") val projectLength: String,
    @SerializedName("Media") val media: List<String>? = emptyList(),
    @SerializedName("Deadline") val deadline: String
)
data class SubmitOfferRequest(val providerServiceId: String, val offerAmount: Double, val description: String, val similarWorkExamplesURL: String?, val deadline: String, val attachment: List<String>?, val timeCommitment: Int, val experienceLevel: Int)
data class OfferItem(
    val id: String? = null,
    val providerId: String? = null,
    val providerName: String? = null,
    val offerAmount: Double? = null,
    val description: String? = null,
    val status: String? = null,
    val createdAt: String? = null,
    // Add nested support as well to avoid breaking either case
    val offer: OfferDetails? = null,
    val provider: ProviderDetails? = null
)

data class OfferDetails(
    val id: Int,
    val amount: Double,
    val deliversAt: String,
    val description: String
)

data class ProviderDetails(
    val providerId: String,
    val providerName: String,
    val providerJobTitle: String,
    val providerRate: Double,
    val providerProfile: String?
)
data class JobOrderSummary(val orderId: String, val status: String, val totalAmount: Double, val freelancerName: String, val clientName: String)
data class SubmitWorkRequest(val message: String, val attachments: List<String>?)
data class CompleteJobOrderRequest(val title: String, val content: String, val rating: Int, val orderId: Int)
data class AdminDashboardResponse(val totalUsers: Int, val totalServiceProviders: Int, val totalJobOrders: Int, val totalEarnings: Double, val pendingReports: Int, val activeDisputes: Int)
data class AddEducationRequest(
    @SerializedName("schoolName", alternate = ["SchoolName"]) val schoolName: String, 
    @SerializedName("degree", alternate = ["Degree"]) val degree: String, 
    @SerializedName("fieldOfStudy", alternate = ["FieldOfStudy"]) val fieldOfStudy: String, 
    @SerializedName("description", alternate = ["Description"]) val description: String?, 
    @SerializedName("startDate", alternate = ["StartDate"]) val startDate: String, 
    @SerializedName("endDate", alternate = ["EndDate"]) val endDate: String? = null
)
data class AddExperienceRequest(
    @SerializedName("jobTitle", alternate = ["title", "JobTitle"]) val title: String, 
    @SerializedName("companyName", alternate = ["company", "CompanyName"]) val companyName: String, 
    @SerializedName("startDate", alternate = ["StartDate"]) val startDate: String, 
    @SerializedName("endDate", alternate = ["EndDate"]) val endDate: String? = null, 
    @SerializedName("description", alternate = ["Description"]) val description: String? = null
)
data class UpdateSkillsRequest(val skillIds: List<Int>)
data class SendMessageRequest(val receiverId: String, val content: String)
data class AddServiceRequest(val categoryId: Int, val title: String, val description: String, val price: Double)
data class ApplyJobRequest(val coverLetter: String, val bidAmount: Double, val estimatedDays: Int)
data class ReportActionRequest(val reportId: String, val actionType: String, val targetUserId: String)
data class ReportDecisionRequest(val reportId: String, val isApproved: Boolean, val adminComment: String)
data class FawaterakPaidWebhookRequest(val invoice_id: Int, val invoice_key: String, val hashKey: String, val payment_method: String, val invoice_status: String, val pay_load: Any? = null, val payload: PayloadData? = null)
data class FawaterakCancelWebhookRequest(val hashKey: String, val referenceId: String, val status: String, val paymentMethod: String, val pay_load: Any? = null)
data class FawaterakFailedWebhookRequest(val invoice_key: String, val invoice_id: Int, val payment_method: String, val hashKey: String? = null, val pay_load: Any? = null, val amount: Double, val paidCurrency: String? = null, val errorMessage: String? = null, val response: FawaterakGatewayResponse? = null, val referenceNumber: String? = null)
data class FawaterakGatewayResponse(val gatewayCode: String? = null, val gatewayRecommendation: String? = null)
