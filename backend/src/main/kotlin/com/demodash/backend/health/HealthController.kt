package com.demodash.backend.health

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.Instant

data class StatusResponse(
    val status: String,
    val timestamp: String,
)

@RestController
@RequestMapping("/api/status")
class HealthController {
    @GetMapping
    fun getStatus(): ResponseEntity<StatusResponse> {
        val response =
            StatusResponse(
                status = "ok",
                timestamp = Instant.now().toString(),
            )
        return ResponseEntity.ok(response)
    }
}
