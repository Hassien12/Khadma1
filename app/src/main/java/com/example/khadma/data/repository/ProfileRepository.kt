package com.example.khadma.data.repository

import com.example.khadma.data.local.CachedProfile
import com.example.khadma.data.local.ProfileDao
import com.example.khadma.ui.theme.api.*
import okhttp3.MultipartBody
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRepository @Inject constructor(
    private val apiService: ApiService,
    private val profileDao: ProfileDao
) {
    suspend fun getProfile(userId: String, isMe: Boolean): BaseResponse<FreelancerProfileResponse> {
        return try {
            val response = apiService.getFreelancerProfile(userId)
            if (response.isSuccess && response.data != null && isMe) {
                // Cache my own profile for offline use
                profileDao.insertProfile(response.data.toCachedProfile())
            }
            response
        } catch (e: Exception) {
            // If network fails and it's me, try local cache
            if (isMe) {
                val cached = profileDao.getProfile(userId)
                if (cached != null) {
                    return BaseResponse(data = cached.toResponse(), isSuccess = true, errors = null)
                }
            }
            throw e
        }
    }

    suspend fun updateBasicInfo(request: UpdateBasicInfoRequest): CommonResponse {
        return apiService.updateBasicInfo(request)
    }

    suspend fun uploadImage(body: MultipartBody.Part): BaseResponse<UploadResponse> {
        return apiService.uploadImage(body)
    }

    suspend fun addEducation(request: AddEducationRequest): CommonResponse = apiService.addEducation(request)
    suspend fun addExperience(request: AddExperienceRequest): CommonResponse = apiService.addExperience(request)
    suspend fun updateSkills(request: UpdateSkillsRequest): CommonResponse = apiService.updateSkills(request)
    suspend fun addPortfolioItem(request: PortfolioRequest): BaseResponse<CommonResponse> = apiService.addPortfolioItem(request)
    suspend fun updatePortfolioItem(id: Int, request: PortfolioRequest): BaseResponse<CommonResponse> = apiService.updatePortfolioItem(id, request)
    suspend fun deletePortfolioItem(id: Int): BaseResponse<CommonResponse> = apiService.deletePortfolioItem(id)
    suspend fun addCertificate(request: AddCertificateRequest): BaseResponse<CommonResponse> = apiService.addCertificate(request)

    // Helper extensions
    private fun FreelancerProfileResponse.toCachedProfile(): CachedProfile {
        return CachedProfile(
            userId = this.userId,
            fullName = this.fullName,
            jobTitle = this.jobTitle,
            rating = this.rating ?: 0.0,
            bio = this.bio,
            profilePictureUrl = this.profilePictureUrl
        )
    }

    private fun CachedProfile.toResponse(): FreelancerProfileResponse {
        return FreelancerProfileResponse(
            userId = this.userId,
            fullName = this.fullName,
            jobTitle = this.jobTitle,
            location = null,
            memberSince = null,
            rating = this.rating,
            experienceYears = 0,
            workingHours = null,
            bio = this.bio,
            hourlyRate = 0.0,
            skills = null,
            portfolio = null,
            education = null,
            certificates = null,
            experience = null,
            profilePictureUrl = this.profilePictureUrl,
            coverPictureUrl = null
        )
    }
}
