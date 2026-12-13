package com.example.kotlinlearning.graphql

import com.example.kotlinlearning.comment.domain.CommentRepository
import com.example.kotlinlearning.post.domain.PostRepository
import com.example.kotlinlearning.user.domain.User
import com.example.kotlinlearning.user.domain.UserRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.graphql.ExecutionGraphQlService
import org.springframework.graphql.execution.ErrorType
import org.springframework.graphql.test.tester.ExecutionGraphQlServiceTester

@SpringBootTest
class GraphqlApiTest(
    @Autowired private val executionGraphQlService: ExecutionGraphQlService,
    @Autowired private val commentRepository: CommentRepository,
    @Autowired private val postRepository: PostRepository,
    @Autowired private val userRepository: UserRepository
) {
    private val graphQlTester = ExecutionGraphQlServiceTester.builder(executionGraphQlService).build()

    @BeforeEach
    fun cleanUp() {
        commentRepository.deleteAll()
        postRepository.deleteAll()
        userRepository.deleteAll()
    }

    @Test
    fun `should create user, post, comment and query nested fields`() {
        val userId = graphQlTester.document(
            """
            mutation {
                createUser(input: { name: "Ada Lovelace", email: "ada@example.com" }) {
                    id
                    name
                    email
                }
            }
            """.trimIndent()
        )
            .execute()
            .path("createUser.name").entity(String::class.java).isEqualTo("Ada Lovelace")
            .path("createUser.id").entity(String::class.java).get()

        val postId = graphQlTester.document(
            """
            mutation CreatePost(${'$'}userId: ID!) {
                createPost(userId: ${'$'}userId, input: { title: "GraphQL in Kotlin", body: "Works great" }) {
                    id
                    title
                    authorName
                }
            }
            """.trimIndent()
        )
            .variable("userId", userId)
            .execute()
            .path("createPost.title").entity(String::class.java).isEqualTo("GraphQL in Kotlin")
            .path("createPost.id").entity(String::class.java).get()

        graphQlTester.document(
            """
            mutation CreateComment(${'$'}postId: ID!, ${'$'}userId: ID!) {
                createComment(postId: ${'$'}postId, input: { userId: ${'$'}userId, body: "Nice post!" }) {
                    id
                    body
                    authorName
                }
            }
            """.trimIndent()
        )
            .variable("postId", postId)
            .variable("userId", userId)
            .execute()
            .path("createComment.body").entity(String::class.java).isEqualTo("Nice post!")

        graphQlTester.document(
            """
            query GetUserWithNestedData(${'$'}id: ID!) {
                user(id: ${'$'}id) {
                    name
                    posts {
                        title
                        comments {
                            body
                            authorName
                        }
                    }
                }
            }
            """.trimIndent()
        )
            .variable("id", userId)
            .execute()
            .path("user.name").entity(String::class.java).isEqualTo("Ada Lovelace")
            .path("user.posts[0].title").entity(String::class.java).isEqualTo("GraphQL in Kotlin")
            .path("user.posts[0].comments[0].body").entity(String::class.java).isEqualTo("Nice post!")
    }

    @Test
    fun `should return NOT_FOUND error when user does not exist`() {
        graphQlTester.document(
            """
            query {
                user(id: 9999) {
                    id
                    name
                }
            }
            """.trimIndent()
        )
            .execute()
            .errors()
            .satisfy { errors ->
                assert(errors.size == 1)
                assert(errors[0].errorType == ErrorType.NOT_FOUND)
                assert(errors[0].message == "User with id 9999 not found")
            }
    }

    @Test
    fun `should return BAD_REQUEST error when mutation input fails validation`() {
        graphQlTester.document(
            """
            mutation {
                createUser(input: { name: "", email: "not-an-email" }) {
                    id
                    name
                }
            }
            """.trimIndent()
        )
            .execute()
            .errors()
            .satisfy { errors ->
                assert(errors.size == 1)
                assert(errors[0].errorType == ErrorType.BAD_REQUEST)
            }
    }
}
