package com.example.kotlinlearning.user.api.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.Instant

data class CreateUserRequest(
    @field:NotBlank(message = "Name is required")
    @field:Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    val name: String,

    @field:Size(max = 20, message = "Phone number must be at most 20 characters")
    val phoneNumber: String? = null,

    @field:NotBlank(message = "Email is required")
    @field:Email(message = "Email must be a valid email address")
    @field:Size(max = 150, message = "Email must be at most 150 characters")
    val email: String
)

data class UpdateUserRequest(
    @field:NotBlank(message = "Name is required")
    @field:Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    val name: String,

    @field:Size(max = 20, message = "Phone number must be at most 20 characters")
    val phoneNumber: String? = null,

    @field:NotBlank(message = "Email is required")
    @field:Email(message = "Email must be a valid email address")
    @field:Size(max = 150, message = "Email must be at most 150 characters")
    val email: String
)

data class UserResponse(
    val id: Long,
    val name: String,
    val phoneNumber: String?,
    val email: String,
    val createdAt: Instant,
    val updatedAt: Instant
)
