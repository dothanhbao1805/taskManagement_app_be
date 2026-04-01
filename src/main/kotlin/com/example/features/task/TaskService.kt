package com.example.features.task

import com.example.models.Task
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.javatime.datetime
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.LocalDateTime

object TaskService {

    // Chỉ lấy task chưa bị xóa
    fun getAll(userId: Int, page: Int, limit: Int, isDone: Boolean?): List<Task> {
        return transaction {
            TaskTable.selectAll()
                .where {
                    (TaskTable.userId eq userId) and
                            (TaskTable.deletedAt.isNull()) and
                            if (isDone != null) (TaskTable.isDone eq isDone) else Op.TRUE
                }
                .limit(limit, offset = ((page - 1) * limit).toLong())
                .map { it.toTask() }
        }
    }

    fun getById(id: Int, userId: Int): Task? {
        return transaction {
            TaskTable.selectAll()
                .where {
                    (TaskTable.id eq id) and
                            (TaskTable.userId eq userId) and
                            (TaskTable.deletedAt.isNull())
                }
                .singleOrNull()?.toTask()
        }
    }

    fun create(title: String, description: String, userId: Int): Task {
        val id = transaction {
            TaskTable.insert {
                it[TaskTable.title]       = title
                it[TaskTable.description] = description
                it[TaskTable.userId]      = userId
            } get TaskTable.id
        }
        return Task(id = id, title = title, description = description, userId = userId)
    }

    fun update(id: Int, userId: Int, title: String, description: String, isDone: Boolean): Boolean {
        val updated = transaction {
            TaskTable.update({
                (TaskTable.id eq id) and
                        (TaskTable.userId eq userId) and
                        (TaskTable.deletedAt.isNull())
            }) {
                it[TaskTable.title]       = title
                it[TaskTable.description] = description
                it[TaskTable.isDone]      = isDone
            }
        }
        return updated > 0
    }

    // Soft delete — chỉ set deletedAt, không xóa thật
    fun delete(id: Int, userId: Int): Boolean {
        val updated = transaction {
            TaskTable.update({
                (TaskTable.id eq id) and
                        (TaskTable.userId eq userId) and
                        (TaskTable.deletedAt.isNull())
            }) {
                it[TaskTable.deletedAt] = LocalDateTime.now()
            }
        }
        return updated > 0
    }

    // Restore — set deletedAt về null
    fun restore(id: Int, userId: Int): Boolean {
        val updated = transaction {
            TaskTable.update({
                (TaskTable.id eq id) and
                        (TaskTable.userId eq userId) and
                        (TaskTable.deletedAt.isNotNull())
            }) {
                it[TaskTable.deletedAt] = null
            }
        }
        return updated > 0
    }

    // Lấy danh sách task đã xóa
    fun getDeleted(userId: Int): List<Task> {
        return transaction {
            TaskTable.selectAll()
                .where {
                    (TaskTable.userId eq userId) and
                            (TaskTable.deletedAt.isNotNull())
                }
                .map { it.toTask() }
        }
    }

    private fun ResultRow.toTask() = Task(
        id          = this[TaskTable.id],
        title       = this[TaskTable.title],
        description = this[TaskTable.description],
        isDone      = this[TaskTable.isDone],
        userId      = this[TaskTable.userId],
        deletedAt   = this[TaskTable.deletedAt]?.toString()
    )
}