package com.example.kotlinlearning.user.api.graphql

import com.example.kotlinlearning.post.api.dto.PostResponse
import com.example.kotlinlearning.post.application.PostService
import com.example.kotlinlearning.user.api.dto.UserResponse
import com.example.kotlinlearning.user.application.UserService
import com.example.kotlinlearning.user.domain.User
import com.netflix.graphql.dgs.DgsComponent
import com.netflix.graphql.dgs.DgsData
import com.netflix.graphql.dgs.DgsDataFetchingEnvironment
import com.netflix.graphql.dgs.DgsQuery
import com.netflix.graphql.dgs.InputArgument

@DgsComponent
class UserDataFetcher(
    private val userService: UserService,
    private val postService: PostService
) {
    @DgsQuery
    fun users(): List<UserResponse> {
        return userService.listUsers()
    }

    @DgsQuery
    fun user(@InputArgument id: Long): UserResponse {
        return userService.getUser(id)
    }

    @DgsData(parentType = "User", field = "posts")
    fun posts(dfe: DgsDataFetchingEnvironment): List<PostResponse> {
        val user = requireNotNull(dfe.getSource<UserResponse>()) { "User source is required" }
        return postService.listPosts(user.id)
    }
}
