package com.jbryan98.demo_spring_security_kotlin.repository

import com.jbryan98.demo_spring_security_kotlin.entity.Role
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface RoleRepository : JpaRepository<Role, Long> {
    fun findByName(name: String): Optional<Role>
}