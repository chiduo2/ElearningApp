package com.example.elearningapp.model

data class RegisterResponse(
    val success: Boolean,
    val message: String,
    val data: Any? = null
)
