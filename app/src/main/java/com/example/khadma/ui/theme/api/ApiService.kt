/*package com.example.khadma.api
import com.example.khadma.ui.theme.home.Education
import com.example.khadma.ui.theme.home.Certificate
import com.example.khadma.ui.theme.home.Experience
import retrofit2.http.*

interface ApiService {
    @GET("profile")
    suspend fun getProfile(): ProfileResponse

    @POST("profile/update")
    suspend fun updateProfile(@Body profile: ProfileRequest): CommonResponse
}

data class ProfileResponse(
    val name: String,
    val title: String,
    val rate: String,
    val about: String,
    val education: List<Education>,
    val certificates: List<Certificate>,
    val experience: List<Experience>
)

data class ProfileRequest(
    val name: String,
    val title: String,
    val rate: String,
    val about: String
)

data class CommonResponse(
    val success: Boolean,
    val message: String
)
*/