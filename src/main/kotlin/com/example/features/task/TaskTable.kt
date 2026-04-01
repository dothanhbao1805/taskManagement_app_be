package com.example.features.task

import com.example.features.auth.UserTable
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime

object TaskTable : Table("tasks") {
    val id          = integer("id").autoIncrement()
    val title       = varchar("title", 200)
    val description = varchar("description", 500).default("")
    val isDone      = bool("is_done").default(false)
    val userId      = integer("user_id").references(UserTable.id)
    val deletedAt   = datetime("deleted_at").nullable()  // null = chưa xóa

    override val primaryKey = PrimaryKey(id)
}