package com.jbryan98.demo_spring_security_kotlin.exception

import com.jbryan98.demo_spring_security_kotlin.exception.ErrorCode.ACCESS_DENIED
import com.jbryan98.demo_spring_security_kotlin.exception.ErrorCode.BAD_CREDENTIALS
import com.jbryan98.demo_spring_security_kotlin.exception.ErrorCode.BUSINESS_RULE_VIOLATION
import com.jbryan98.demo_spring_security_kotlin.exception.ErrorCode.DUPLICATE_KEY
import com.jbryan98.demo_spring_security_kotlin.exception.ErrorCode.ENTITY_NOT_FOUND
import com.jbryan98.demo_spring_security_kotlin.exception.ErrorCode.INTERNAL_SERVER_ERROR
import com.jbryan98.demo_spring_security_kotlin.exception.ErrorCode.METHOD_ARGUMENT_NOT_VALID
import jakarta.persistence.EntityNotFoundException
import org.springframework.dao.DuplicateKeyException
import org.springframework.http.ResponseEntity
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleMethodArgumentNotValidException(ex: MethodArgumentNotValidException): ResponseEntity<ErrorResponse> {
        val fields = mutableMapOf<String, MutableList<String>>()
        ex.bindingResult.fieldErrors.forEach { errorField ->
            val fieldName = errorField.field
            val message = errorField.defaultMessage
            fields
                .getOrPut(fieldName) { mutableListOf() }
                .add(message ?: "Unknown error")
        }
        return ResponseEntity(
            ErrorResponse(
                title = METHOD_ARGUMENT_NOT_VALID.title,
                error = METHOD_ARGUMENT_NOT_VALID.name,
                validationErrors = fields
            ),
            METHOD_ARGUMENT_NOT_VALID.status
        )
    }

    @ExceptionHandler(BusinessException::class)
    fun handleBusinessException(ex: BusinessException): ResponseEntity<ErrorResponse> {
        return ResponseEntity(
            ErrorResponse(
                title = BUSINESS_RULE_VIOLATION.title,
                error = BUSINESS_RULE_VIOLATION.name,
                detail = ex.message
            ),
            BUSINESS_RULE_VIOLATION.status
        )
    }

    @ExceptionHandler(DuplicateKeyException::class)
    fun handleDuplicateKeyException(ex: DuplicateKeyException): ResponseEntity<ErrorResponse> {
        return ResponseEntity(
            ErrorResponse(
                title = DUPLICATE_KEY.title,
                error = DUPLICATE_KEY.name,
                detail = ex.message
            ),
            DUPLICATE_KEY.status
        )
    }

    @ExceptionHandler(EntityNotFoundException::class)
    fun handleEntityNotFoundException(ex: EntityNotFoundException): ResponseEntity<ErrorResponse> {
        return ResponseEntity(
            ErrorResponse(
                title = ENTITY_NOT_FOUND.title,
                error = ENTITY_NOT_FOUND.name,
                detail = ex.message
            ),
            ENTITY_NOT_FOUND.status
        )
    }

    @ExceptionHandler(BadCredentialsException::class)
    fun handleBadCredentialsException(ex: BadCredentialsException): ResponseEntity<ErrorResponse> {
        return ResponseEntity(
            ErrorResponse(
                title = BAD_CREDENTIALS.title,
                error = BAD_CREDENTIALS.name,
                detail = BAD_CREDENTIALS.defaultMessage
            ),
            BAD_CREDENTIALS.status
        )
    }

    @ExceptionHandler(AccessDeniedException::class)
    fun handleAccessDeniedException(ex: AccessDeniedException): ResponseEntity<ErrorResponse> {
        return ResponseEntity(
            ErrorResponse(
                title = ACCESS_DENIED.title,
                error = ACCESS_DENIED.name,
                detail = ex.message
            ),
            ACCESS_DENIED.status
        )
    }

    @ExceptionHandler(RuntimeException::class)
    fun handleRuntimeException(ex: RuntimeException): ResponseEntity<ErrorResponse> {
        return ResponseEntity(
            ErrorResponse(
                title = INTERNAL_SERVER_ERROR.title,
                error = INTERNAL_SERVER_ERROR.name,
                detail = INTERNAL_SERVER_ERROR.defaultMessage,
            ),
            INTERNAL_SERVER_ERROR.status
        )
    }
}