package com.example.rubikscube.auth

data class AuthToken(
    val username: String,
    val role: String,
    val accessToken: String,
    val refreshToken: String
)
