package com.demodash.backend.modules.status.infrastructure.web

import com.demodash.backend.modules.status.application.port.GetStatusUseCase
import com.demodash.backend.modules.status.infrastructure.web.dto.StatusResponse
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.format.DateTimeFormatter

@RestController
@RequestMapping("/v1")
class StatusController(
    private val getStatusUseCase: GetStatusUseCase,
) {
    @GetMapping("/status")
    fun getStatus(): ResponseEntity<StatusResponse> {
        val status = getStatusUseCase.execute()

        val response =
            StatusResponse(
                status = status.status,
                time = status.timestamp.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                databaseStatus = status.dbStatus,
            )

        return ResponseEntity.ok(response)
    }
}
