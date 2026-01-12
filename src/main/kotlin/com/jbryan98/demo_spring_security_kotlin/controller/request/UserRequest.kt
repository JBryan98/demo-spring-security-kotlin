package com.jbryan98.demo_spring_security_kotlin.controller.request

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.Pattern

data class UserRequest(
    @field:NotBlank(message = "First name is mandatory")
    val firstName: String,

    @field:NotBlank(message = "Last name is mandatory")
    val lastName: String,

    @field:NotBlank(message = "Email is mandatory")
    @field:Email(message = "Email is incorrect")
    val email: String,

    @field:NotBlank(message = "Username is mandatory")
    val username: String,

    @field:NotBlank(message = "Password is mandatory")
    @field:Pattern(
        regexp = "^(?=.*?[A-Z])(?=.*?[a-z])(?=.*?[0-9])(?=.*?[#?!@$%^&*-]).{8,}$",
        message = "Password must be at least 8 characters long and include at least one uppercase letter, one lowercase letter, one number, and one special character."
    )
    val password: String,

    @field:NotEmpty(message = "You should provide at least one role id in the array")
    val roleIds: Set<Long>,
) {
    // Exclude password in logging
    override fun toString(): String {
        return "UserRequest(firstName='$firstName', lastName='$lastName', email='$email', username='$username', roleIds=$roleIds)"
    }
}