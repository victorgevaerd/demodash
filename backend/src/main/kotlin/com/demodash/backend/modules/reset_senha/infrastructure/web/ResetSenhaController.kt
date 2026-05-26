package com.demodash.backend.modules.reset_senha.infrastructure.web

import com.demodash.backend.modules.reset_senha.application.port.ConsumirResetSenhaUseCase
import com.demodash.backend.modules.reset_senha.application.port.SolicitarResetSenhaUseCase
import com.demodash.backend.modules.reset_senha.infrastructure.web.dto.ConsumirResetSenhaRequest
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1")
class ResetSenhaController(
    private val solicitarResetSenhaUseCase: SolicitarResetSenhaUseCase,
    private val consumirResetSenhaUseCase: ConsumirResetSenhaUseCase,
) {
    @PostMapping("/usuarios/{username}/resetar-senha")
    @PreAuthorize(
        "hasAuthority('USUARIO:RESETAR_SENHA') and @usuarioAcessoExpressao.podeAlterarUsuario(#username)",
    )
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun solicitarReset(
        @PathVariable username: String,
    ) {
        solicitarResetSenhaUseCase.executar(username)
    }

    @PostMapping("/auth/resetar-senha")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun consumirReset(
        @Valid @RequestBody request: ConsumirResetSenhaRequest,
    ) {
        consumirResetSenhaUseCase.executar(
            ConsumirResetSenhaUseCase.ConsumirResetSenhaCommand(
                token = request.token,
                senhaNova = request.senhaNova,
            ),
        )
    }
}
