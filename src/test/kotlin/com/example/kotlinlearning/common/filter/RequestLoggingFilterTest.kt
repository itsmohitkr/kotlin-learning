package com.example.kotlinlearning.common.filter

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get

@SpringBootTest
@AutoConfigureMockMvc
class RequestLoggingFilterTest(
    @Autowired private val mockMvc: MockMvc
) {
    @Test
    fun `should generate X-Request-Id header when missing`() {
        mockMvc.get("/api/users")
            .andExpect {
                status { isOk() }
                header { exists("X-Request-Id") }
            }
    }

    @Test
    fun `should preserve incoming X-Request-Id header`() {
        mockMvc.get("/api/users") {
            header("X-Request-Id", "trace-123")
        }.andExpect {
            status { isOk() }
            header { string("X-Request-Id", "trace-123") }
        }
    }
}
