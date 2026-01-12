package com.jbryan98.demo_spring_security_kotlin.controller

import com.jbryan98.demo_spring_security_kotlin.controller.request.ChangePasswordRequest
import com.jbryan98.demo_spring_security_kotlin.controller.request.UserRequest
import com.jbryan98.demo_spring_security_kotlin.dto.UserDto
import com.jbryan98.demo_spring_security_kotlin.service.IUserService
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/users")
class UserController(
    private val service: IUserService
) {
    @GetMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    fun findAll(pageable: Pageable): ResponseEntity<Page<UserDto>> {
        return ResponseEntity.ok(service.findAll(pageable))
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN') or #id == authentication.principal.id")
    fun findById(@PathVariable id: Long): ResponseEntity<UserDto> {
        return ResponseEntity.ok(service.findDto(id))
    }

    @PostMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    fun create(@RequestBody @Valid request: @Valid UserRequest): ResponseEntity<UserDto> {
        return ResponseEntity(service.create(request), HttpStatus.CREATED)
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN') or #id == authentication.principal.id")
    fun update(@PathVariable id: Long, @RequestBody @Valid request: UserRequest): ResponseEntity<UserDto> {
        return ResponseEntity(service.update(id, request), HttpStatus.OK)
    }

    @PatchMapping("/{id}/change-password")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN') or #id == authentication.principal.id")
    fun changePassword(
        @PathVariable id: Long,
        @RequestBody @Valid request: ChangePasswordRequest
    ): ResponseEntity<Unit> {
        service.changePassword(id, request)
        return ResponseEntity.ok().build()
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    fun delete(@PathVariable id: Long): ResponseEntity<Unit> {
        service.delete(id)
        return ResponseEntity.ok().build()
    }
}