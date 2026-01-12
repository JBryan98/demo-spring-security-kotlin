package com.jbryan98.demo_spring_security_kotlin.repository

import com.jbryan98.demo_spring_security_kotlin.entity.User
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.EntityGraph
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface UserRepository : JpaRepository<User, Long> {
    @Query("SELECT u.id FROM User u")
    fun findAllIdsOnly(pageable: Pageable): Page<Long>

    @EntityGraph(attributePaths = ["roles"])
    fun findByIdIn(ids: Set<Long>): List<User>

    fun findByEmail(email: String): Optional<User>
    @Query("SELECT u FROM User u WHERE u._username = :username")
    fun findByUsername(username: String): Optional<User>
}