package com.example.kotlinlearning.user.api.rest

import com.example.kotlinlearning.user.api.dto.CreateUserRequest
import com.example.kotlinlearning.user.api.dto.UpdateUserRequest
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
class UserControllerTest(
    @Autowired private val mockMvc: MockMvc,
    @Autowired private val userRepository: UserRepository,
    @Autowired private val objectMapper: ObjectMapper
) {

    @BeforeEach
    fun cleanUp() {
        userRepository.deleteAll()
    }

    @Test
    fun `should create, list, get, update, and delete a user`() {
        val createPayload = objectMapper.writeValueAsString(
            CreateUserRequest(name = "Ada Lovelace", phoneNumber = "+1-555-0100", email = "Ada@Example.com")
        )

        val createResult = mockMvc.post("/api/users") {
            contentType = MediaType.APPLICATION_JSON
            content = createPayload
        }.andExpect {
            status { isCreated() }
            jsonPath("$.name") { value("Ada Lovelace") }
            jsonPath("$.phoneNumber") { value("+1-555-0100") }
            jsonPath("$.email") { value("ada@example.com") }
            jsonPath("$.id") { isNumber() }
        }.andReturn()

        val createdId = objectMapper.readTree(createResult.response.contentAsString).get("id").asLong()

        mockMvc.get("/api/users")
            .andExpect {
                status { isOk() }
                jsonPath("$.length()") { value(1) }
                jsonPath("$[0].id") { value(createdId) }
            }

        mockMvc.get("/api/users/$createdId")
            .andExpect {
                status { isOk() }
                jsonPath("$.email") { value("ada@example.com") }
            }

        val updatePayload = objectMapper.writeValueAsString(
            UpdateUserRequest(name = "Ada King", phoneNumber = "+1-555-0199", email = "ada.king@example.com")
        )

        mockMvc.put("/api/users/$createdId") {
            contentType = MediaType.APPLICATION_JSON
            content = updatePayload
        }.andExpect {
            status { isOk() }
            jsonPath("$.name") { value("Ada King") }
            jsonPath("$.phoneNumber") { value("+1-555-0199") }
            jsonPath("$.email") { value("ada.king@example.com") }
        }

        mockMvc.delete("/api/users/$createdId")
            .andExpect {
                status { isNoContent() }
            }

        mockMvc.get("/api/users/$createdId")
            .andExpect {
                status { isNotFound() }
                jsonPath("$.status") { value(404) }
                jsonPath("$.message") { value("User with id $createdId not found") }
            }
    }

    @Test
    fun `should return 400 with field errors when validation fails`() {
        val invalidPayload = """{"name": "", "email": "not-an-email"}"""

        mockMvc.post("/api/users") {
            contentType = MediaType.APPLICATION_JSON
            content = invalidPayload
        }.andExpect {
            status { isBadRequest() }
            jsonPath("$.status") { value(400) }
            jsonPath("$.message") { value("Validation failed") }
            jsonPath("$.fieldErrors.name") { exists() }
            jsonPath("$.fieldErrors.email") { exists() }
        }
    }

    @Test
    fun `should return 409 when creating a user with duplicate email`() {
        userRepository.save(User(name = "Existing", email = "taken@example.com"))

        val duplicatePayload = objectMapper.writeValueAsString(
            CreateUserRequest(name = "Another User", email = "TAKEN@example.com")
        )

        mockMvc.post("/api/users") {
            contentType = MediaType.APPLICATION_JSON
            content = duplicatePayload
        }.andExpect {
            status { isConflict() }
            jsonPath("$.status") { value(409) }
            jsonPath("$.message") { value("User with email 'taken@example.com' already exists") }
        }
    }
}
