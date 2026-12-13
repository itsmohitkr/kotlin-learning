package com.example.kotlinlearning.post.api.rest

import com.example.kotlinlearning.post.api.dto.CreatePostRequest
import com.example.kotlinlearning.post.api.dto.UpdatePostRequest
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
class PostControllerTest(
    @Autowired private val mockMvc: MockMvc,
    @Autowired private val postRepository: PostRepository,
    @Autowired private val userRepository: UserRepository,
    @Autowired private val objectMapper: ObjectMapper
) {

    @BeforeEach
    fun cleanUp() {
        postRepository.deleteAll()
        userRepository.deleteAll()
    }

    @Test
    fun `should create, list, get, update, and delete a post`() {
        val user = userRepository.save(User(name = "Ada Lovelace", email = "ada@example.com"))
        val userId = requireNotNull(user.id)

        val createPayload = objectMapper.writeValueAsString(
            CreatePostRequest(title = "Hello Kotlin", body = "First post content")
        )

        val createResult = mockMvc.post("/api/users/$userId/posts") {
            contentType = MediaType.APPLICATION_JSON
            content = createPayload
        }.andExpect {
            status { isCreated() }
            jsonPath("$.title") { value("Hello Kotlin") }
            jsonPath("$.body") { value("First post content") }
            jsonPath("$.userId") { value(userId) }
            jsonPath("$.authorName") { value("Ada Lovelace") }
        }.andReturn()

        val postId = objectMapper.readTree(createResult.response.contentAsString).get("id").asLong()

        mockMvc.get("/api/users/$userId/posts")
            .andExpect {
                status { isOk() }
                jsonPath("$.length()") { value(1) }
                jsonPath("$[0].id") { value(postId) }
            }

        mockMvc.get("/api/posts/$postId")
            .andExpect {
                status { isOk() }
                jsonPath("$.title") { value("Hello Kotlin") }
            }

        val updatePayload = objectMapper.writeValueAsString(
            UpdatePostRequest(title = "Updated Title", body = "Updated content")
        )

        mockMvc.put("/api/posts/$postId") {
            contentType = MediaType.APPLICATION_JSON
            content = updatePayload
        }.andExpect {
            status { isOk() }
            jsonPath("$.title") { value("Updated Title") }
            jsonPath("$.body") { value("Updated content") }
        }

        mockMvc.delete("/api/posts/$postId")
            .andExpect {
                status { isNoContent() }
            }

        mockMvc.get("/api/posts/$postId")
            .andExpect {
                status { isNotFound() }
                jsonPath("$.status") { value(404) }
                jsonPath("$.message") { value("Post with id $postId not found") }
            }
    }

    @Test
    fun `should return 404 when creating a post for non-existent user`() {
        val payload = objectMapper.writeValueAsString(
            CreatePostRequest(title = "Orphan Post", body = "Should fail")
        )

        mockMvc.post("/api/users/9999/posts") {
            contentType = MediaType.APPLICATION_JSON
            content = payload
        }.andExpect {
            status { isNotFound() }
            jsonPath("$.status") { value(404) }
            jsonPath("$.message") { value("User with id 9999 not found") }
        }
    }
}
