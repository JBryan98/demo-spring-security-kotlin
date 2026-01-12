package com.jbryan98.demo_spring_security_kotlin.exception

import com.fasterxml.jackson.annotation.JsonInclude

@JsonInclude(JsonInclude.Include.NON_NULL)
class ErrorResponse(
    /**
     * Short, human-readable summary of the problem
     * Intended for end users and UI display
     * Example: "Authentication failed"
     */
    val title: String,

    /**
     * Application-specific error code.
     * Example: "BAD_CREDENTIALS", "DUPLICATE_KEY"
     */
    val error: String,

    /**
     * Human-readable explanation of the error
     * This field should NOT expose sensitive or internal details
     * Example: "Invalid username or password"
     */
    val detail: String? = null,

    /**
     * Validation errors grouped by field name.
     * Used mainly for 400 Bad Requests responses when input validation fails.
     * Example:
     * {
     *   "email": ["must not be blank", "must be a valid email address"],
     *   "password": ["must be at least 8 characters long"]
     * }
     */
    val validationErrors: MutableMap<String, MutableList<String>>? = null
) {
}