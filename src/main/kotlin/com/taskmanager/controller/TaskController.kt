package com.taskmanager.controller

import com.taskmanager.domain.TaskStatus
import com.taskmanager.dto.CreateTaskRequest
import com.taskmanager.dto.TaskResponse
import com.taskmanager.dto.UpdateTaskRequest
import com.taskmanager.service.TaskService
import jakarta.validation.Valid
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.*
import java.time.LocalDateTime

@RestController
@RequestMapping("/api/tasks")
class TaskController(
    private val taskService: TaskService
) {

    @PostMapping
    fun createTask(
        @Valid @RequestBody request: CreateTaskRequest,
        authentication: Authentication
    ): ResponseEntity<TaskResponse> {
        val username = authentication.principal as String
        val task = taskService.createTask(request, username)
        return ResponseEntity.status(HttpStatus.CREATED).body(TaskResponse.from(task))
    }

    @GetMapping
    fun getTasks(
        authentication: Authentication,
        @RequestParam(required = false) status: TaskStatus?,
        @RequestParam(required = false) search: String?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) createdAfter: LocalDateTime?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) createdBefore: LocalDateTime?
    ): ResponseEntity<List<TaskResponse>> {
        val username = authentication.principal as String

        val tasks = if (status != null || search != null || createdAfter != null || createdBefore != null) {
            taskService.filterTasks(
                userId = username,
                status = status,
                searchText = search,
                createdAfter = createdAfter,
                createdBefore = createdBefore
            )
        } else {
            taskService.getAllTasks(username)
        }

        return ResponseEntity.ok(tasks.map { TaskResponse.from(it) })
    }

    @GetMapping("/{id}")
    fun getTask(
        @PathVariable id: String,
        authentication: Authentication
    ): ResponseEntity<TaskResponse> {
        val username = authentication.principal as String
        val task = taskService.getTaskById(id, username)
        return ResponseEntity.ok(TaskResponse.from(task))
    }

    @PutMapping("/{id}")
    fun updateTask(
        @PathVariable id: String,
        @Valid @RequestBody request: UpdateTaskRequest,
        authentication: Authentication
    ): ResponseEntity<TaskResponse> {
        val username = authentication.principal as String
        val task = taskService.updateTask(id, request, username)
        return ResponseEntity.ok(TaskResponse.from(task))
    }

    @DeleteMapping("/{id}")
    fun deleteTask(
        @PathVariable id: String,
        authentication: Authentication
    ): ResponseEntity<Void> {
        val username = authentication.principal as String
        taskService.deleteTask(id, username)
        return ResponseEntity.noContent().build()
    }
}
