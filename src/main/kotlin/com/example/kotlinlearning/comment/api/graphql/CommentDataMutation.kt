package com.example.kotlinlearning.comment.api.graphql

import com.example.kotlinlearning.comment.api.dto.CommentResponse
import com.example.kotlinlearning.comment.api.dto.CreateCommentRequest
import com.example.kotlinlearning.comment.api.dto.UpdateCommentRequest
import com.example.kotlinlearning.comment.application.CommentService
import com.netflix.graphql.dgs.DgsComponent
import com.netflix.graphql.dgs.DgsMutation
import com.netflix.graphql.dgs.InputArgument
import jakarta.validation.Valid
import org.springframework.validation.annotation.Validated

@DgsComponent
@Validated
class CommentDataMutation(
    private val commentService: CommentService
) {
    @DgsMutation
    fun createComment(
        @InputArgument postId: Long,
        @Valid @InputArgument input: CreateCommentRequest
    ): CommentResponse {
        return commentService.createComment(postId, input)
    }

    @DgsMutation
    fun updateComment(
        @InputArgument id: Long,
        @Valid @InputArgument input: UpdateCommentRequest
    ): CommentResponse {
        return commentService.updateComment(id, input)
    }

    @DgsMutation
    fun deleteComment(@InputArgument id: Long): Boolean {
        commentService.deleteComment(id)
        return true
    }
}
