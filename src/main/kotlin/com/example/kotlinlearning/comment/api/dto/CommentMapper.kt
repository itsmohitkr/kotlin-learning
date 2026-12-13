package com.example.kotlinlearning.comment.api.dto

import com.example.kotlinlearning.comment.domain.Comment
import org.mapstruct.Mapper
import org.mapstruct.Mapping

@Mapper(componentModel = "spring")
interface CommentMapper {
    @Mapping(source = "post.id", target = "postId")
    @Mapping(source = "author.id", target = "userId")
    @Mapping(source = "author.name", target = "authorName")
    fun entityToResponse(comment: Comment): CommentResponse
}
