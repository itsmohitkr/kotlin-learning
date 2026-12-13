package com.example.kotlinlearning.comment.application

import com.example.kotlinlearning.comment.api.dto.CommentMapper
import com.example.kotlinlearning.comment.api.dto.CommentResponse
import com.example.kotlinlearning.comment.api.dto.CreateCommentRequest
import com.example.kotlinlearning.comment.api.dto.UpdateCommentRequest
import com.example.kotlinlearning.comment.domain.Comment
import com.example.kotlinlearning.comment.domain.CommentRepository
import com.example.kotlinlearning.common.exception.ResourceNotFoundException
import com.example.kotlinlearning.post.domain.Post
import com.example.kotlinlearning.post.domain.PostRepository
import com.example.kotlinlearning.user.domain.User
import com.example.kotlinlearning.user.domain.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class CommentService(
    private val commentRepository: CommentRepository,
    private val postRepository: PostRepository,
    private val userRepository: UserRepository,
    private val commentMapper: CommentMapper
) {
    fun listByPost(postId: Long): List<CommentResponse> {
        if (!postRepository.existsById(postId)) {
            throw ResourceNotFoundException("Post", postId)
        }
        return commentRepository.findByPostId(postId).map { comment ->
            commentMapper.entityToResponse(comment)
        }
    }

    fun getComment(id: Long): CommentResponse {
        return commentMapper.entityToResponse(findEntity(id))
    }

    @Transactional
    fun createComment(postId: Long, request: CreateCommentRequest): CommentResponse {
        val post = postRepository.findById(postId).orElseThrow {
            ResourceNotFoundException("Post", postId)
        }
        val author = userRepository.findById(request.userId).orElseThrow {
            ResourceNotFoundException("User", request.userId)
        }
        val saved = commentRepository.save(
            Comment(
                body = request.body.trim(),
                post = post,
                author = author
            )
        )
        return commentMapper.entityToResponse(saved)
    }

    @Transactional
    fun updateComment(id: Long, request: UpdateCommentRequest): CommentResponse {
        val existing = findEntity(id)
        existing.body = request.body.trim()
        return commentMapper.entityToResponse(commentRepository.save(existing))
    }

    @Transactional
    fun deleteComment(id: Long) {
        if (!commentRepository.existsById(id)) {
            throw ResourceNotFoundException("Comment", id)
        }
        commentRepository.deleteById(id)
    }

    private fun findEntity(id: Long): Comment {
        return commentRepository.findById(id).orElseThrow {
            ResourceNotFoundException("Comment", id)
        }
    }
}
