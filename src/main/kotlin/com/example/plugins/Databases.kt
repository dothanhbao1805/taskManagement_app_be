package com.example.plugins

import com.example.features.auth.UserTable
import com.example.features.task.TaskTable
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import io.ktor.server.application.*
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction

fun Application.configureDatabase() {
    val config = HikariConfig().apply {
        jdbcUrl = "jdbc:postgresql://localhost:5431/taskmanager"
        driverClassName = "org.postgresql.Driver"
        username = "postgres"
        password = "1234"
        maximumPoolSize = 10
        connectionInitSql = "SET TIME ZONE 'UTC'"
    }

    Database.connect(HikariDataSource(config))

    // Tự động tạo bảng nếu chưa có
    transaction {
        SchemaUtils.create(UserTable, TaskTable)
    }
}