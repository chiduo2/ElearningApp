package com.example.elearningapp.model

data class VideosResponse(
    val success: Boolean,
    val message: String? = null,
    val data: List<Video> = emptyList()
)
