package com.jbryan98.demo_spring_security_kotlin.service.implementation

import com.jbryan98.demo_spring_security_kotlin.controller.request.ChangePasswordRequest
import com.jbryan98.demo_spring_security_kotlin.controller.request.UserRequest
import com.jbryan98.demo_spring_security_kotlin.dto.UserDto
import com.jbryan98.demo_spring_security_kotlin.entity.User
import com.jbryan98.demo_spring_security_kotlin.exception.BusinessException
import com.jbryan98.demo_spring_security_kotlin.mapper.toDto
import com.jbryan98.demo_spring_security_kotlin.mapper.toEntity
import com.jbryan98.demo_spring_security_kotlin.mapper.update
import com.jbryan98.demo_spring_security_kotlin.repository.UserRepository
import com.jbryan98.demo_spring_security_kotlin.service.IRoleService
import com.jbryan98.demo_spring_security_kotlin.service.IUserService
import jakarta.persistence.EntityNotFoundException
import org.slf4j.LoggerFactory
import org.springframework.dao.DuplicateKeyException
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.authentication.AnonymousAuthenticationToken
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import java.util.*

@Service
class UserServiceImpl(
    private val repository: UserRepository,
    private val roleService: IRoleService,
    private val passwordEncoder: PasswordEncoder
) : IUserService {
    private val logger = LoggerFactory.getLogger(this.javaClass)

    override fun findAll(pageable: Pageable): Page<UserDto> {
        logger.info("findAll pageable $pageable")
        val userPageOfIds = repository.findAllIdsOnly(pageable)
        val userIds = userPageOfIds.content.toSet()
        val users = repository.findByIdIn(userIds)
        return PageImpl(users.map { it.toDto() }, pageable, userPageOfIds.totalElements)
    }

    override fun find(id: Long): User {
        logger.info("find id $id")
        return repository
            .findById(id)
            .orElseThrow { EntityNotFoundException("User not found with id '$id'.") }
    }

    override fun findDto(id: Long): UserDto {
        logger.info("findDto id $id")
        return find(id).toDto()
    }

    override fun create(request: UserRequest): UserDto {
        logger.info("create request $request")
        validateUqUsername(request.username)
        validateUqEmail(request.email)
        val user = request.toEntity()
        populateUserRoles(user, request.roleIds)
        user._password = passwordEncoder.encode(request.password)!!
        repository.save(user)
        return user.toDto()
    }

    override fun update(
        id: Long,
        request: UserRequest
    ): UserDto {
        logger.info("update id $id request $request")
        val user = find(id)
        if (user.username != request.username) {
            validateUqUsername(request.username)
        }
        if (user.email != request.email) {
            validateUqEmail(request.email)
        }
        user.update(request)
        // Only admin users can update roles
        if (user.isAdmin()) {
            populateUserRoles(user, request.roleIds)
        }
        repository.save(user)
        return user.toDto()
    }

    override fun findCurrentUser(): UserDto {
        logger.info("findCurrentUser")
        val authentication = SecurityContextHolder.getContext().authentication
        if (authentication == null || !authentication.isAuthenticated || authentication is AnonymousAuthenticationToken) {
            throw AuthenticationCredentialsNotFoundException("User is not authenticated")
        }
        val user = authentication.principal as User
        logger.info("found user $user")
        return user.toDto()
    }

    override fun changePassword(id: Long, request: ChangePasswordRequest) {
        logger.info("changePassword id $id request $request")
        val currentUser = findCurrentUser()
        if (!currentUser.admin && currentUser.id != id) {
            throw AccessDeniedException("You are not allowed to change this password.")
        }
        val user = find(id)
        if (passwordEncoder.matches(request.newPassword, user.password)) {
            throw BusinessException("New password must be different from the current password.")
        }
        user._password = passwordEncoder.encode(request.newPassword)!!
        repository.save(user)
    }

    override fun delete(id: Long) {
        logger.info("delete id $id")
        val user = find(id)
        repository.delete(user)
    }

    private fun populateUserRoles(user: User, roleIds: Set<Long>) {
        logger.info("populateUserRoles $roleIds")
        user.roles = roleIds
            .map { roleService.find(it) }
            .toMutableSet()
    }

    private fun findByUsername(username: String): Optional<User> {
        logger.info("findByUsername username $username")
        return repository.findByUsername(username)
    }

    private fun findByEmail(email: String): Optional<User> {
        logger.info("findByEmail email $email")
        return repository.findByEmail(email)
    }

    private fun validateUqUsername(username: String) {
        logger.info("validateUqUsername {}", username)
        val optUser: Optional<User> = findByUsername(username)
        if (optUser.isPresent) {
            throw DuplicateKeyException("This username is already taken")
        }
    }

    private fun validateUqEmail(email: String) {
        logger.info("validateUqEmail email {}", email)
        val optUser: Optional<User> = findByEmail(email)
        if (optUser.isPresent) {
            throw DuplicateKeyException("This email is already taken")
        }
    }
}