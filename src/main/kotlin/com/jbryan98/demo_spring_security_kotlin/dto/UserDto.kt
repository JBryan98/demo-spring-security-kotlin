package com.jbryan98.demo_spring_security_kotlin.dto

data class UserDto(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val email: String,
    val username: String,
    val fullName: String,
    val admin: Boolean,
    val roles: List<RoleDto>
) {
}