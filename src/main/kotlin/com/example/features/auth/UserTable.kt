package com.example.features.auth

import org.jetbrains.exposed.sql.Table

object UserTable : Table("users") {
    val id       = integer("id").autoIncrement()
    val username = varchar("username", 100).uniqueIndex()
    val email    = varchar("email", 200).uniqueIndex()
    val password = varchar("password", 200)
    val avatarUrl = varchar("avatar_url", 500).nullable()
    val role     = varchar("role", 20).default("USER")

    override val primaryKey = PrimaryKey(id)
}