package com.jbryan98.demo_spring_security_kotlin.auth

import com.jbryan98.demo_spring_security_kotlin.entity.User
import com.jbryan98.demo_spring_security_kotlin.security.JwtService
import org.slf4j.LoggerFactory
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.stereotype.Service

@Service
class AuthenticationService(
    private val authenticationManager: AuthenticationManager,
    private val jwtService: JwtService
) {
    private val logger = LoggerFactory.getLogger(this.javaClass)

    fun authenticate(request: AuthenticationRequest): AuthenticationResponse {
        logger.info("authenticate request $request")
        val auth = authenticationManager.authenticate(
            UsernamePasswordAuthenticationToken(
                request.username,
                request.password
            )
        )
        val claims = mutableMapOf<String, Any>()
        val user = auth.principal as User
        claims["username"] = user.username
        val jwt = jwtService.generateToken(claims, user)
        return AuthenticationResponse(jwt)
    }
}