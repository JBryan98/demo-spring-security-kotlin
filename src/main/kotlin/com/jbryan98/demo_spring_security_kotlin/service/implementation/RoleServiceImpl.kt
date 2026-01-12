package com.jbryan98.demo_spring_security_kotlin.service.implementation

import com.jbryan98.demo_spring_security_kotlin.controller.request.RoleRequest
import com.jbryan98.demo_spring_security_kotlin.dto.RoleDto
import com.jbryan98.demo_spring_security_kotlin.entity.Role
import com.jbryan98.demo_spring_security_kotlin.exception.BusinessException
import com.jbryan98.demo_spring_security_kotlin.mapper.toDto
import com.jbryan98.demo_spring_security_kotlin.mapper.toEntity
import com.jbryan98.demo_spring_security_kotlin.mapper.update
import com.jbryan98.demo_spring_security_kotlin.repository.RoleRepository
import com.jbryan98.demo_spring_security_kotlin.service.IRoleService
import jakarta.persistence.EntityNotFoundException
import org.slf4j.LoggerFactory
import org.springframework.dao.DuplicateKeyException
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
@Transactional
class RoleServiceImpl(
    private val repository: RoleRepository,
) : IRoleService {
    private val logger = LoggerFactory.getLogger(this.javaClass)

    override fun findAll(pageable: Pageable): Page<RoleDto> {
        logger.info("findAll pageable $pageable")
        return repository.findAll(pageable).map { it.toDto() }
    }

    override fun find(id: Long): Role {
        logger.info("find id $id")
        return repository.findById(id).orElseThrow { EntityNotFoundException("Role not found with id '$id'.") }
    }

    override fun findByName(name: String): Optional<Role> {
        logger.info("findByName name $name")
        return repository.findByName(name)
    }

    override fun findDto(id: Long): RoleDto {
        logger.info("findDto id $id")
        return find(id).toDto()
    }

    override fun create(request: RoleRequest): RoleDto {
        logger.info("create request $request")
        validateUqName(request.name)
        val role = repository.save(request.toEntity())
        return role.toDto()
    }

    override fun update(id: Long, request: RoleRequest): RoleDto {
        logger.info("update id $id request: $request")
        val role = find(id)
        if (role.name != request.name) {
            validateUqName(request.name)
        }
        role.update(request)
        repository.save(role)
        return role.toDto()
    }


    override fun delete(id: Long) {
        logger.info("delete id $id")
        val role = find(id)
        if (role.users.isNotEmpty()) {
            throw BusinessException("Can't delete this role because it has one or more associated users.")
        }
        repository.delete(role)
    }

    private fun validateUqName(name: String) {
        logger.info("validateUqName name $name")
        val optRole = findByName(name)
        if (optRole.isPresent) {
            throw DuplicateKeyException("The role with name '$name' already exists.")
        }
    }
}