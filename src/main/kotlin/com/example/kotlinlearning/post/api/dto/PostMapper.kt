package com.example.kotlinlearning.post.api.dto

import com.example.kotlinlearning.post.domain.Post
import org.mapstruct.Mapper
import org.mapstruct.Mapping

@Mapper(componentModel = "spring")
interface PostMapper {
    @Mapping(source = "author.id", target = "userId")
    @Mapping(source = "author.name", target = "authorName")
    fun entityToResponse(post: Post): PostResponse
}
