package com.demodash.backend.modules.usuario.infrastructure.web

import com.demodash.backend.modules.usuario.application.port.AtualizarUsuarioUseCase
import com.demodash.backend.modules.usuario.application.port.ConsultarUsuarioUseCase
import com.demodash.backend.modules.usuario.application.port.CriarUsuarioUseCase
import com.demodash.backend.modules.usuario.infrastructure.web.dto.AtualizarUsuarioRequest
import com.demodash.backend.modules.usuario.infrastructure.web.dto.CriarUsuarioRequest
import com.demodash.backend.modules.usuario.infrastructure.web.dto.UsuarioResponse
import com.demodash.backend.modules.usuario.infrastructure.web.mapper.UsuarioWebMapper
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1/usuarios")
class UsuarioController(
    private val criarUsuarioUseCase: CriarUsuarioUseCase,
    private val consultarUsuarioUseCase: ConsultarUsuarioUseCase,
    private val atualizarUsuarioUseCase: AtualizarUsuarioUseCase,
    private val webMapper: UsuarioWebMapper,
) {
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun criarUsuario(
        @RequestBody request: CriarUsuarioRequest,
    ): UsuarioResponse {
        val command = webMapper.toCommand(request)
        val usuarioDomain = criarUsuarioUseCase.execute(command)
        return webMapper.toResponse(usuarioDomain)
    }

    @GetMapping("/{username}")
    @ResponseStatus(HttpStatus.OK)
    fun consultarUsuarioPorUsername(
        @PathVariable username: String,
    ): UsuarioResponse {
        val usuarioDomain = consultarUsuarioUseCase.execute(username)
        return webMapper.toResponse(usuarioDomain)
    }

    @PatchMapping("/{username}")
    @ResponseStatus(HttpStatus.OK)
    fun atualizarUsuario(
        @PathVariable username: String,
        @RequestBody request: AtualizarUsuarioRequest,
    ): UsuarioResponse {
        val command = webMapper.toCommand(request)
        val usuarioDomain = atualizarUsuarioUseCase.execute(username, command)
        return webMapper.toResponse(usuarioDomain)
    }
}
