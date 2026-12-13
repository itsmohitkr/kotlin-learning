package com.example.kotlinlearning.post.api.graphql

import com.example.kotlinlearning.post.api.dto.CreatePostRequest
import com.example.kotlinlearning.post.api.dto.PostResponse
import com.example.kotlinlearning.post.api.dto.UpdatePostRequest
import com.example.kotlinlearning.post.application.PostService
import com.netflix.graphql.dgs.DgsComponent
import com.netflix.graphql.dgs.DgsMutation
import com.netflix.graphql.dgs.InputArgument
import jakarta.validation.Valid
import org.springframework.validation.annotation.Validated

@DgsComponent
@Validated
class PostDataMutation(
    private val postService: PostService
) {
    @DgsMutation
    fun createPost(
        @InputArgument userId: Long,
        @Valid @InputArgument input: CreatePostRequest
    ): PostResponse {
        return postService.createPost(userId, input)
    }

    @DgsMutation
    fun updatePost(
        @InputArgument id: Long,
        @Valid @InputArgument input: UpdatePostRequest
    ): PostResponse {
        return postService.updatePost(id, input)
    }

    @DgsMutation
    fun deletePost(@InputArgument id: Long): Boolean {
        postService.deletePost(id)
        return true
    }
}
