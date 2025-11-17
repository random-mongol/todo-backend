package com.taskmanager.service

import com.taskmanager.domain.Task
import com.taskmanager.domain.TaskStatus
import com.taskmanager.dto.CreateTaskRequest
import com.taskmanager.dto.UpdateTaskRequest
import com.taskmanager.exception.ResourceNotFoundException
import com.taskmanager.repository.TaskRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class TaskService(
    private val taskRepository: TaskRepository
) {
    private val logger = LoggerFactory.getLogger(TaskService::class.java)

    fun createTask(request: CreateTaskRequest, userId: String): Task {
        val task = Task(
            title = request.title,
            description = request.description,
            status = request.status,
            tags = request.tags,
            userId = userId
        )
        logger.info("Creating new task for user: $userId")
        return taskRepository.save(task)
    }

    fun getTaskById(id: String, userId: String): Task {
        val task = taskRepository.findById(id)
            ?: throw ResourceNotFoundException("Task not found with id: $id")

        if (task.userId != userId) {
            throw ResourceNotFoundException("Task not found with id: $id")
        }

        return task
    }

    fun getAllTasks(userId: String): List<Task> {
        return taskRepository.findByUserId(userId)
    }

    fun updateTask(id: String, request: UpdateTaskRequest, userId: String): Task {
        val existingTask = getTaskById(id, userId)

        val updatedTask = existingTask.copy(
            title = request.title ?: existingTask.title,
            description = request.description ?: existingTask.description,
            status = request.status ?: existingTask.status,
            tags = request.tags ?: existingTask.tags,
            updatedAt = LocalDateTime.now()
        )

        logger.info("Updating task: id=$id, user=$userId")
        return taskRepository.save(updatedTask)
    }

    fun deleteTask(id: String, userId: String) {
        val task = getTaskById(id, userId)
        taskRepository.delete(id)
        logger.info("Deleted task: id=$id")
    }

    fun filterTasks(
        userId: String,
        status: TaskStatus? = null,
        searchText: String? = null,
        createdAfter: LocalDateTime? = null,
        createdBefore: LocalDateTime? = null
    ): List<Task> {
        return taskRepository.filter(
            userId = userId,
            status = status,
            searchText = searchText,
            createdAfter = createdAfter,
            createdBefore = createdBefore
        )
    }
}
