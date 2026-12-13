package com.example.kotlinlearning.comment.api.rest

import com.example.kotlinlearning.comment.api.dto.CreateCommentRequest
import com.example.kotlinlearning.comment.api.dto.UpdateCommentRequest
import com.example.kotlinlearning.comment.domain.Comment
import com.example.kotlinlearning.comment.domain.CommentRepository
import com.example.kotlinlearning.post.domain.Post
import com.example.kotlinlearning.post.domain.PostRepository
import com.example.kotlinlearning.user.domain.User
import com.example.kotlinlearning.user.domain.UserRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.put
import tools.jackson.databind.ObjectMapper

@SpringBootTest
@AutoConfigureMockMvc
class CommentControllerTest(
    @Autowired private val mockMvc: MockMvc,
    @Autowired private val commentRepository: CommentRepository,
    @Autowired private val postRepository: PostRepository,
    @Autowired private val userRepository: UserRepository,
    @Autowired private val objectMapper: ObjectMapper
) {

    @BeforeEach
    fun cleanUp() {
        commentRepository.deleteAll()
        postRepository.deleteAll()
        userRepository.deleteAll()
    }

    @Test
    fun `should create, list, get, update, and delete a comment`() {
        val author = userRepository.save(User(name = "Ada Lovelace", email = "ada@example.com"))
        val commenter = userRepository.save(User(name = "Grace Hopper", email = "grace@example.com"))
        val post = postRepository.save(Post(title = "Kotlin Tips", body = "Use data classes", author = author))

        val postId = requireNotNull(post.id)
        val commenterId = requireNotNull(commenter.id)

        val createPayload = objectMapper.writeValueAsString(
            CreateCommentRequest(userId = commenterId, body = "Great post!")
        )

        val createResult = mockMvc.post("/api/posts/$postId/comments") {
            contentType = MediaType.APPLICATION_JSON
            content = createPayload
        }.andExpect {
            status { isCreated() }
            jsonPath("$.body") { value("Great post!") }
            jsonPath("$.postId") { value(postId) }
            jsonPath("$.userId") { value(commenterId) }
            jsonPath("$.authorName") { value("Grace Hopper") }
        }.andReturn()

        val commentId = objectMapper.readTree(createResult.response.contentAsString).get("id").asLong()

        mockMvc.get("/api/posts/$postId/comments")
            .andExpect {
                status { isOk() }
                jsonPath("$.length()") { value(1) }
                jsonPath("$[0].id") { value(commentId) }
            }

        val updatePayload = objectMapper.writeValueAsString(
            UpdateCommentRequest(body = "Edited comment!")
        )

        mockMvc.put("/api/comments/$commentId") {
            contentType = MediaType.APPLICATION_JSON
            content = updatePayload
        }.andExpect {
            status { isOk() }
            jsonPath("$.body") { value("Edited comment!") }
        }

        mockMvc.delete("/api/comments/$commentId")
            .andExpect {
                status { isNoContent() }
            }

        mockMvc.get("/api/comments/$commentId")
            .andExpect {
                status { isNotFound() }
                jsonPath("$.status") { value(404) }
                jsonPath("$.message") { value("Comment with id $commentId not found") }
            }
    }

    @Test
    fun `should return 404 when commenting on non-existent post`() {
        val commenter = userRepository.save(User(name = "Grace Hopper", email = "grace@example.com"))
        val payload = objectMapper.writeValueAsString(
            CreateCommentRequest(userId = requireNotNull(commenter.id), body = "Hello?")
        )

        mockMvc.post("/api/posts/9999/comments") {
            contentType = MediaType.APPLICATION_JSON
            content = payload
        }.andExpect {
            status { isNotFound() }
            jsonPath("$.status") { value(404) }
            jsonPath("$.message") { value("Post with id 9999 not found") }
        }
    }
}
