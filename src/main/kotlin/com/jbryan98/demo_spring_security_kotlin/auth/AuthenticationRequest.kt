package com.jbryan98.demo_spring_security_kotlin.auth

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern

data class AuthenticationRequest(
    @field:NotBlank(message = "Username is mandatory")
    val username: String,

    @field:NotBlank(message = "Password is mandatory")
    @field:Pattern(
        regexp = "^(?=.*?[A-Z])(?=.*?[a-z])(?=.*?[0-9])(?=.*?[#?!@$%^&*-]).{8,}$",
        message = "Password must be at least 8 characters long and include at least one uppercase letter, one lowercase letter, one number, and one special character."
    )
    val password: String
) {
    // Exclude password in logging
    override fun toString(): String {
        return "AuthenticationRequest(username='$username')"
    }
}