package com.jbryan98.demo_spring_security_kotlin.controller.request

import jakarta.validation.constraints.Pattern

data class RoleRequest(
    @field:Pattern(
        regexp = "^ROLE_[A-Z0-9]+(_[A-Z0-9]+)*$",
        message = "Role name must start with 'ROLE_' and contain only uppercase letters and underscores"
    )
    val name: String
) {
}