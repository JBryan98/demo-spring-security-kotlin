package com.jbryan98.demo_spring_security_kotlin.security

import com.jbryan98.demo_spring_security_kotlin.configuration.ApplicationAuditorAware
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.domain.AuditorAware
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.ProviderManager
import org.springframework.security.authentication.dao.DaoAuthenticationProvider
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder

@Configuration
class BeansConfig(
    private val userDetailsService: UserDetailsService,
) {
    /**
     * This bean is responsible for handling authentication.
     * It uses a DaoAuthenticationProvider to authenticate users
     */
    @Bean
    fun authenticationManager(): AuthenticationManager {
        // Authentication provider that retrieves user details from a data source
        val authProvider = DaoAuthenticationProvider(userDetailsService)
        authProvider.setPasswordEncoder(passwordEncoder())
        // ProviderManager delegates authentication to the configured provider
        return ProviderManager(authProvider)
    }


    /**
     * This bean is used to hash and verify passwords.
     * BCrypt is the recommended algorithm in Spring Security
     */
    @Bean
    fun passwordEncoder(): PasswordEncoder {
        return BCryptPasswordEncoder()
    }


    /**
     * This bean is used by Spring Data JPA Auditing
     * It provides the current authenticated user for @CreatedBy and @LastModifiedBy annotations
     */
    @Bean
    fun auditorAware(): AuditorAware<String> {
        return ApplicationAuditorAware()
    }
}