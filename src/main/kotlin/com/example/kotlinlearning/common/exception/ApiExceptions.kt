package com.example.kotlinlearning.common.exception

import org.springframework.http.HttpStatus

abstract class ApiException(
    val status: HttpStatus,
    override val message: String
) : RuntimeException(message)

class ResourceNotFoundException(resource: String, id: Any) :
    ApiException(HttpStatus.NOT_FOUND, "$resource with id $id not found")

class ConflictException(message: String) :
    ApiException(HttpStatus.CONFLICT, message)
