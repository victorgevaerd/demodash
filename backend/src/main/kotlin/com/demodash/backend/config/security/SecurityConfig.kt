package com.demodash.backend.config.security

import com.demodash.backend.config.security.dto.SecurityProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.dao.DaoAuthenticationProvider
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder
import org.springframework.security.crypto.password.DelegatingPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler
import org.springframework.security.web.context.HttpSessionSecurityContextRepository
import org.springframework.security.web.context.SecurityContextRepository
import org.springframework.validation.annotation.Validated
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.CorsConfigurationSource
import org.springframework.web.cors.UrlBasedCorsConfigurationSource

@Configuration
@Validated
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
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

    /**
     * Configuração explícita do DaoAuthenticationProvider para documentar e reforçar a
     * mitigação de timing attack no login. O Spring Security 6 já inclui proteção built-in
     * via prepareTimingAttackProtection(): na primeira chamada a authenticate(), o provider
     * computa o hash Argon2 de uma senha dummy ("userNotFoundPassword") e o cacheia. Para
     * e-mails inexistentes, ele executa a comparação com esse hash dummy em vez de retornar
     * imediatamente — nivelando o tempo de resposta entre "usuário não existe" e "senha errada".
     *
     * hideUserNotFoundExceptions=true (default) complementa: mascara UsernameNotFoundException
     * como BadCredentialsException a nível de mensagem, impedindo enumeração de usuários.
     */
    @Bean
    fun daoAuthenticationProvider(
        userDetailsService: UserDetailsService,
        passwordEncoder: PasswordEncoder,
    ): DaoAuthenticationProvider =
        DaoAuthenticationProvider(passwordEncoder).apply {
            setUserDetailsService(userDetailsService)
            setHideUserNotFoundExceptions(true)
        }

    /**
     * Repositório do SecurityContext baseado em HttpSession. É exposto como bean para permitir
     * injeção em controllers que precisam persistir o contexto manualmente após autenticação
     * programática (ex: AuthController.login), garantindo uso consistente do mesmo mecanismo
     * de armazenamento usado pelo resto do pipeline de segurança.
     */
    @Bean
    fun securityContextRepository(): SecurityContextRepository = HttpSessionSecurityContextRepository()

    @Bean
    fun corsConfigurationSource(): CorsConfigurationSource {
        val config =
            CorsConfiguration().apply {
                allowedOrigins = securityProperties.cors.allowedOrigins
                allowedMethods = listOf("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                allowedHeaders = listOf("*")
                allowCredentials = true
                maxAge = 3600L
            }
        return UrlBasedCorsConfigurationSource().apply {
            registerCorsConfiguration("/**", config)
        }
    }

    @Bean
    fun loginRateLimitFilter(responder: AuthErrorResponder): LoginRateLimitFilter =
        LoginRateLimitFilter(responder, securityProperties)

    @Bean
    fun ativacaoRateLimitFilter(responder: AuthErrorResponder): AtivacaoRateLimitFilter =
        AtivacaoRateLimitFilter(responder, securityProperties)

    @Bean
    fun resetSenhaRateLimitFilter(responder: AuthErrorResponder): ResetSenhaRateLimitFilter =
        ResetSenhaRateLimitFilter(responder, securityProperties)

    @Bean
    fun forcarAlteracaoSenhaFilter(responder: AuthErrorResponder): ForcarAlteracaoSenhaFilter =
        ForcarAlteracaoSenhaFilter(responder)

    @Bean
    fun securityFilterChain(
        http: HttpSecurity,
        loginRateLimitFilter: LoginRateLimitFilter,
        ativacaoRateLimitFilter: AtivacaoRateLimitFilter,
        resetSenhaRateLimitFilter: ResetSenhaRateLimitFilter,
        forcarAlteracaoSenhaFilter: ForcarAlteracaoSenhaFilter,
    ): SecurityFilterChain {
        http
            .csrf { it.disable() }
            .cors { it.configurationSource(corsConfigurationSource()) }
            .exceptionHandling { ex ->
                ex.authenticationEntryPoint(jsonAuthenticationEntryPoint)
                ex.accessDeniedHandler(jsonAccessDeniedHandler)
            }
            // Endpoints públicos: login, logout, ativar-conta, resetar-senha. Demais exigem autenticação.
            .authorizeHttpRequests { auth ->
                auth
                    .requestMatchers(HttpMethod.POST, "/v1/auth/login")
                    .permitAll()
                    .requestMatchers(HttpMethod.POST, "/v1/auth/logout")
                    .permitAll()
                    .requestMatchers(HttpMethod.POST, "/v1/auth/ativar-conta")
                    .permitAll()
                    .requestMatchers(HttpMethod.POST, "/v1/auth/resetar-senha")
                    .permitAll()
                    .requestMatchers("/v1/health/**")
                    .permitAll()
                    .requestMatchers("/healthz")
                    .permitAll()
                    .requestMatchers("/v1/public/**")
                    .permitAll()
                    .anyRequest()
                    .authenticated()
            }
            // IF_REQUIRED: evita poluir TB_SESSIONS com sessões anônimas.
            .sessionManagement { session ->
                session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                session.sessionFixation { it.migrateSession() }
            }
            // Desabilita autenticação básica HTTP e login por formulário HTML.
            .httpBasic { it.disable() }
            .formLogin { it.disable() }
            .addFilterBefore(loginRateLimitFilter, UsernamePasswordAuthenticationFilter::class.java)
            .addFilterBefore(ativacaoRateLimitFilter, UsernamePasswordAuthenticationFilter::class.java)
            .addFilterBefore(resetSenhaRateLimitFilter, UsernamePasswordAuthenticationFilter::class.java)
            .addFilterAfter(forcarAlteracaoSenhaFilter, AnonymousAuthenticationFilter::class.java)
            .logout { logout ->
                logout
                    .logoutUrl("/v1/auth/logout")
                    .deleteCookies("SESSION")
                    .invalidateHttpSession(true)
                    .logoutSuccessHandler(
                        HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT),
                    )
            }

        return http.build()
    }
}
