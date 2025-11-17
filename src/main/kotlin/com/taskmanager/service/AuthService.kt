package com.taskmanager.service

import com.taskmanager.exception.UnauthorizedException
import com.taskmanager.security.JwtTokenProvider
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service

@Service
class AuthService(
    private val jwtTokenProvider: JwtTokenProvider,
    private val passwordEncoder: PasswordEncoder
) {
    // Simple in-memory user for demo purposes
    private val demoUser = mapOf(
        "username" to "demo",
        "password" to passwordEncoder.encode("password123")
    )

    fun login(username: String, password: String): String {
        if (username != demoUser["username"]) {
            throw UnauthorizedException("Invalid credentials")
        }

        if (!passwordEncoder.matches(password, demoUser["password"])) {
            throw UnauthorizedException("Invalid credentials")
        }

        return jwtTokenProvider.generateToken(username)
    }
}
