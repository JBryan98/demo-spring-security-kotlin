package com.jbryan98.demo_spring_security_kotlin.mapper

import com.jbryan98.demo_spring_security_kotlin.controller.request.UserRequest
import com.jbryan98.demo_spring_security_kotlin.dto.UserDto
import com.jbryan98.demo_spring_security_kotlin.entity.User

fun User.toDto(): UserDto {
    return UserDto(
        id = this.id,
        firstName = this.firstName,
        lastName = this.lastName,
        email = this.email,
        username = this.username,
        fullName = this.getFullName(),
        admin = this.isAdmin(),
        roles = this.roles.map { it.toDto() }
    )
}

fun UserDto.toEntity(): User {
    return User(
        id = this.id,
        firstName = this.firstName,
        lastName = this.lastName,
        email = this.email,
        _username = this.username,
        roles = this.roles.map { it.toEntity() }.toMutableSet()
    )
}

fun UserRequest.toEntity(): User {
    return User(
        firstName = this.firstName,
        lastName = this.lastName,
        email = this.email,
        _username = this.username,
        _password = this.password,
    )
}

fun User.update(request: UserRequest) {
    this.firstName = request.firstName
    this.lastName = request.lastName
    this.email = request.email
    this._username = request.username
}