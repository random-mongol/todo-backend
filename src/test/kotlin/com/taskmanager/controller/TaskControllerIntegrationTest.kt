package com.taskmanager.controller

import com.fasterxml.jackson.databind.ObjectMapper
import com.taskmanager.domain.TaskStatus
import com.taskmanager.dto.CreateTaskRequest
import com.taskmanager.dto.LoginRequest
import com.taskmanager.dto.LoginResponse
import com.taskmanager.dto.UpdateTaskRequest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*

@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerIntegrationTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    private lateinit var authToken: String

    @BeforeEach
    fun setup() {
        // Login to get JWT token
        val loginRequest = LoginRequest(username = "demo", password = "password123")
        val result = mockMvc.perform(
            post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest))
        ).andReturn()

        val loginResponse = objectMapper.readValue(result.response.contentAsString, LoginResponse::class.java)
        authToken = loginResponse.token
    }

    @Test
    fun `should create task successfully`() {
        val createRequest = CreateTaskRequest(
            title = "Test Task",
            description = "Test Description",
            status = TaskStatus.TODO,
            tags = listOf("test", "integration")
        )

        mockMvc.perform(
            post("/api/tasks")
                .header("Authorization", "Bearer $authToken")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest))
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.title").value("Test Task"))
            .andExpect(jsonPath("$.description").value("Test Description"))
            .andExpect(jsonPath("$.status").value("TODO"))
            .andExpect(jsonPath("$.tags[0]").value("test"))
    }

    @Test
    fun `should return 401 when not authenticated`() {
        val createRequest = CreateTaskRequest(
            title = "Test Task",
            description = "Test Description"
        )

        mockMvc.perform(
            post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest))
        )
            .andExpect(status().isUnauthorized)
    }

    @Test
    fun `should get all tasks`() {
        // Create a task first
        val createRequest = CreateTaskRequest(
            title = "Task 1",
            description = "Description 1"
        )

        mockMvc.perform(
            post("/api/tasks")
                .header("Authorization", "Bearer $authToken")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest))
        )

        // Get all tasks
        mockMvc.perform(
            get("/api/tasks")
                .header("Authorization", "Bearer $authToken")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$").isArray)
    }

    @Test
    fun `should update task successfully`() {
        // Create a task
        val createRequest = CreateTaskRequest(
            title = "Original Title",
            description = "Original Description"
        )

        val createResult = mockMvc.perform(
            post("/api/tasks")
                .header("Authorization", "Bearer $authToken")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest))
        ).andReturn()

        val createdTask = objectMapper.readTree(createResult.response.contentAsString)
        val taskId = createdTask.get("id").asText()

        // Update the task
        val updateRequest = UpdateTaskRequest(
            title = "Updated Title",
            status = TaskStatus.IN_PROGRESS
        )

        mockMvc.perform(
            put("/api/tasks/$taskId")
                .header("Authorization", "Bearer $authToken")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.title").value("Updated Title"))
            .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
    }

    @Test
    fun `should filter tasks by status`() {
        // Create tasks with different statuses
        mockMvc.perform(
            post("/api/tasks")
                .header("Authorization", "Bearer $authToken")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                    CreateTaskRequest("Task 1", "Desc 1", TaskStatus.TODO)
                ))
        )

        mockMvc.perform(
            post("/api/tasks")
                .header("Authorization", "Bearer $authToken")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                    CreateTaskRequest("Task 2", "Desc 2", TaskStatus.IN_PROGRESS)
                ))
        )

        // Filter by status
        mockMvc.perform(
            get("/api/tasks?status=TODO")
                .header("Authorization", "Bearer $authToken")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[*].status").value(org.hamcrest.Matchers.everyItem(org.hamcrest.Matchers.`is`("TODO"))))
    }

    @Test
    fun `should filter tasks by search text`() {
        // Create tasks
        mockMvc.perform(
            post("/api/tasks")
                .header("Authorization", "Bearer $authToken")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                    CreateTaskRequest("Bug Fix", "Fix the login bug")
                ))
        )

        mockMvc.perform(
            post("/api/tasks")
                .header("Authorization", "Bearer $authToken")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                    CreateTaskRequest("New Feature", "Add dashboard")
                ))
        )

        // Search for "bug"
        mockMvc.perform(
            get("/api/tasks?search=bug")
                .header("Authorization", "Bearer $authToken")
        )
            .andExpect(status().isOk)
    }

    @Test
    fun `should return 404 when task not found`() {
        mockMvc.perform(
            get("/api/tasks/non-existent-id")
                .header("Authorization", "Bearer $authToken")
        )
            .andExpect(status().isNotFound)
    }

    @Test
    fun `should validate required fields`() {
        val invalidRequest = """{"title": ""}"""

        mockMvc.perform(
            post("/api/tasks")
                .header("Authorization", "Bearer $authToken")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidRequest)
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.error").value("Validation failed"))
    }
}
