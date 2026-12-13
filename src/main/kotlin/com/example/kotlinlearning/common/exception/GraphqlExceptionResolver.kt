package com.example.kotlinlearning.common.exception

import graphql.GraphQLError
import graphql.GraphqlErrorBuilder
import graphql.schema.DataFetchingEnvironment
import jakarta.validation.ConstraintViolationException
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter
import org.springframework.graphql.execution.ErrorType
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Component

@Component
class GraphqlExceptionResolver : DataFetcherExceptionResolverAdapter() {

    override fun resolveToSingleError(
        ex: Throwable,
        env: DataFetchingEnvironment
    ): GraphQLError? {
        if (ex is ApiException) {
            val errorType = when (ex.status) {
                HttpStatus.NOT_FOUND -> ErrorType.NOT_FOUND
                HttpStatus.CONFLICT, HttpStatus.BAD_REQUEST -> ErrorType.BAD_REQUEST
                else -> ErrorType.INTERNAL_ERROR
            }
            return GraphqlErrorBuilder.newError()
                .errorType(errorType)
                .message(ex.message)
                .path(env.executionStepInfo.path)
                .location(env.field.sourceLocation)
                .build()
        }

        if (ex is ConstraintViolationException) {
            val message = ex.constraintViolations.joinToString("; ") { violation ->
                violation.message
            }
            return GraphqlErrorBuilder.newError()
                .errorType(ErrorType.BAD_REQUEST)
                .message(message)
                .path(env.executionStepInfo.path)
                .location(env.field.sourceLocation)
                .build()
        }

        return null
    }
}
