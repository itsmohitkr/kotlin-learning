package com.example.kotlinlearning.user.api.graphql

import com.example.kotlinlearning.user.api.dto.CreateUserRequest
import com.example.kotlinlearning.user.api.dto.UpdateUserRequest
import com.example.kotlinlearning.user.api.dto.UserResponse
import com.example.kotlinlearning.user.application.UserService
import com.netflix.graphql.dgs.DgsComponent
import com.netflix.graphql.dgs.DgsMutation
import com.netflix.graphql.dgs.InputArgument
import jakarta.validation.Valid
import org.springframework.validation.annotation.Validated

@DgsComponent
@Validated
class UserDataMutation(
    private val userService: UserService
) {
    @DgsMutation
    fun createUser(@Valid @InputArgument input: CreateUserRequest): UserResponse {
        return userService.createUser(input)
    }

    @DgsMutation
    fun updateUser(
        @InputArgument id: Long,
        @Valid @InputArgument input: UpdateUserRequest
    ): UserResponse {
        return userService.updateUser(id, input)
    }

    @DgsMutation
    fun deleteUser(@InputArgument id: Long): Boolean {
        userService.deleteUser(id)
        return true
    }
}
