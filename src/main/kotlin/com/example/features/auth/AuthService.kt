package com.example.features.auth

import com.example.models.User
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import org.mindrot.jbcrypt.BCrypt

object AuthService {

    fun register(username: String, email: String, password: String): User? {
        val exists = transaction {
            UserTable.selectAll().where { UserTable.email eq email }.count() > 0
        }
        if (exists) return null

        val hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt())

        val id = transaction {
            UserTable.insert {
                it[UserTable.username] = username
                it[UserTable.email] = email
                it[UserTable.password] = hashedPassword
            } get UserTable.id
        }

        return User(id = id, username = username, email = email)
    }

    fun login(email: String, password: String): User? {
        return transaction {
            val row = UserTable.selectAll()
                .where { UserTable.email eq email }
                .singleOrNull() ?: return@transaction null

            val isValid = BCrypt.checkpw(password, row[UserTable.password])
            if (!isValid) return@transaction null

            User(
                id       = row[UserTable.id],
                username = row[UserTable.username],
                email    = row[UserTable.email],
                role     = row[UserTable.role]
            )
        }
    }

    fun updateAvatar(userId: Int, path: String) {
        transaction {
            UserTable.update({ UserTable.id eq userId }) {
                it[avatarUrl] = path
            }
        }
    }

    fun findById(id: Int): User? {
        return transaction {
            UserTable.selectAll().where { UserTable.id eq id }
                .singleOrNull()
                ?.let { row ->
                    User(
                        id       = row[UserTable.id],
                        username = row[UserTable.username],
                        email    = row[UserTable.email],
                        role     = row[UserTable.role]
                    )
                }
        }
    }

    fun findAll(): List<User> {
        return transaction {
            UserTable.selectAll().map { row ->
                User(
                    id       = row[UserTable.id],
                    username = row[UserTable.username],
                    email    = row[UserTable.email],
                    role     = row[UserTable.role]
                )
            }
        }
    }
}