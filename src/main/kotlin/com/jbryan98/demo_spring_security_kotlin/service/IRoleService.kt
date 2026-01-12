package com.jbryan98.demo_spring_security_kotlin.service

import com.jbryan98.demo_spring_security_kotlin.controller.request.RoleRequest
import com.jbryan98.demo_spring_security_kotlin.dto.RoleDto
import com.jbryan98.demo_spring_security_kotlin.entity.Role
import jakarta.persistence.EntityNotFoundException
import org.springframework.dao.DuplicateKeyException
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import java.util.*

interface IRoleService {
    /**
     * Returns a paginated list of roles.
     * @param pageable pagination information
     * @return page of RoleDto
     */
    fun findAll(pageable: Pageable): Page<RoleDto>

    /**
     * Finds a role by its id.
     * @param id role identifier
     * @return Role entity
     * @throws EntityNotFoundException if the role does not exist
     */
    fun find(id: Long): Role

    /**
     * Finds a role by its name.
     * @param name role name
     * @return optional role
     */
    fun findByName(name: String): Optional<Role>

    /**
     * Finds a role by its id.
     * @param id role identifier
     * @return Role DTO
     * @throws EntityNotFoundException if the role does not exist
     */
    fun findDto(id: Long): RoleDto

    /**
     * Creates a new role.
     * @param request role data
     * @return created role DTO
     * @throws DuplicateKeyException if the role name already exists
     */
    fun create(request: RoleRequest): RoleDto

    /**
     * Updates an existing role.
     * @param id role identifier
     * @param request updated data
     * @return updated role DTO
     * @throws DuplicateKeyException if the role name already exists
     * @throws EntityNotFoundException if the role does not exist
     */
    fun update(id: Long, request: RoleRequest): RoleDto

    /**
     * Deletes a role if it has no users assigned.
     * @param id role identifier
     * @throws IllegalArgumentException if the role has users
     */
    fun delete(id: Long)
}