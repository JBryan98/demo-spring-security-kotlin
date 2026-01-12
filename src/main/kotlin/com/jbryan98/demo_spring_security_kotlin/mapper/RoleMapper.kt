package com.jbryan98.demo_spring_security_kotlin.mapper

import com.jbryan98.demo_spring_security_kotlin.controller.request.RoleRequest
import com.jbryan98.demo_spring_security_kotlin.dto.RoleDto
import com.jbryan98.demo_spring_security_kotlin.entity.Role

fun Role.toDto(): RoleDto {
    return RoleDto(
        id = this.id,
        name = this.name
    )
}

fun RoleDto.toEntity(): Role {
    return Role(
        id = this.id,
        name = this.name
    )
}

fun RoleRequest.toEntity(): Role {
    return Role(name = this.name)
}

fun Role.update(request: RoleRequest) {
    this.name = request.name
}