package com.jbryan98.demo_spring_security_kotlin.security

import com.jbryan98.demo_spring_security_kotlin.repository.UserRepository
import org.slf4j.LoggerFactory
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service

@Service
class UserDetailsServiceImpl(
    private val repository: UserRepository
) : UserDetailsService {
    private val logger = LoggerFactory.getLogger(this::class.java)

    /**
     * This method is called by Spring Security during authentication
     * @param username the username identifying the user whose data is required.
     * @return UserDetails containing user information and authorities
     * @throws UsernameNotFoundException if the user does not exist
     */
    override fun loadUserByUsername(username: String): UserDetails {
        logger.info("loadUserByUsername username $username")
        return repository
            .findByUsername(username)
            .orElseThrow { UsernameNotFoundException("User with username '$username' not found") }
    }
}