package com.example.elearningapp.model

data class LoginResponse(
    val success: Boolean,
    val message: String,
    val data: LoginData? = null
)

data class LoginData(
    val token: String,
    val user: User
)
