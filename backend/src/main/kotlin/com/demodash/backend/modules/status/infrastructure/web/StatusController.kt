package com.demodash.backend.modules.status.infrastructure.web

import com.demodash.backend.modules.status.application.port.GetSystemStatusUseCase
import com.demodash.backend.modules.status.infrastructure.web.dto.SystemStatusResponse
import com.demodash.backend.modules.status.infrastructure.web.mapper.SystemStatusWebMapper
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1/health")
class StatusController(
    private val getSystemStatusUseCase: GetSystemStatusUseCase,
    private val systemStatusWebMapper: SystemStatusWebMapper,
) {
    @GetMapping("/status")
    fun getStatus(): ResponseEntity<SystemStatusResponse> {
        val systemStatus = getSystemStatusUseCase.execute()
        return ResponseEntity.ok(systemStatusWebMapper.toResponse(systemStatus))
    }
}
