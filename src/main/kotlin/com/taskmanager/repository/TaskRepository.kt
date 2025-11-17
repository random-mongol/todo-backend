package com.taskmanager.repository

import com.taskmanager.domain.Task
import com.taskmanager.domain.TaskStatus
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Repository
import java.time.LocalDateTime
import java.util.concurrent.ConcurrentHashMap

@Repository
class TaskRepository {
    private val logger = LoggerFactory.getLogger(TaskRepository::class.java)
    private val tasks = ConcurrentHashMap<String, Task>()

    fun save(task: Task): Task {
        tasks[task.id] = task
        logger.info("Task saved: id=${task.id}, title=${task.title}")
        return task
    }

    fun findById(id: String): Task? {
        return tasks[id]
    }

    fun findAll(): List<Task> {
        return tasks.values.toList()
    }

    fun findByUserId(userId: String): List<Task> {
        return tasks.values.filter { it.userId == userId }
    }

    fun delete(id: String): Boolean {
        val removed = tasks.remove(id)
        if (removed != null) {
            logger.info("Task deleted: id=$id")
        }
        return removed != null
    }

    fun existsById(id: String): Boolean {
        return tasks.containsKey(id)
    }

    fun filter(
        userId: String,
        status: TaskStatus? = null,
        searchText: String? = null,
        createdAfter: LocalDateTime? = null,
        createdBefore: LocalDateTime? = null
    ): List<Task> {
        return tasks.values
            .filter { it.userId == userId }
            .filter { task ->
                status?.let { task.status == it } ?: true
            }
            .filter { task ->
                searchText?.let { search ->
                    val lowerSearch = search.lowercase()
                    task.title.lowercase().contains(lowerSearch) ||
                            task.description.lowercase().contains(lowerSearch) ||
                            task.tags.any { tag -> tag.lowercase().contains(lowerSearch) }
                } ?: true
            }
            .filter { task ->
                createdAfter?.let { task.createdAt.isAfter(it) || task.createdAt.isEqual(it) } ?: true
            }
            .filter { task ->
                createdBefore?.let { task.createdAt.isBefore(it) || task.createdAt.isEqual(it) } ?: true
            }
    }
}
