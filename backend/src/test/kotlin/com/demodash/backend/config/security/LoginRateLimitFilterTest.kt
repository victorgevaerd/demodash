package com.demodash.backend.config.security

import com.demodash.backend.config.security.dto.RateLimitProperties
import com.demodash.backend.config.security.dto.SecurityProperties
import jakarta.servlet.FilterChain
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.http.HttpStatus
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.mock.web.MockHttpServletResponse

@ExtendWith(MockitoExtension::class)
@DisplayName("LoginRateLimitFilter")
class LoginRateLimitFilterTest {
    @Mock private lateinit var responder: AuthErrorResponder

    @Mock private lateinit var properties: SecurityProperties

    private fun filterWithCapacity(
        capacity: Int,
        trustForwardedFor: Boolean = false,
    ): LoginRateLimitFilter {
        whenever(properties.rateLimit).thenReturn(
            RateLimitProperties(loginCapacity = capacity, trustForwardedFor = trustForwardedFor),
        )
        return LoginRateLimitFilter(responder, properties)
    }

    private fun request(
        method: String,
        servletPath: String,
        requestURI: String = servletPath,
    ): MockHttpServletRequest {
        val req = MockHttpServletRequest(method, requestURI)
        req.servletPath = servletPath
        return req
    }

    /** Envia [n] requisições e retorna o response da última. */
    private fun sendRequests(
        filter: LoginRateLimitFilter,
        req: MockHttpServletRequest,
        chain: FilterChain,
        n: Int,
    ): MockHttpServletResponse {
        var last = MockHttpServletResponse()
        repeat(n) {
            last = MockHttpServletResponse()
            filter.doFilter(req, last, chain)
        }
        return last
    }

    @Nested
    @DisplayName("shouldNotFilter")
    inner class ShouldNotFilter {
        @Test
        @DisplayName("retorna false para POST /v1/auth/login (rate limit aplicado)")
        fun `retorna false para POST login`() {
            val filter = filterWithCapacity(1)
            val chain = mock<FilterChain>()
            val lastResponse = sendRequests(filter, request("POST", "/v1/auth/login"), chain, 2)
            verify(responder).respond(eq(lastResponse), eq(HttpStatus.TOO_MANY_REQUESTS), any(), anyOrNull())
        }

        @Test
        @DisplayName("retorna false para PUT /v1/auth/alterar-senha (rate limit aplicado)")
        fun `retorna false para PUT alterar-senha`() {
            val filter = filterWithCapacity(1)
            val chain = mock<FilterChain>()
            val lastResponse = sendRequests(filter, request("PUT", "/v1/auth/alterar-senha"), chain, 2)
            verify(responder).respond(eq(lastResponse), eq(HttpStatus.TOO_MANY_REQUESTS), any(), anyOrNull())
        }

        @Test
        @DisplayName("retorna true para GET /v1/auth/login — método errado, rate limit não aplicado")
        fun `retorna true para GET login`() {
            val filter = LoginRateLimitFilter(responder, properties)
            val chain = mock<FilterChain>()
            sendRequests(filter, request("GET", "/v1/auth/login"), chain, 10)
            verify(responder, never()).respond(any(), any(), any(), anyOrNull())
        }

        @Test
        @DisplayName("retorna true para POST em path fora do escopo — rate limit não aplicado")
        fun `retorna true para POST em path fora do escopo`() {
            val filter = LoginRateLimitFilter(responder, properties)
            val chain = mock<FilterChain>()
            sendRequests(filter, request("POST", "/v1/outros"), chain, 10)
            verify(responder, never()).respond(any(), any(), any(), anyOrNull())
        }

        @Test
        @DisplayName("usa servletPath — aplica rate limit mesmo com ';jsessionid=' no requestURI")
        fun `usa servletPath para nao ser bypassado via path parameters`() {
            // O Tomcat normaliza o requestURI em servletPath removendo path parameters (;key=value).
            // Se o filtro usasse requestURI, a comparação "/v1/auth/login;jsessionid=abc" != "/v1/auth/login"
            // faria shouldNotFilter retornar true — o bucket nunca seria consumido e o rate limit bypassado.
            val filter = filterWithCapacity(1)
            val chain = mock<FilterChain>()
            val req =
                request(
                    method = "POST",
                    servletPath = "/v1/auth/login",
                    requestURI = "/v1/auth/login;jsessionid=abc",
                )
            val lastResponse = sendRequests(filter, req, chain, 2)
            verify(responder).respond(eq(lastResponse), eq(HttpStatus.TOO_MANY_REQUESTS), any(), anyOrNull())
        }
    }

    @Nested
    @DisplayName("X-Forwarded-For")
    inner class XForwardedFor {
        @Test
        @DisplayName("ignora X-Forwarded-For por default (trustForwardedFor=false)")
        fun `ignora header quando trustForwardedFor e false`() {
            val filter = filterWithCapacity(1, trustForwardedFor = false)
            val chain = mock<FilterChain>()

            // IPs diferentes no header não criam buckets separados — remoteAddr é sempre "127.0.0.1"
            val req1 = request("POST", "/v1/auth/login")
            req1.addHeader("X-Forwarded-For", "10.0.0.1")
            filter.doFilter(req1, MockHttpServletResponse(), chain)

            val req2 = request("POST", "/v1/auth/login")
            req2.addHeader("X-Forwarded-For", "10.0.0.2")
            val response2 = MockHttpServletResponse()
            filter.doFilter(req2, response2, chain)

            // Segunda requisição já esgota o bucket do remoteAddr compartilhado
            verify(responder).respond(eq(response2), eq(HttpStatus.TOO_MANY_REQUESTS), any(), anyOrNull())
        }

        @Test
        @DisplayName("usa o primeiro IP de X-Forwarded-For quando trustForwardedFor=true")
        fun `usa primeiro IP de X-Forwarded-For quando confiado`() {
            val filter = filterWithCapacity(1, trustForwardedFor = true)
            val chain = mock<FilterChain>()

            val req = request("POST", "/v1/auth/login")
            req.addHeader("X-Forwarded-For", "10.0.0.1, 192.168.1.1")

            val lastResponse = sendRequests(filter, req, chain, 2)
            verify(responder).respond(eq(lastResponse), eq(HttpStatus.TOO_MANY_REQUESTS), any(), anyOrNull())
        }

        @Test
        @DisplayName("IPs diferentes não compartilham bucket quando trustForwardedFor=true")
        fun `IPs diferentes nao compartilham bucket quando confiado`() {
            val filter = filterWithCapacity(1, trustForwardedFor = true)
            val chain = mock<FilterChain>()

            val req1 = request("POST", "/v1/auth/login")
            req1.addHeader("X-Forwarded-For", "10.0.0.1")
            filter.doFilter(req1, MockHttpServletResponse(), chain)

            val req2 = request("POST", "/v1/auth/login")
            req2.addHeader("X-Forwarded-For", "10.0.0.2")
            val response2 = MockHttpServletResponse()
            filter.doFilter(req2, response2, chain)

            assertThat(response2.status).isNotEqualTo(HttpStatus.TOO_MANY_REQUESTS.value())
            verify(responder, never()).respond(any(), eq(HttpStatus.TOO_MANY_REQUESTS), any(), anyOrNull())
        }
    }
}
