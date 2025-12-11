package com.armonia.backend.controller

import org.bson.Document
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/mongo")
class MongoTestController(private val mongoTemplate: MongoTemplate) {

    @GetMapping("/ping")
    fun ping(): ResponseEntity<Any> {
        return try {
            val result = mongoTemplate.db.runCommand(Document("ping", 1))
            ResponseEntity.ok(mapOf("ok" to true, "result" to result.toJson()))
        } catch (e: Exception) {
            ResponseEntity.status(500).body(mapOf("ok" to false, "error" to (e.message ?: "unknown")))
        }
    }
}
