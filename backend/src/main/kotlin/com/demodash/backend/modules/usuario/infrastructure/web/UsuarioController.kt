package com.demodash.backend.modules.usuario.infrastructure.web

import com.demodash.backend.modules.usuario.application.port.AtualizarUsuarioUseCase
import com.demodash.backend.modules.usuario.application.port.ConsultarUsuarioUseCase
import com.demodash.backend.modules.usuario.application.port.CriarUsuarioUseCase
import com.demodash.backend.modules.usuario.infrastructure.web.dto.AtualizarUsuarioRequest
import com.demodash.backend.modules.usuario.infrastructure.web.dto.CriarUsuarioRequest
import com.demodash.backend.modules.usuario.infrastructure.web.dto.UsuarioResponse
import com.demodash.backend.modules.usuario.infrastructure.web.mapper.UsuarioWebMapper
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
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
    private val webMapper: UsuarioWebMapper,
) {
    @PostMapping("/usuarios")
    @ResponseStatus(HttpStatus.CREATED)
    fun criarUsuario(
        @RequestBody request: CriarUsuarioRequest,
    ): ResponseEntity<UsuarioResponse> {
        val command = webMapper.toCommand(request)
        val usuarioDomain = criarUsuarioUseCase.execute(command)
        val body = webMapper.toResponse(usuarioDomain)
        return ResponseEntity.ok(body)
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
