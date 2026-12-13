package com.example.kotlinlearning.post.application

import com.example.kotlinlearning.common.exception.ResourceNotFoundException
import com.example.kotlinlearning.post.api.dto.CreatePostRequest
import com.example.kotlinlearning.post.api.dto.PostMapper
import com.example.kotlinlearning.post.api.dto.PostResponse
import com.example.kotlinlearning.post.api.dto.UpdatePostRequest
import com.example.kotlinlearning.post.domain.Post
import com.example.kotlinlearning.post.domain.PostRepository
import com.example.kotlinlearning.user.domain.User
import com.example.kotlinlearning.user.domain.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class PostService(
    private val postRepository: PostRepository,
    private val userRepository: UserRepository,
    private val postMapper: PostMapper
) {
    fun listPosts(userId: Long? = null): List<PostResponse> {
        val posts = if (userId != null) {
            if (!userRepository.existsById(userId)) {
                throw ResourceNotFoundException("User", userId)
            }
            postRepository.findByAuthorId(userId)
        } else {
            postRepository.findAll()
        }
        return posts.map { post -> postMapper.entityToResponse(post) }
    }

    fun getPost(id: Long): PostResponse {
        return postMapper.entityToResponse(findEntity(id))
    }

    @Transactional
    fun createPost(userId: Long, request: CreatePostRequest): PostResponse {
        val author = userRepository.findById(userId).orElseThrow {
            ResourceNotFoundException("User", userId)
        }
        val saved = postRepository.save(
            Post(
                title = request.title.trim(),
                body = request.body.trim(),
                author = author
            )
        )
        return postMapper.entityToResponse(saved)
    }

    @Transactional
    fun updatePost(id: Long, request: UpdatePostRequest): PostResponse {
        val existing = findEntity(id)
        existing.title = request.title.trim()
        existing.body = request.body.trim()
        return postMapper.entityToResponse(postRepository.save(existing))
    }

    @Transactional
    fun deletePost(id: Long) {
        if (!postRepository.existsById(id)) {
            throw ResourceNotFoundException("Post", id)
        }
        postRepository.deleteById(id)
    }

    private fun findEntity(id: Long): Post {
        return postRepository.findById(id).orElseThrow {
            ResourceNotFoundException("Post", id)
        }
    }
}
