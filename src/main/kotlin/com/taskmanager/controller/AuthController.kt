package com.taskmanager.controller

import com.taskmanager.dto.LoginRequest
import com.taskmanager.dto.LoginResponse
import com.taskmanager.service.AuthService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/auth")
class AuthController(
    private val authService: AuthService
) {

    @PostMapping("/login")
    fun login(@Valid @RequestBody request: LoginRequest): ResponseEntity<LoginResponse> {
        val token = authService.login(request.username, request.password)
        return ResponseEntity.ok(LoginResponse(token = token, username = request.username))
    }
}
