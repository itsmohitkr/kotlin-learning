package com.example.kotlinlearning.post.api.rest

import com.example.kotlinlearning.post.api.dto.CreatePostRequest
import com.example.kotlinlearning.post.api.dto.PostResponse
import com.example.kotlinlearning.post.api.dto.UpdatePostRequest
import com.example.kotlinlearning.post.application.PostService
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
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api")
class PostController(
    private val postService: PostService
) {
    @GetMapping("/posts")
    fun list(@RequestParam(required = false) userId: Long?): ResponseEntity<List<PostResponse>> {
        return ResponseEntity.ok(postService.listPosts(userId))
    }

    @GetMapping("/users/{userId}/posts")
    fun listByUser(@PathVariable userId: Long): ResponseEntity<List<PostResponse>> {
        return ResponseEntity.ok(postService.listPosts(userId))
    }

    @GetMapping("/posts/{id}")
    fun getById(@PathVariable id: Long): ResponseEntity<PostResponse> {
        return ResponseEntity.ok(postService.getPost(id))
    }

    @PostMapping("/users/{userId}/posts")
    fun create(
        @PathVariable userId: Long,
        @Valid @RequestBody request: CreatePostRequest
    ): ResponseEntity<PostResponse> {
        return ResponseEntity.status(HttpStatus.CREATED).body(postService.createPost(userId, request))
    }

    @PutMapping("/posts/{id}")
    fun update(
        @PathVariable id: Long,
        @Valid @RequestBody request: UpdatePostRequest
    ): ResponseEntity<PostResponse> {
        return ResponseEntity.ok(postService.updatePost(id, request))
    }

    @DeleteMapping("/posts/{id}")
    fun delete(@PathVariable id: Long): ResponseEntity<Void> {
        postService.deletePost(id)
        return ResponseEntity.noContent().build()
    }
}
