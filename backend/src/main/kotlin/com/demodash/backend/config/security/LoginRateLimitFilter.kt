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

/**
 * Filtro de rate limiting para os endpoints de autenticação custosos (POST /v1/auth/login
 * e PUT /v1/auth/alterar-senha).
 *
 * Aplica um limite de tentativas por IP baseado no algoritmo token-bucket (Bucket4j).
 * O filtro roda antes do pipeline de autenticação do Spring Security, rejeitando
 * requisições excessivas ANTES de qualquer hash Argon2 ser executado — fundamental
 * para evitar DoS aproveitando o custo intencional de ~100ms por hash.
 *
 * **Bucket compartilhado por IP:** login e alterar-senha consomem o mesmo bucket.
 * Decisão intencional — ambos envolvem hashing Argon2, e a superfície de ataque é a
 * mesma (enumeração de credenciais por força bruta). Efeito colateral esperado: 5
 * tentativas erradas em alterar-senha bloqueiam temporariamente o login do mesmo IP,
 * e vice-versa. Aceitável para o porte atual (single-node, usuários internos).
 *
 * A chave de rate limiting é o IP do cliente: X-Forwarded-For (primeiro IP válido
 * da cadeia) se presente, senão remoteAddr.
 *
 * Implementação em memória (Caffeine Cache com expireAfterAccess). Adequada para um único node (Render).
 * Para múltiplas instâncias, substituir pelo backend distribuído do Bucket4j (Redis/
 * Hazelcast) para compartilhar contadores entre pods.
 */
class LoginRateLimitFilter(
    private val responder: AuthErrorResponder,
    private val properties: SecurityProperties,
) : OncePerRequestFilter() {
    companion object {
        private const val LOGIN_PATH = "/v1/auth/login"
        private const val ALTERAR_SENHA_PATH = "/v1/auth/alterar-senha"
        private const val RETRY_AFTER_HEADER = "Retry-After"
    }

    private val buckets: Cache<String, Bucket> by lazy {
        Caffeine
            .newBuilder()
            .expireAfterAccess(Duration.ofSeconds(2 * properties.rateLimit.loginRefillPeriodSeconds))
            .build()
    }

    /**
     * Limpa todos os buckets em memória. Usado apenas em testes de integração
     * para garantir isolamento entre casos de teste que compartilham o mesmo contexto Spring.
     */
    fun resetBuckets() = buckets.invalidateAll()

    override fun shouldNotFilter(request: HttpServletRequest): Boolean {
        val isLogin = request.method == HttpMethod.POST.name() && request.servletPath == LOGIN_PATH
        val isAlterarSenha = request.method == HttpMethod.PUT.name() && request.servletPath == ALTERAR_SENHA_PATH
        return !(isLogin || isAlterarSenha)
    }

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
                "Muitas tentativas de login a partir deste endereço.",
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
                    .capacity(properties.rateLimit.loginCapacity.toLong())
                    .refillIntervally(
                        properties.rateLimit.loginCapacity.toLong(),
                        Duration.ofSeconds(properties.rateLimit.loginRefillPeriodSeconds),
                    ).build(),
            ).build()

    private fun resolveClientIp(request: HttpServletRequest): String {
        if (properties.rateLimit.trustForwardedFor) {
            val forwardedFor = request.getHeader("X-Forwarded-For")
            if (!forwardedFor.isNullOrBlank()) {
                // X-Forwarded-For pode ser "client, proxy1, proxy2" — pega apenas o primeiro IP
                return forwardedFor.split(",").first().trim()
            }
        }
        return request.remoteAddr
    }
}
