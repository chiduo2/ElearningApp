package com.example.elearningapp.model

data class UploadResponse(
    val success: Boolean,
    val message: String,
    val data: UploadData? = null
)

data class UploadData(val id: Int)
