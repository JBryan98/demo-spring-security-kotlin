package com.jbryan98.demo_spring_security_kotlin.security

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy.STATELESS
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
class SecurityConfig(
    private val jwtFilter: JwtFilter
) {
    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            //Allows external clients like React or Angular
            .cors { }
            // No needed, no session management, no cookies, rest api stateless
            .csrf { it.disable() }
            .authorizeHttpRequests { req ->
                req.requestMatchers(
                    "/auth/**",
                ).permitAll().anyRequest().authenticated()
            }
            // Each request has a jwt token, api doesnt create user session.
            .sessionManagement { it.sessionCreationPolicy(STATELESS) }
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter::class.java)

        return http.build()
    }
}