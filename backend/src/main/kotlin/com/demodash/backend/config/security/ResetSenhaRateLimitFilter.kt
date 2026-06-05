package com.demodash.backend.config.security

import com.demodash.backend.config.security.dto.SecurityProperties
import com.github.benmanes.caffeine.cache.Cache
import com.github.benmanes.caffeine.cache.Caffeine
import io.github.bucket4j.Bandwidth
import io.github.bucket4j.Bucket
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.web.filter.OncePerRequestFilter
import java.time.Duration

class ResetSenhaRateLimitFilter(
    private val responder: AuthErrorResponder,
    private val properties: SecurityProperties,
) : OncePerRequestFilter() {
    companion object {
        private const val RESETAR_SENHA_PATH = "/v1/auth/resetar-senha"
        private const val RETRY_AFTER_HEADER = "Retry-After"
    }

    private val buckets: Cache<String, Bucket> by lazy {
        Caffeine
            .newBuilder()
            .expireAfterAccess(Duration.ofSeconds(2 * properties.rateLimit.resetSenhaRefillPeriodSeconds))
            .build()
    }

    fun resetBuckets() = buckets.invalidateAll()

    override fun shouldNotFilter(request: HttpServletRequest): Boolean =
        !(request.method == HttpMethod.POST.name() && request.servletPath == RESETAR_SENHA_PATH)

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain,
    ) {
        val ip = resolveClientIp(request)
        val bucket = buckets.get(ip) { createBucket() }

        val probe = bucket.tryConsumeAndReturnRemaining(1)
        if (probe.isConsumed) {
            filterChain.doFilter(request, response)
        } else {
            val retryAfterSeconds = probe.nanosToWaitForRefill / 1_000_000_000L + 1
            response.setHeader(RETRY_AFTER_HEADER, retryAfterSeconds.toString())
            responder.respond(
                response,
                HttpStatus.TOO_MANY_REQUESTS,
                "Muitas tentativas de reset de senha a partir deste endereço.",
                "Aguarde $retryAfterSeconds segundo(s) antes de tentar novamente.",
            )
        }
    }

    private fun createBucket(): Bucket =
        Bucket
            .builder()
            .addLimit(
                Bandwidth
                    .builder()
                    .capacity(properties.rateLimit.resetSenhaCapacity.toLong())
                    .refillIntervally(
                        properties.rateLimit.resetSenhaCapacity.toLong(),
                        Duration.ofSeconds(properties.rateLimit.resetSenhaRefillPeriodSeconds),
                    ).build(),
            ).build()

    private fun resolveClientIp(request: HttpServletRequest): String {
        if (properties.rateLimit.trustForwardedFor) {
            val forwardedFor = request.getHeader("X-Forwarded-For")
            if (!forwardedFor.isNullOrBlank()) {
                return forwardedFor.split(",").first().trim()
            }
        }
        return request.remoteAddr
    }
}
