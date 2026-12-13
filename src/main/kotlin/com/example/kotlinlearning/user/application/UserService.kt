package com.example.kotlinlearning.user.application

import com.example.kotlinlearning.common.exception.ConflictException
import com.example.kotlinlearning.common.exception.ResourceNotFoundException
import com.example.kotlinlearning.user.api.dto.CreateUserRequest
import com.example.kotlinlearning.user.api.dto.UpdateUserRequest
import com.example.kotlinlearning.user.api.dto.UserMapper
import com.example.kotlinlearning.user.api.dto.UserResponse
import com.example.kotlinlearning.user.domain.User
import com.example.kotlinlearning.user.domain.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class UserService(
    private val repository: UserRepository,
    private val userMapper: UserMapper
) {
    fun listUsers(): List<UserResponse> {
        return repository.findAll().map { user -> userMapper.entityToResponse(user) }
    }

    fun getUser(id: Long): UserResponse {
        return userMapper.entityToResponse(findEntity(id))
    }

    @Transactional
    fun createUser(request: CreateUserRequest): UserResponse {
        val normalizedEmail = request.email.trim().lowercase()
        if (repository.existsByEmail(normalizedEmail)) {
            throw ConflictException("User with email '$normalizedEmail' already exists")
        }
        val saved = repository.save(
            User(
                name = request.name.trim(),
                phoneNumber = request.phoneNumber?.trim(),
                email = normalizedEmail
            )
        )
        return userMapper.entityToResponse(saved)
    }

    @Transactional
    fun updateUser(id: Long, request: UpdateUserRequest): UserResponse {
        val existing = findEntity(id)
        val normalizedEmail = request.email.trim().lowercase()
        if (existing.email != normalizedEmail && repository.existsByEmail(normalizedEmail)) {
            throw ConflictException("User with email '$normalizedEmail' already exists")
        }
        existing.name = request.name.trim()
        existing.phoneNumber = request.phoneNumber?.trim()
        existing.email = normalizedEmail
        return userMapper.entityToResponse(repository.save(existing))
    }

    @Transactional
    fun deleteUser(id: Long) {
        if (!repository.existsById(id)) {
            throw ResourceNotFoundException("User", id)
        }
        repository.deleteById(id)
    }

    private fun findEntity(id: Long): User {
        return repository.findById(id).orElseThrow { ResourceNotFoundException("User", id) }
    }
}
