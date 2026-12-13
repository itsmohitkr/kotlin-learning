package com.example.kotlinlearning.post.domain

import org.springframework.data.jpa.repository.JpaRepository

interface PostRepository : JpaRepository<Post, Long> {
    fun findByAuthorId(authorId: Long): List<Post>
}
