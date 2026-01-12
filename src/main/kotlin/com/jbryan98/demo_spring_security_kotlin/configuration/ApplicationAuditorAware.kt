package com.jbryan98.demo_spring_security_kotlin.configuration

import com.jbryan98.demo_spring_security_kotlin.entity.User
import org.springframework.data.domain.AuditorAware
import org.springframework.security.authentication.AnonymousAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import java.util.*

class ApplicationAuditorAware : AuditorAware<String> {
    override fun getCurrentAuditor(): Optional<String> {
        val authentication = SecurityContextHolder.getContext().authentication
        // Scheduled jobs, batch processes, async tasks
        if (authentication == null) {
            return Optional.of("SYSTEM")
        }
        // Unauthenticated user
        if (!authentication.isAuthenticated || authentication is AnonymousAuthenticationToken) {
            return Optional.of("ANONYMOUS")
        }
        val principal = authentication.principal as User
        return Optional.ofNullable(principal.username)
    }
}