package com.example.models

import kotlinx.serialization.Serializable

@Serializable
data class Task(
    val id: Int = 0,
    val title: String,
    val description: String = "",
    val isDone: Boolean = false,
    val userId: Int,
    val deletedAt: String? = null
)

@Serializable
data class TaskRequest(
    val title: String,
    val description: String = "",
    val isDone: Boolean = false
)