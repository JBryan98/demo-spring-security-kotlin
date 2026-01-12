package com.jbryan98.demo_spring_security_kotlin.security

import com.jbryan98.demo_spring_security_kotlin.exception.ErrorCode
import com.jbryan98.demo_spring_security_kotlin.exception.ErrorCode.EXPIRED_JWT
import com.jbryan98.demo_spring_security_kotlin.exception.ErrorCode.INVALID_JWT
import com.jbryan98.demo_spring_security_kotlin.exception.ErrorCode.USER_NOT_FOUND
import com.jbryan98.demo_spring_security_kotlin.exception.ErrorResponse
import io.jsonwebtoken.ExpiredJwtException
import io.jsonwebtoken.JwtException
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import jakarta.servlet.http.HttpServletResponse.SC_UNAUTHORIZED
import org.slf4j.LoggerFactory
import org.springframework.http.HttpHeaders.AUTHORIZATION
import org.springframework.http.MediaType.APPLICATION_JSON_VALUE
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource
import org.springframework.stereotype.Service
import org.springframework.web.filter.OncePerRequestFilter
import tools.jackson.databind.ObjectMapper

@Service
class JwtFilter(
    private val jwtService: JwtService,
    private val userDetailsService: UserDetailsService
) : OncePerRequestFilter() {
    private val logger = LoggerFactory.getLogger(this::class.java)

    /**
     * This filter is executed once per request.
     * It validates the JWT token and sets the authentication
     * in the SecurityContext if the token is valid.
     */
    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        // Skip JWT validation for authentication endpoints
        if (request.servletPath.startsWith("/auth/")) {
            filterChain.doFilter(request, response)
            return
        }
        val authHeader = request.getHeader(AUTHORIZATION)

        // If there is no Authorization header, or it does not start with "Bearer ",
        // continue the filter chain without authentication
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response)
            return
        }

        val jwt = authHeader.substring(7)
        try {
            val username = jwtService.extractUsername(jwt)
            if (SecurityContextHolder.getContext().authentication == null) {
                // Load the user from the database
                val userDetails = userDetailsService.loadUserByUsername(username)
                if (jwtService.isTokenValid(jwt, userDetails)) {
                    val authToken = UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.authorities
                    )
                    // Attach request details (IP, session, etc.)
                    authToken.details = WebAuthenticationDetailsSource().buildDetails(request)
                    // Set authentication in the SecurityContext
                    SecurityContextHolder.getContext().authentication = authToken
                }
            }
        } catch (ex: UsernameNotFoundException) {
            writeJwtErrorResponse(response, USER_NOT_FOUND)
            return
        } catch (ex: ExpiredJwtException) {
            writeJwtErrorResponse(response, EXPIRED_JWT)
        } catch (ex: JwtException) {
            writeJwtErrorResponse(response, INVALID_JWT)
            return
        }
        filterChain.doFilter(request, response)
    }

    private fun writeJwtErrorResponse(response: HttpServletResponse, error: ErrorCode) {
        response.status = SC_UNAUTHORIZED
        response.contentType = APPLICATION_JSON_VALUE
        val body = ErrorResponse(
            title = error.title,
            error = error.name,
            detail = error.defaultMessage
        )
        ObjectMapper().writeValue(response.writer, body)
    }
}