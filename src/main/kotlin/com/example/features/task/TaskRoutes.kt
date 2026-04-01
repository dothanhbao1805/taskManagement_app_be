package com.example.features.task

import com.example.models.TaskRequest
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.taskRoutes() {
    authenticate("auth-jwt") {
        route("/tasks") {

            // GET /tasks?page=1&limit=10&isDone=false
            get {
                val userId = call.getUserId() ?: return@get
                val page   = call.request.queryParameters["page"]?.toIntOrNull() ?: 1
                val limit  = call.request.queryParameters["limit"]?.toIntOrNull() ?: 10
                val isDone = call.request.queryParameters["isDone"]?.toBooleanStrictOrNull()

                val tasks = TaskService.getAll(userId, page, limit, isDone)
                call.respond(mapOf(
                    "page"  to page,
                    "limit" to limit,
                    "data"  to tasks
                ))
            }

            // GET /tasks/deleted
            get("/deleted") {
                val userId = call.getUserId() ?: return@get
                val tasks = TaskService.getDeleted(userId)
                call.respond(tasks)
            }

            // GET /tasks/{id}
            get("/{id}") {
                val userId = call.getUserId() ?: return@get
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@get call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid id"))

                val task = TaskService.getById(id, userId)
                    ?: return@get call.respond(HttpStatusCode.NotFound, mapOf("error" to "Task not found"))

                call.respond(task)
            }

            // POST /tasks
            post {
                val userId = call.getUserId() ?: return@post
                val body = call.receive<TaskRequest>()

                if (body.title.isBlank()) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Title is required"))
                    return@post
                }

                val task = TaskService.create(body.title, body.description, userId)
                call.respond(HttpStatusCode.Created, task)
            }

            // PUT /tasks/{id}
            put("/{id}") {
                val userId = call.getUserId() ?: return@put
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@put call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid id"))

                val body = call.receive<TaskRequest>()
                val updated = TaskService.update(id, userId, body.title, body.description, body.isDone)

                if (!updated) {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "Task not found"))
                    return@put
                }
                call.respond(mapOf("message" to "Task updated"))
            }

            // DELETE /tasks/{id} — soft delete
            delete("/{id}") {
                val userId = call.getUserId() ?: return@delete
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@delete call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid id"))

                val deleted = TaskService.delete(id, userId)
                if (!deleted) {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "Task not found"))
                    return@delete
                }
                call.respond(mapOf("message" to "Task deleted"))
            }

            // POST /tasks/{id}/restore
            post("/{id}/restore") {
                val userId = call.getUserId() ?: return@post
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@post call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid id"))

                val restored = TaskService.restore(id, userId)
                if (!restored) {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "Task not found or not deleted"))
                    return@post
                }
                call.respond(mapOf("message" to "Task restored"))
            }
        }
    }
}

private suspend fun ApplicationCall.getUserId(): Int? {
    val principal = principal<JWTPrincipal>()
    val userId = principal?.payload?.getClaim("userId")?.asInt()
    if (userId == null) respond(HttpStatusCode.Unauthorized, mapOf("error" to "Unauthorized"))
    return userId
}