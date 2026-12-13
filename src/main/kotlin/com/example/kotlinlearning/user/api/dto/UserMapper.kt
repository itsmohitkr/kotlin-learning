package com.example.kotlinlearning.user.api.dto

import com.example.kotlinlearning.user.domain.User
import org.mapstruct.Mapper

@Mapper(componentModel = "spring")
interface UserMapper {
    fun entityToResponse(user: User): UserResponse
}
