package com.example.kotlinlearning.post.api.graphql

import com.example.kotlinlearning.comment.api.dto.CommentResponse
import com.example.kotlinlearning.comment.application.CommentService
import com.example.kotlinlearning.post.api.dto.PostResponse
import com.example.kotlinlearning.post.application.PostService
import com.example.kotlinlearning.post.domain.Post
import com.netflix.graphql.dgs.DgsComponent
import com.netflix.graphql.dgs.DgsData
import com.netflix.graphql.dgs.DgsDataFetchingEnvironment
import com.netflix.graphql.dgs.DgsQuery
import com.netflix.graphql.dgs.InputArgument

@DgsComponent
class PostDataFetcher(
    private val postService: PostService,
    private val commentService: CommentService
) {
    @DgsQuery
    fun posts(@InputArgument userId: Long?): List<PostResponse> {
        return postService.listPosts(userId)
    }

    @DgsQuery
    fun post(@InputArgument id: Long): PostResponse {
        return postService.getPost(id)
    }

    @DgsData(parentType = "Post", field = "comments")
    fun comments(dfe: DgsDataFetchingEnvironment): List<CommentResponse> {
        val post = requireNotNull(dfe.getSource<PostResponse>()) { "Post source is required" }
        return commentService.listByPost(post.id)
    }
}
