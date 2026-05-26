package com.demodash.backend.config.security.dto

import jakarta.validation.Valid
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotEmpty
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.validation.annotation.Validated

@ConfigurationProperties(prefix = "app.security")
@Validated
data class SecurityProperties(
    @field:Valid
    val hashing: HashingProperties,
    @field:Valid
    val cors: CorsProperties,
    @field:Valid
    val rateLimit: RateLimitProperties = RateLimitProperties(),
)

data class CorsProperties(
    @field:NotEmpty
    val allowedOrigins: List<String>,
)

data class HashingProperties(
    @field:Valid
    val argon2: Argon2Properties,
)

data class Argon2Properties(
    @field:Min(16)
    val saltLength: Int,
    @field:Min(32)
    val hashLength: Int,
    @field:Min(1)
    val parallelism: Int,
    // ATENÇÃO: em produção, o valor mínimo recomendado pela OWASP Password Storage Cheat
    // Sheet para argon2id é 19 MiB (19456 KiB). O YAML principal (application.yml) já
    // aplica esse mínimo. O @Min(4096) aqui é intencionalmente permissivo para permitir
    // que testes de integração rodem com parâmetros reduzidos (performance).
    @field:Min(4096)
    val memory: Int,
    @field:Min(1)
    val iterations: Int,
)

/**
 * Configuração do rate limiting para o endpoint de login.
 * Implementação em memória (ConcurrentHashMap + Bucket4j) adequada para um único node.
 * Se o backend escalar para múltiplas instâncias, substituir por implementação distribuída
 * (ex: Bucket4j com Redis/Hazelcast backend) para que os contadores sejam compartilhados.
 */
data class RateLimitProperties(
    @field:Min(1)
    val loginCapacity: Int = 5,
    @field:Min(1)
    val loginRefillPeriodSeconds: Long = 60,
    @field:Min(1)
    val ativacaoCapacity: Int = 10,
    @field:Min(1)
    val ativacaoRefillPeriodSeconds: Long = 60,
    @field:Min(1)
    val resetSenhaCapacity: Int = 10,
    @field:Min(1)
    val resetSenhaRefillPeriodSeconds: Long = 60,
    // Por default não confiamos em X-Forwarded-For: qualquer cliente pode forjá-lo,
    // permitindo bypass do rate limit. Ativar apenas quando há um reverse proxy confiável
    // na frente (ex.: Render em produção) que garanta a cadeia de IPs.
    val trustForwardedFor: Boolean = false,
)
