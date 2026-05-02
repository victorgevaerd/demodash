package com.demodash.backend.modules.usuario.infrastructure.web

import com.demodash.backend.modules.usuario.application.port.AtualizarUsuarioUseCase
import com.demodash.backend.modules.usuario.application.port.ConsultarUsuarioAutenticadoUseCase
import com.demodash.backend.modules.usuario.application.port.ConsultarUsuarioUseCase
import com.demodash.backend.modules.usuario.application.port.CriarUsuarioUseCase
import com.demodash.backend.modules.usuario.infrastructure.security.UsuarioPrincipal
import com.demodash.backend.modules.usuario.infrastructure.web.dto.AtualizarUsuarioRequest
import com.demodash.backend.modules.usuario.infrastructure.web.dto.CriarUsuarioRequest
import com.demodash.backend.modules.usuario.infrastructure.web.dto.MeResponse
import com.demodash.backend.modules.usuario.infrastructure.web.dto.UsuarioResponse
import com.demodash.backend.modules.usuario.infrastructure.web.mapper.UsuarioWebMapper
import jakarta.servlet.http.HttpServletRequest
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1")
class UsuarioController(
    private val criarUsuarioUseCase: CriarUsuarioUseCase,
    private val consultarUsuarioUseCase: ConsultarUsuarioUseCase,
    private val atualizarUsuarioUseCase: AtualizarUsuarioUseCase,
    private val consultarUsuarioAutenticadoUseCase: ConsultarUsuarioAutenticadoUseCase,
    private val webMapper: UsuarioWebMapper,
) {
    @GetMapping("/me")
    fun getMe(
        @AuthenticationPrincipal userDetails: UserDetails?,
        request: HttpServletRequest,
    ): ResponseEntity<MeResponse> {
        // Se userDetails for nulo apesar do endpoint estar protegido por .authenticated(),
        // é estado inconsistente — trata como sessão inválida.
        val email =
            userDetails?.username ?: run {
                request.getSession(false)?.invalidate()
                throw AuthenticationCredentialsNotFoundException(
                    "Sessão sem principal associado.",
                )
            }

        // Se o usuário referenciado pela sessão foi removido do banco, invalida a sessão
        // (removendo o registro correspondente de TB_SESSIONS) e retorna 401 via o
        // JsonAuthenticationEntryPoint, forçando o cliente a re-autenticar. Retornar 404
        // aqui seria incorreto — o recurso "me" não existe mais para esta sessão, então
        // o estado correto é "não autenticado".
        val userDomain =
            consultarUsuarioAutenticadoUseCase.execute(email) ?: run {
                request.getSession(false)?.invalidate()
                throw AuthenticationCredentialsNotFoundException(
                    "Usuário autenticado não existe mais.",
                )
            }

        val authorities = (userDetails as? UsuarioPrincipal)?.authorities?.map { it.authority } ?: emptyList()
        val body = webMapper.toMeResponse(userDomain).copy(authorities = authorities)

        return ResponseEntity.ok(body)
    }

    @PostMapping("/usuarios")
    fun criarUsuario(
        @RequestBody request: CriarUsuarioRequest,
    ): ResponseEntity<UsuarioResponse> {
        val command = webMapper.toCommand(request)
        val usuarioDomain = criarUsuarioUseCase.execute(command)
        val body = webMapper.toResponse(usuarioDomain)
        return ResponseEntity.status(HttpStatus.CREATED).body(body)
    }

    @GetMapping("/usuarios/{username}")
    @ResponseStatus(HttpStatus.OK)
    fun consultarUsuarioPorUsername(
        @PathVariable username: String,
    ): ResponseEntity<UsuarioResponse> {
        val usuarioDomain = consultarUsuarioUseCase.execute(username)
        val body = webMapper.toResponse(usuarioDomain)
        return ResponseEntity.ok(body)
    }

    @PatchMapping("/usuarios/{username}")
    @ResponseStatus(HttpStatus.OK)
    fun atualizarUsuario(
        @PathVariable username: String,
        @RequestBody request: AtualizarUsuarioRequest,
    ): ResponseEntity<UsuarioResponse> {
        val command = webMapper.toCommand(request)
        val usuarioDomain = atualizarUsuarioUseCase.execute(username, command)
        val body = webMapper.toResponse(usuarioDomain)
        return ResponseEntity.ok(body)
    }
}
