package com.jbryan98.demo_spring_security_kotlin.controller

import com.jbryan98.demo_spring_security_kotlin.controller.request.RoleRequest
import com.jbryan98.demo_spring_security_kotlin.dto.RoleDto
import com.jbryan98.demo_spring_security_kotlin.service.IRoleService
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/roles")
@PreAuthorize("hasRole('ROLE_ADMIN')")
class RoleController(
    private val service: IRoleService
) {
    @GetMapping
    fun findAll(pageable: Pageable): ResponseEntity<Page<RoleDto>> {
        return ResponseEntity.ok(service.findAll(pageable))
    }

    @GetMapping("/{id}")
    fun findById(@PathVariable id: Long): ResponseEntity<RoleDto> {
        return ResponseEntity.ok(service.findDto(id))
    }

    @PostMapping
    fun create(@RequestBody @Valid request: @Valid RoleRequest): ResponseEntity<RoleDto> {
        return ResponseEntity(service.create(request), HttpStatus.CREATED)
    }

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @RequestBody @Valid request: @Valid RoleRequest): ResponseEntity<RoleDto> {
        return ResponseEntity(service.update(id, request), HttpStatus.OK)
    }

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long): ResponseEntity<Unit> {
        service.delete(id)
        return ResponseEntity.ok().build()
    }
}