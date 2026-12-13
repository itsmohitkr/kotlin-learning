package com.example.kotlinlearning.comment.api.dto

import com.example.kotlinlearning.comment.domain.Comment
import com.example.kotlinlearning.user.domain.User
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import java.time.Instant

data class CreateCommentRequest(
    @field:NotNull(message = "User id is required")
    @field:Positive(message = "User id must be positive")
    val userId: Long,

    @field:NotBlank(message = "Comment body is required")
    val body: String
)

data class UpdateCommentRequest(
    @field:NotBlank(message = "Comment body is required")
    val body: String
)

data class CommentResponse(
    val id: Long,
    val body: String,
    val postId: Long,
    val userId: Long,
    val authorName: String,
    val createdAt: Instant,
    val updatedAt: Instant
)
