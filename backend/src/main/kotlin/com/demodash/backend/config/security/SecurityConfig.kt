package com.demodash.backend.config.security

import com.demodash.backend.config.security.dto.SecurityProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder
import org.springframework.security.crypto.password.DelegatingPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler
import org.springframework.security.web.csrf.CookieCsrfTokenRepository
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler
import org.springframework.validation.annotation.Validated

@Configuration
@Validated
@EnableWebSecurity
class SecurityConfig(
    private val jsonAuthenticationEntryPoint: JsonAuthenticationEntryPoint,
    private val jsonAccessDeniedHandler: JsonAccessDeniedHandler,
    private val securityProperties: SecurityProperties,
) {
    @Bean
    fun passwordEncoder(): PasswordEncoder {
        val defaultEncoderId = "argon2id"
        val encoders = mutableMapOf<String, PasswordEncoder>()

        val argonProps = securityProperties.hashing.argon2
        encoders[defaultEncoderId] =
            Argon2PasswordEncoder(
                argonProps.saltLength,
                argonProps.hashLength,
                argonProps.parallelism,
                argonProps.memory,
                argonProps.iterations,
            )

        return DelegatingPasswordEncoder(defaultEncoderId, encoders)
    }

    @Bean
    fun authenticationManager(authConfig: AuthenticationConfiguration): AuthenticationManager =
        authConfig.authenticationManager

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        // Handler para CSRF que lê/escreve o token de/para o atributo da requisição
        val csrfHandler =
            CsrfTokenRequestAttributeHandler().apply {
                setCsrfRequestAttributeName(null) // Usa o nome padrão _csrf
            }

        http
            // Configuração de CSRF (Cross-Site Request Forgery)
            .csrf { csrf ->
                csrf
                    .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                    .csrfTokenRequestHandler(csrfHandler)
                    .ignoringRequestMatchers("/v1/auth/**")
            }
            // Handlers de exceção customizados para 401 e 403
            .exceptionHandling { ex ->
                ex.authenticationEntryPoint(jsonAuthenticationEntryPoint)
                ex.accessDeniedHandler(jsonAccessDeniedHandler)
            }
            // Autorização de Requisições
            .authorizeHttpRequests { auth ->
                auth
                    // Endpoints públicos
                    .requestMatchers(HttpMethod.POST, "/v1/auth/login")
                    .permitAll()
                    .requestMatchers(HttpMethod.POST, "/v1/auth/logout")
                    .permitAll()
                    .requestMatchers("/v1/public/**")
                    .permitAll()
                    // Todos os outros endpoints exigem autenticação
                    .anyRequest()
                    .authenticated()
            }
            // Gerenciamento de Sessão
            .sessionManagement { session ->
                session.sessionCreationPolicy(SessionCreationPolicy.ALWAYS)
            }
            // Desabilita autenticação básica HTTP e login por formulário HTML
            .httpBasic { it.disable() }
            .formLogin { it.disable() }
            // Configuração de Logout
            .logout { logout ->
                logout
                    .logoutUrl("/v1/auth/logout")
                    .deleteCookies("SESSION")
                    .invalidateHttpSession(true)
                    // Retorna HTTP 204 (No Content) em vez de redirecionar
                    .logoutSuccessHandler(HttpStatusReturningLogoutSuccessHandler())
            }

        return http.build()
    }
}
