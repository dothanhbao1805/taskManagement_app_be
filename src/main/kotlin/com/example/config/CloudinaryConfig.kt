package com.example.config

import com.cloudinary.Cloudinary

import io.github.cdimascio.dotenv.dotenv

object CloudinaryConfig {
    private val dotenv = dotenv()
    val instance = Cloudinary(
        mapOf(
            "cloud_name" to dotenv["CLOUDINARY_CLOUD_NAME"],
            "api_key"    to dotenv["CLOUDINARY_API_KEY"],
            "api_secret" to dotenv["CLOUDINARY_API_SECRET"]
        )
    )
}