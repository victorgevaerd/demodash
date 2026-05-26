package com.demodash.backend.modules.auth.infrastructure.web

import com.demodash.backend.common.infrastructure.web.dto.ApiMessageResponse
import com.demodash.backend.modules.auth.application.port.AlterarSenhaUseCase
import com.demodash.backend.modules.auth.infrastructure.web.dto.AlterarSenhaRequest
import com.demodash.backend.modules.auth.infrastructure.web.dto.LoginRequest
import com.demodash.backend.modules.usuario.infrastructure.security.UsuarioPrincipal
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.web.context.SecurityContextRepository
import org.springframework.session.FindByIndexNameSessionRepository
import org.springframework.session.Session
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1/auth")
class AuthController(
    private val authenticationManager: AuthenticationManager,
    private val securityContextRepository: SecurityContextRepository,
    private val userDetailsService: UserDetailsService,
    private val alterarSenhaUseCase: AlterarSenhaUseCase,
    private val sessionRepository: FindByIndexNameSessionRepository<out Session>,
) {
    @PostMapping("/login")
    fun login(
        @Valid @RequestBody loginRequest: LoginRequest,
        request: HttpServletRequest,
        response: HttpServletResponse,
    ): ApiMessageResponse {
        val authToken = UsernamePasswordAuthenticationToken(loginRequest.email, loginRequest.password)
        val authentication = authenticationManager.authenticate(authToken)

        // Proteção contra session fixation: invalida sessão anônima pré-existente antes de
        // associar o SecurityContext autenticado a uma nova HttpSession.
        request.getSession(false)?.invalidate()
        request.getSession(true)

        val context = SecurityContextHolder.createEmptyContext()
        context.authentication = authentication
        SecurityContextHolder.setContext(context)
        securityContextRepository.saveContext(context, request, response)

        return ApiMessageResponse(message = "Login bem-sucedido")
    }

    @PutMapping("/alterar-senha")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun alterarSenha(
        @Valid @RequestBody req: AlterarSenhaRequest,
        @AuthenticationPrincipal principal: UsuarioPrincipal,
        request: HttpServletRequest,
        response: HttpServletResponse,
    ) {
        alterarSenhaUseCase.execute(
            AlterarSenhaUseCase.AlterarSenhaCommand(
                email = principal.usuarioEmail,
                senhaAtual = req.senhaAtual,
                senhaNova = req.senhaNova,
            ),
        )

        // Recarrega o principal do banco para obter deveAlterarSenha=false atualizado.
        // O SecurityContext existente ainda tem deveAlterarSenha=true (valor do momento
        // do login); sem recarga, o ForcarAlteracaoSenhaFilter continuaria bloqueando
        // requisições do mesmo dispositivo mesmo após a troca bem-sucedida.
        val principalAtualizado = userDetailsService.loadUserByUsername(principal.usuarioEmail)
        val novaAuthentication =
            UsernamePasswordAuthenticationToken(principalAtualizado, null, principalAtualizado.authorities)
        val novoContext = SecurityContextHolder.createEmptyContext()
        novoContext.authentication = novaAuthentication
        SecurityContextHolder.setContext(novoContext)

        // Invalida sessão atual (proteção contra session fixation)
        request.getSession(false)?.invalidate()

        // Invalida todas as outras sessões do usuário (outros dispositivos).
        // Após invalidate() acima, a sessão atual já foi removida do repositório,
        // portanto findByIndexNameAndIndexValue retorna apenas sessões remanescentes.
        sessionRepository
            .findByIndexNameAndIndexValue(
                FindByIndexNameSessionRepository.PRINCIPAL_NAME_INDEX_NAME,
                principal.usuarioEmail,
            ).keys
            .forEach { sessionRepository.deleteById(it) }

        // Cria nova sessão e persiste o contexto atualizado (troca session ID, novo principal)
        request.getSession(true)
        securityContextRepository.saveContext(novoContext, request, response)
    }
}
