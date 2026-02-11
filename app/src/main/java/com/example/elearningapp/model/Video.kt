package com.example.elearningapp.model

data class Video(
    val id: Int,
    val title: String,
    val description: String? = null,
    val thumbnail_url: String? = null,
    val video_url: String
)
