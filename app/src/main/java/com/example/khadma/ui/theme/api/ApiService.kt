package com.example.khadma.ui.theme.api

import com.google.gson.annotations.SerializedName
import retrofit2.http.*

interface ApiService {
    @POST("Auth/Register")
    suspend fun register(@Body request: RegisterRequest): RegisterResponse

    @POST("Auth")
    suspend fun login(@Body request: LoginRequest): BaseResponse<LoginResponse>

    @POST("Auth/refresh")
    fun refreshTokenSync(@Body request: RefreshTokenRequest): retrofit2.Call<LoginResponse>

    @POST("Auth/refresh")
    suspend fun refreshToken(@Body request: RefreshTokenRequest): LoginResponse

    @GET("Auth/Confirm")
    suspend fun confirmEmail(
        @Query("UserId") userId: String,
        @Query("Code") code: String
    ): CommonResponse

    @POST("Auth/resend-confirmation-email")
    suspend fun resendConfirmationEmail(@Body request: ResendEmailRequest): CommonResponse

    @POST("Auth/set-password")
    suspend fun setPassword(@Body request: SetPasswordRequest): CommonResponse

    @POST("Auth/forget-password")
    suspend fun forgetPassword(@Query("email") email: String): CommonResponse

    @POST("Auth/verify-code")
    suspend fun verifyCode(@Body request: VerifyCodeRequest): CommonResponse

    @PUT("api/ServiceProvider/update-basic-info")
    suspend fun updateBasicInfo(@Body request: UpdateBasicInfoRequest): CommonResponse

    @POST("api/ServiceProvider/update-basic-info") // Fallback for first-time creation if PUT fails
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

    @POST("api/JobOrder/Jobs")
    suspend fun createJob(@Body request: CreateJobRequest): CommonResponse

    @GET("api/Jobs/{id}")
    suspend fun getJobDetails(@Path("id") id: String): JobItem

    // --- JobOrder APIs ---
    @POST("api/JobOrder/Jobs/{jobId}/")
    suspend fun submitOffer(
        @Path("jobId") jobId: String,
        @Body request: SubmitOfferRequest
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

    @POST("api/JobOrder/JobOrders/{orderId}/SubmitWorkAndMessage/")
    suspend fun submitWork(
        @Path("orderId") orderId: String,
        @Body request: SubmitWorkRequest
    ): CommonResponse

    @GET("api/JobOrder/JobOrders/{orderId}/ConversationMessages/")
    suspend fun getJobOrderMessages(@Path("orderId") orderId: String): BaseResponse<List<ChatMessage>>

    @GET("api/JobOrder/JobOrders/Conversations/")
    suspend fun getJobOrderConversations(): BaseResponse<List<ConversationItem>>

    // --- Orders & Payment APIs (From Swagger) ---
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

    @GET("api/Jobs/{id}/proposals")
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

    // --- Admin Dashboard APIs ---
    @GET("api/AdminDashboard/admin")
    suspend fun getAdminDashboard(): AdminDashboardResponse

    // --- Chat & Messages APIs ---
    @GET("api/JobOrder/JobOrders/Conversations/")
    suspend fun getConversations(): BaseResponse<List<ConversationItem>>

    @GET("api/JobOrder/JobOrders/{userId}/ConversationMessages/")
    suspend fun getMessages(@Path("userId") userId: String): BaseResponse<List<ChatMessage>>

    @POST("api/JobOrder/JobOrders/{userId}/ConversationMessages/")
    suspend fun sendMessage(
        @Path("userId") userId: String,
        @Body request: SendMessageRequest
    ): BaseResponse<CommonResponse>

    // --- Notifications API ---
    @GET("api/Notifications")
    suspend fun getNotifications(): BaseResponse<List<NotificationItem>>

    @PUT("api/Notifications/{id}/read")
    suspend fun markNotificationAsRead(@Path("id") id: Int): CommonResponse

    // --- Upload API (Generic) ---
    @Multipart
    @POST("api/Upload/file")
    suspend fun uploadFile(@Part file: okhttp3.MultipartBody.Part): BaseResponse<UploadResponse>

    // --- Services API ---
    @POST("api/ServiceProvider/services")
    suspend fun addService(@Body request: AddServiceRequest): CommonResponse

    @GET("api/ServiceProvider/my-services")
    suspend fun getMyServices(): BaseResponse<List<ServiceItemResponse>>

    // --- Existing Upload API ---
    @Multipart
    @POST("api/Upload/image")
    suspend fun uploadImage(@Part image: okhttp3.MultipartBody.Part): BaseResponse<UploadResponse>

    // --- Fawaterak Webhooks ---
    @POST("api/fawaterak/webhooks/paid_json")
    suspend fun handlePaidWebhook(@Body request: FawaterakPaidWebhookRequest): CommonResponse

    @POST("api/fawaterak/webhooks/cancel_json")
    suspend fun handleCancelWebhook(@Body request: FawaterakCancelWebhookRequest): CommonResponse

    @POST("api/fawaterak/webhooks/failed_json")
    suspend fun handleFailedWebhook(@Body request: FawaterakFailedWebhookRequest): CommonResponse

    @GET("api/JobOrder/my-orders")
    suspend fun getMyOrders(): BaseResponse<List<JobItem>> // تم إرجاع BaseResponse لأن السيرفر يرسل كائن يحتوي على القائمة

    // 2. تجيب أوردر واحد محدد بالـ ID
    @GET("api/JobOrder/{id}")
    suspend fun getOrderById(@Path("id") id: Int): JobItem
}

data class BaseResponse<T>(
    val data: T?,
    @SerializedName("isSuccess", alternate = ["success"])
    val isSuccess: Boolean,
    val errors: List<String>? = null
)

data class WeatherForecast(
    val date: String,
    val temperatureC: Int,
    val temperatureF: Int,
    val summary: String?
)

data class FreelancerListItem(
    val id: String,
    @SerializedName("userName")
    val fullName: String,
    val jobTitle: String?,
    @SerializedName("profilePictureUrl")
    val rawImageUrl: Any?, // بنستقبلها Any عشان نهرب من مشكلة الأرقام
    val rating: Double = 0.0,
    val hourlyRate: Double?,
    val country: String? = null
) {
    // دالة بتجهز رابط الصورة وتصلحه
    val profileImageUrl: String?
        get() {
            val url = rawImageUrl as? String ?: return null
            return RetrofitClient.formatImageUrl(url)
        }
}

data class FreelancersResponse(
    val providers: List<FreelancerListItem>,
    val servicesCard: List<ServiceCardItem>? = null
)

data class ServiceCardItem(
    val serviceId: String,
    val nameService: String
)

data class ConversationItem(
    val userId: String,
    val userName: String,
    @SerializedName("userImageUrl")
    val userImage: String?,
    @SerializedName("lastMessageText")
    val lastMessage: String,
    @SerializedName("sentAt")
    val timestamp: String,
    @SerializedName("isRead")
    val isRead: Boolean,
    val unreadCount: Int = 0
)

data class ChatMessage(
    @SerializedName("ConversationId")
    val conversationId: String, // Changed from Int to String to support UUIDs
    @SerializedName("SenderId")
    val senderId: String,
    @SerializedName("Content")
    val content: String,
    @SerializedName("IsRead")
    val isRead: Boolean = false,
    @SerializedName("sentAt", alternate = ["CreatedAt", "timestamp"])
    val timestamp: String,
    val isMe: Boolean = false
)

data class SendMessageRequest(
    val receiverId: String,
    val content: String
)

data class AddServiceRequest(
    val categoryId: Int,
    val title: String,
    val description: String,
    val price: Double
)

data class NotificationItem(
    val id: Int,
    val title: String,
    val message: String,
    val type: String,
    val createdAt: String,
    val isRead: Boolean
)

data class UploadResponse(
    val imageUrl: String,
    val success: Boolean,
    @SerializedName("fileUrl")
    val fileUrl: String? = null
)

data class ReportDecisionRequest(
    val reportId: String,
    val isApproved: Boolean,
    val adminComment: String
)

data class FinalSummaryResponse(
    val id: Int,
    val summaryText: String,
    val resolution: String? = null,
    val closedAt: String? = null,
    val totalInvolvedAmount: Double? = null
)

data class ReportActionRequest(
    val reportId: String,
    val actionType: String,
    val targetUserId: String
)

data class ReportDetailsResponse(
    val id: Int,
    val title: String,
    val description: String,
    val status: String,
    val amount: Double,
    val date: String,
    val customerName: String? = null,
    val freelancerName: String? = null,
    val category: String? = null
)

data class ReportListResponse(
    val items: List<ReportItem>,
    val totalCount: Int,
    val page: Int,
    val pageSize: Int
)

data class ReportItem(
    val id: Int,
    val title: String,
    val status: String,
    val type: String,
    val date: String,
    val amount: Double? = null
)

data class ReportSummaryResponse(
    @SerializedName("totalEarnings", alternate = ["totalReports"])
    val totalEarnings: Double? = null,
    @SerializedName("completedJobs", alternate = ["resolvedReports"])
    val completedJobs: Int? = null,
    @SerializedName("ongoingJobs", alternate = ["openReports"])
    val ongoingJobs: Int? = null,
    val rating: Double? = null,
    val reviewsCount: Int? = null
)

data class ServiceItemResponse(
    val id: Int,
    val name: String
)

data class JobsResponse(
    @SerializedName("services", alternate = ["Services", "categories", "Categories"])
    val services: List<ServiceItemResponse>? = emptyList(),
    @SerializedName("jobCards", alternate = ["JobCards", "jobs", "Jobs", "jobItems", "items", "JobPosts", "jobPosts", "job_posts", "jobposts"])
    val jobCards: List<JobItem>? = emptyList()
)

data class JobItem(
    @SerializedName("id", alternate = ["Id", "jobId", "JobId"])
    val id: Int? = 0,
    @SerializedName("title", alternate = ["jobTitle", "Title", "job_title", "JobTitle"])
    val title: String? = "",
    @SerializedName("description", alternate = ["jobDescription", "Description", "job_description", "JobDescription"])
    val description: String? = "",
    @SerializedName("budgetMin", alternate = ["budget", "BudgetMin", "min_budget", "price", "Budget"])
    val budget: Any? = 0.0, // تم تغييرها لـ Any لأن السيرفر يرسلها أحياناً كـ String (e.g. "120 - 300 EGP")
    @SerializedName("budgetMax", alternate = ["BudgetMax", "max_budget", "MaxBudget"])
    val budgetMax: Double? = 0.0,
    @SerializedName("status", alternate = ["Status"])
    val status: String? = "Open",
    @SerializedName("postedDate", alternate = ["createdAt", "CreatedAt", "PostedDate", "created_at", "PostedAt", "postedTime", "PostedTime"])
    val createdAt: String? = "",
    @SerializedName("category", alternate = ["Category", "categoryName", "CategoryName", "category_name"])
    val category: String? = "General"
)

data class HomeResponse(
    val servicesCategories: List<String>? = null,
    @SerializedName("topFreelancers", alternate = ["providers", "serviceProviders", "Providers", "ServiceProviders"])
    val topFreelancers: List<FreelancerDTO>? = null,
    val featuredServices: List<ServiceDTO>? = null,
    val clientReviews: List<ClientReviewDTO>? = null,
    @SerializedName("jobCards", alternate = ["JobCards", "jobs", "Jobs", "featuredJobs", "jobPosts", "job_posts"])
    val jobCards: List<JobItem>? = null
)

data class FreelancerDTO(
    val id: String,
    @SerializedName("userName")
    val name: String,
    val jobTitle: String? = null,
    val hourlyRate: Double,
    val skills: List<String>?,
    @SerializedName("profilePictureUrl")
    val imageUrl: Any? = null,
    val rating: Double = 0.0
)

data class ClientReviewDTO(
    val clientName: String,
    val reviewText: String,
    val rating: Double,
    val jobtitle: String,
    val clientProfilePictureUrl: Any? = null
)

data class ServiceDTO(
    val title: String,
    val subtitle: String
)

// --- الترتيب النهائي المطابق للسيرفر (15 حقل) ---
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

data class SubmitOfferRequest(
    val providerServiceId: String,
    val offerAmount: Double,
    val description: String,
    val similarWorkExamplesURL: String?,
    val deadline: String,
    val attachment: List<String>?,
    val timeCommitment: Int,
    val experienceLevel: Int
)

data class OfferItem(
    val id: String,
    val jobId: String,
    val providerId: String,
    val providerName: String,
    val offerAmount: Double,
    val description: String,
    val status: String,
    val createdAt: String
)

data class JobOrderSummary(
    val orderId: String,
    val status: String,
    val totalAmount: Double,
    val freelancerName: String,
    val clientName: String
)

data class JobOrderItem(
    val id: String,
    val jobId: String,
    val title: String,
    val description: String,
    val status: String,
    val amount: Double,
    val date: String? = null,
    val category: String? = null
)

data class SubmitWorkRequest(
    val message: String,
    val attachments: List<String>?
)

data class CompleteJobOrderRequest(
    val title: String,
    val content: String,
    val rating: Int,
    val orderId: Int
)

data class AdminDashboardResponse(
    val totalUsers: Int,
    val totalServiceProviders: Int,
    val totalJobOrders: Int,
    val totalEarnings: Double,
    val pendingReports: Int,
    val activeDisputes: Int
)

data class MediaItem(
    val id: Int,
    val fileName: String,
    val contentType: String?,
    val fileExtension: String,
    val size: Long,
    val fullPath: String
)

data class ApplyJobRequest(
    val coverLetter: String,
    val bidAmount: Double,
    val estimatedDays: Int
)

data class ProposalItem(
    val id: String,
    val freelancerId: String,
    val freelancerName: String,
    val coverLetter: String,
    val bidAmount: Double,
    val estimatedDays: Int,
    val status: String,
    val createdAt: String
)

data class AddEducationRequest(
    val schoolName: String,
    val degree: String,
    val fieldOfStudy: String,
    val description: String?,
    val startDate: String,
    val endDate: String? = null
)

data class FreelancerProfileResponse(
    val userId: String,
    val fullName: String,
    val jobTitle: String?,
    val location: String?,
    val memberSince: String?,
    val rating: Double,
    @SerializedName("yearsOfExperience")
    val experienceYears: Int,
    val workingHours: String?,
    val bio: String?,
    val hourlyRate: Double,
    val skills: List<String>?,
    val portfolio: List<PortfolioItem>?,
    val education: List<EducationItem>?,
    @SerializedName("certifications")
    val certificates: List<CertificationItem>?,
    @SerializedName("experiences")
    val experience: List<ExperienceItem>?,
    val profilePictureUrl: String?,
    val coverPictureUrl: String?
)

data class PortfolioItem(
    val id: Int = 0,
    @SerializedName("projectName")
    val title: String,
    @SerializedName("description")
    val description: String? = null,
    @SerializedName("imageUrl")
    val imageUrl: String?,
    val tags: List<String>? = emptyList()
)

data class EducationItem(
    @SerializedName("institutionName")
    val schoolName: String,
    @SerializedName("specialty")
    val degree: String,
    val description: String?,
    @SerializedName("dateRange")
    val startDate: String,
    val endDate: String? = null
)

data class CertificationItem(
    @SerializedName("name")
    val title: String,
    val description: String?,
    val date: String?
)

data class ExperienceItem(
    @SerializedName("jobTitle")
    val role: String,
    val description: String?
)

data class SkillItem(
    val id: Int,
    val name: String
)

data class AddExperienceRequest(
    @SerializedName("Title", alternate = ["title", "jobTitle"]) val title: String,
    @SerializedName("CompanyName", alternate = ["companyName"]) val companyName: String,
    @SerializedName("StartDate", alternate = ["startDate"]) val startDate: String,
    @SerializedName("EndDate", alternate = ["endDate"]) val endDate: String? = null,
    @SerializedName("Description", alternate = ["description"]) val description: String? = null
)

data class UpdateSkillsRequest(
    val skillIds: List<Int>
)

data class LoginRequest(
    @SerializedName("Email")
    val email: String,
    @SerializedName("Password")
    val password: String
)

data class LoginResponse(
    val jwtToken: TokenDetail?,
    val refreshToken: TokenDetail?,
    @SerializedName("userId", alternate = ["UserId", "id", "Id", "uId", "UId"])
    val userId: String? = null
)

data class TokenDetail(
    val token: String?,
    val expireAt: Any?
)

data class RefreshTokenRequest(
    val token: String
)

data class RegisterRequest(
    @SerializedName("UserName")
    val userName: String,
    @SerializedName("Email")
    val email: String,
    @SerializedName("Password")
    val password: String,
    @SerializedName("PhoneNumber")
    val phoneNumber: String? = null,
    @SerializedName("FirstName")
    val firstName: String? = null,
    @SerializedName("LastName")
    val lastName: String? = null
)

data class RegisterResponse(
    val success: Boolean,
    val message: String? = null
)

data class ProfileResponse(
    val name: String,
    val title: String,
    val rate: String,
    val about: String
)

data class ProfileRequest(
    val name: String,
    val title: String,
    val rate: String,
    val about: String
)

data class CommonResponse(
    @SerializedName("isSuccess", alternate = ["success"])
    val success: Boolean,
    val message: String? = ""
)

data class ResendEmailRequest(
    val email: String
)

data class SetPasswordRequest(
    val email: String,
    val currentPassword: String,
    val newPassword: String
)

data class VerifyCodeRequest(
    val email: String,
    val password: String,
    val codeType: Int,
    val value: Int
)

data class SetRoleRequest(
    val userId: String,
    val newRole: String
)

data class UpdateUserStatusRequest(
    val userId: String,
    val newStatus: String
)

data class UserListItem(
    val userId: String,
    val userName: String,
    val email: String,
    val role: String,
    val status: String? = null
)

data class UpdateBasicInfoRequest(
    @SerializedName("JobTitle") val jobTitle: String,
    @SerializedName("Bio") val bio: String,
    @SerializedName("HourlyRate") val hourlyRate: Double,
    @SerializedName("ExperienceYears") val experienceYears: Int,
    @SerializedName("FacebookUrl") val facebookUrl: String? = null,
    @SerializedName("LinkedInUrl") val linkedInUrl: String? = null,
    @SerializedName("GithubUrl") val githubUrl: String? = null,
    @SerializedName("TwitterUrl") val twitterUrl: String? = null
)

data class PortfolioRequest(
    @SerializedName("projectName")
    val title: String,
    @SerializedName("description")
    val description: String,
    @SerializedName("imageUrl")
    val imageUrl: String,
    @SerializedName("projectUrl")
    val projectUrl: String? = "",
    @SerializedName("completionDate")
    val completionDate: String = "2024-01-01T00:00:00",
    val schoolName: String = "N/A",
    val degree: String = "N/A",
    val fieldOfStudy: String = "N/A",
    val company: String = "N/A",
    val startDate: String = "2024-01-01T00:00:00"
)

data class AddCertificateRequest(
    val title: String,
    val issuer: String,
    val type: String,
    val yearAcquired: Int
)

data class DisputeRequest(
    val serviceOrderId: Int,
    val type: Int,
    val amountUnderDispute: Double,
    val reasonDetails: String,
    val isRaiserCustomer: Boolean,
    val raiserConversationId: Int,
    val targetConversationId: Int
)

// --- Pay Service Request Classes ---

data class PayServiceRequest(
    val order: OrderData,
    val additionalDetails: String? = null,
    val attachments: List<String>? = null,
    val serviceId: Int
)

data class OrderData(
    val currency: String,
    val due_date: String,
    val sendEmail: Boolean,
    val cartTotal: Double,
    val customer: CustomerData,
    val cartItems: List<CartItemData>,
    val payLoad: PayloadData,
    val redirectionUrls: RedirectionUrlsData,
    val status: Int
)

data class CustomerData(
    val customer_unique_id: String? = null,
    val first_name: String,
    val last_name: String,
    val email: String? = null,
    val phone: String? = null
)

data class CartItemData(
    val name: String,
    val price: Double,
    val quantity: Int
)

data class PayloadData(
    val orderId: Int,
    val orderType: Int,
    val provider: ProviderData
)

data class ProviderData(
    val id: String,
    val username: String,
    val email: String
)

data class RedirectionUrlsData(
    val successUrl: String? = null,
    val failUrl: String? = null,
    val pendingUrl: String? = null
)

// --- Fawaterak Webhook Request Classes ---

data class FawaterakPaidWebhookRequest(
    val invoice_id: Int,
    val invoice_key: String,
    val hashKey: String,
    val payment_method: String,
    val invoice_status: String,
    val pay_load: Any? = null,
    val payload: PayloadData? = null
)

data class FawaterakCancelWebhookRequest(
    val hashKey: String,
    val referenceId: String,
    val status: String,
    val paymentMethod: String,
    val pay_load: Any? = null
)

data class FawaterakFailedWebhookRequest(
    val invoice_key: String,
    val invoice_id: Int,
    val payment_method: String,
    val hashKey: String? = null,
    val pay_load: Any? = null,
    val amount: Double,
    val paidCurrency: String? = null,
    val errorMessage: String? = null,
    val response: FawaterakGatewayResponse? = null,
    val referenceNumber: String? = null
)

data class FawaterakGatewayResponse(
    val gatewayCode: String? = null,
    val gatewayRecommendation: String? = null
)
