package com.example.elearningapp.data.remote

import com.example.elearningapp.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.*

interface ElearningApi {

    @POST("auth/login.php")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    @POST("auth/register.php")
    suspend fun register(@Body body: RegisterRequest): RegisterResponse


    @GET("videos/list.php")
    suspend fun listVideos(@Header("Authorization") auth: String): VideosResponse

    @Multipart
    @POST("videos/upload.php")
    suspend fun uploadVideo(
        @Header("Authorization") auth: String,
        @Part("title") title: RequestBody,
        @Part("description") description: RequestBody,
        @Part video: MultipartBody.Part
    ): UploadResponse
}
