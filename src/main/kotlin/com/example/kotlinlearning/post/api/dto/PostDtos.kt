package com.example.kotlinlearning.post.api.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.Instant

data class CreatePostRequest(
    @field:NotBlank(message = "Title is required")
    @field:Size(min = 2, max = 200, message = "Title must be between 2 and 200 characters")
    val title: String,

    @field:NotBlank(message = "Body is required")
    val body: String
)

data class UpdatePostRequest(
    @field:NotBlank(message = "Title is required")
    @field:Size(min = 2, max = 200, message = "Title must be between 2 and 200 characters")
    val title: String,

    @field:NotBlank(message = "Body is required")
    val body: String
)

data class PostResponse(
    val id: Long,
    val title: String,
    val body: String,
    val userId: Long,
    val authorName: String,
    val createdAt: Instant,
    val updatedAt: Instant
)
