package com.demodash.backend.modules.status.infrastructure.web

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

/**
 * Endpoint de liveness não-versionado para o health check de deploy do Render.
 *
 * Não acessa banco de dados nem SMTP — responde imediatamente com 200 assim que
 * a JVM está no ar. Mantém o `/v1/health/status` existente (diagnóstico rico)
 * inalterado; este endpoint existe apenas para que o health check de infraestrutura
 * não dispare o probe pesado a cada verificação.
 */
@RestController
@RequestMapping("/healthz")
class LivenessController {
    @GetMapping
    fun liveness(): ResponseEntity<Map<String, String>> = ResponseEntity.ok(mapOf("status" to "ok"))
}
