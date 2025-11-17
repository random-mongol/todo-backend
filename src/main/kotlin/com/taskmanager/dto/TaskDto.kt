package com.taskmanager.dto

import com.taskmanager.domain.Task
import com.taskmanager.domain.TaskStatus
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.LocalDateTime

data class CreateTaskRequest(
    @field:NotBlank(message = "Title is required")
    val title: String,

    @field:NotBlank(message = "Description is required")
    val description: String,

    @field:NotNull(message = "Status is required")
    val status: TaskStatus = TaskStatus.TODO,

    val tags: List<String> = emptyList()
)

data class UpdateTaskRequest(
    val title: String?,
    val description: String?,
    val status: TaskStatus?,
    val tags: List<String>?
)

data class TaskResponse(
    val id: String,
    val title: String,
    val description: String,
    val status: TaskStatus,
    val tags: List<String>,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
) {
    companion object {
        fun from(task: Task): TaskResponse {
            return TaskResponse(
                id = task.id,
                title = task.title,
                description = task.description,
                status = task.status,
                tags = task.tags,
                createdAt = task.createdAt,
                updatedAt = task.updatedAt
            )
        }
    }
}

data class LoginRequest(
    @field:NotBlank(message = "Username is required")
    val username: String,

    @field:NotBlank(message = "Password is required")
    val password: String
)

data class LoginResponse(
    val token: String,
    val username: String
)

data class ErrorResponse(
    val error: String,
    val details: List<String> = emptyList(),
    val timestamp: LocalDateTime = LocalDateTime.now()
)
