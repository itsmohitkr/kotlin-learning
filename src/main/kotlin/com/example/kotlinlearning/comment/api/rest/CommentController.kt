package com.example.kotlinlearning.comment.api.rest

import com.example.kotlinlearning.comment.api.dto.CommentResponse
import com.example.kotlinlearning.comment.api.dto.CreateCommentRequest
import com.example.kotlinlearning.comment.api.dto.UpdateCommentRequest
import com.example.kotlinlearning.comment.application.CommentService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api")
class CommentController(
    private val commentService: CommentService
) {
    @GetMapping("/posts/{postId}/comments")
    fun listByPost(@PathVariable postId: Long): ResponseEntity<List<CommentResponse>> {
        return ResponseEntity.ok(commentService.listByPost(postId))
    }

    @GetMapping("/comments/{id}")
    fun getById(@PathVariable id: Long): ResponseEntity<CommentResponse> {
        return ResponseEntity.ok(commentService.getComment(id))
    }

    @PostMapping("/posts/{postId}/comments")
    fun create(
        @PathVariable postId: Long,
        @Valid @RequestBody request: CreateCommentRequest
    ): ResponseEntity<CommentResponse> {
        return ResponseEntity.status(HttpStatus.CREATED).body(commentService.createComment(postId, request))
    }

    @PutMapping("/comments/{id}")
    fun update(
        @PathVariable id: Long,
        @Valid @RequestBody request: UpdateCommentRequest
    ): ResponseEntity<CommentResponse> {
        return ResponseEntity.ok(commentService.updateComment(id, request))
    }

    @DeleteMapping("/comments/{id}")
    fun delete(@PathVariable id: Long): ResponseEntity<Void> {
        commentService.deleteComment(id)
        return ResponseEntity.noContent().build()
    }
}
