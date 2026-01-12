package com.jbryan98.demo_spring_security_kotlin.service

import com.jbryan98.demo_spring_security_kotlin.controller.request.ChangePasswordRequest
import com.jbryan98.demo_spring_security_kotlin.controller.request.UserRequest
import com.jbryan98.demo_spring_security_kotlin.dto.UserDto
import com.jbryan98.demo_spring_security_kotlin.entity.User
import com.jbryan98.demo_spring_security_kotlin.exception.BusinessException
import jakarta.persistence.EntityNotFoundException
import org.springframework.dao.DuplicateKeyException
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException

interface IUserService {
    /**
     * Returns a paginated list of users.
     * @param pageable pagination information
     * @return page of UserDto
     */
    fun findAll(pageable: Pageable): Page<UserDto>

    /**
     * Finds an user by its id.
     * @param id user identifier
     * @return User entity
     * @throws jakarta.persistence.EntityNotFoundException if the user does not exist
     */
    fun find(id: Long): User

    /**
     * Finds an user by its id.
     * @param id user identifier
     * @return User DTO
     * @throws EntityNotFoundException if the user does not exist
     */
    fun findDto(id: Long): UserDto

    /**
     * Creates a new user.
     * @param request user data
     * @return created user DTO
     * @throws DuplicateKeyException if the username already exists
     */
    fun create(request: UserRequest): UserDto

    /**
     * Updates an existing user
     * @param id user identifier
     * @param request updated data
     * @return updated user DTO
     * @throws DuplicateKeyException if the updated username already exists
     * @throws EntityNotFoundException if the user does not exist
     */
    fun update(id: Long, request: UserRequest): UserDto

    /**
     * Returns the current user authenticated
     * @return User DTO
     * @throws AuthenticationCredentialsNotFoundException if the user is not authenticated
     */
    fun findCurrentUser(): UserDto

    /**
     * Updates the password of an existing user.
     * Only ADMIN users can update the password of any user.
     * @param id user identifier
     * @param request updated data
     * @throws AccessDeniedException if a non admin user changes the password of a different user.
     * @throws BusinessException if the user is not authenticated
     */
    fun changePassword(id: Long, request: ChangePasswordRequest)

    /**
     * Deletes an user
     * @param id user identifier
     * @throws EntityNotFoundException if the user does not exist
     */
    fun delete(id: Long)
}