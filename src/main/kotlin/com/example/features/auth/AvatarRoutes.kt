package com.example.features.auth


import com.example.config.CloudinaryConfig
import io.ktor.http.*
import io.ktor.utils.io.toByteArray
import io.ktor.http.content.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.utils.io.copyTo
import io.ktor.utils.io.toByteArray
import java.io.File

fun Route.avatarRoutes() {
    authenticate("auth-jwt") {
        post("/users/avatar") {
            val userId = call.principal<JWTPrincipal>()
                ?.payload?.getClaim("userId")?.asInt()
                ?: return@post call.respond(HttpStatusCode.Unauthorized)

            val multipart = call.receiveMultipart()
            var imageUrl: String? = null
            var rejected = false

            multipart.forEachPart { part ->
                if (part is PartData.FileItem) {
                    val ext = part.originalFileName?.substringAfterLast(".")?.lowercase() ?: "jpg"

                    if (ext !in listOf("jpg", "jpeg", "png", "webp")) {
                        rejected = true
                        part.dispose()
                        return@forEachPart
                    }

                    // Lưu tạm ra file rồi upload lên Cloudinary
                    val tempFile = File.createTempFile("avatar_$userId", ".$ext")
                    val bytes = part.provider().toByteArray()
                    tempFile.writeBytes(bytes)

                    // Upload lên Cloudinary
                    val result = CloudinaryConfig.instance.uploader().upload(
                        tempFile,
                        hashMapOf(
                            "public_id" to "avatars/avatar_$userId",
                            "overwrite" to true,
                            "resource_type" to "image"
                        )
                    )


                    imageUrl = result["secure_url"] as? String
                    tempFile.delete() // Xóa file tạm
                }
                part.dispose()
            }

            if (rejected) {
                return@post call.respond(HttpStatusCode.BadRequest,
                    mapOf("error" to "Only jpg, jpeg, png, webp allowed"))
            }

            if (imageUrl == null) {
                return@post call.respond(HttpStatusCode.BadRequest,
                    mapOf("error" to "No file uploaded"))
            }

            // Lưu URL vào DB
            AuthService.updateAvatar(userId, imageUrl!!)

            call.respond(mapOf(
                "message" to "Avatar uploaded",
                "url"     to imageUrl!!
            ))
        }
    }
}
