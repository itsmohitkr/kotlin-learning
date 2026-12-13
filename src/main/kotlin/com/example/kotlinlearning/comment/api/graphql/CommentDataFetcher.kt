package com.example.kotlinlearning.comment.api.graphql

import com.example.kotlinlearning.comment.api.dto.CommentResponse
import com.example.kotlinlearning.comment.application.CommentService
import com.netflix.graphql.dgs.DgsComponent
import com.netflix.graphql.dgs.DgsQuery
import com.netflix.graphql.dgs.InputArgument

@DgsComponent
class CommentDataFetcher(
    private val commentService: CommentService
) {
    @DgsQuery
    fun commentsByPost(@InputArgument postId: Long): List<CommentResponse> {
        return commentService.listByPost(postId)
    }

    @DgsQuery
    fun comment(@InputArgument id: Long): CommentResponse {
        return commentService.getComment(id)
    }
}
