package com.demodash.backend.modules.ativacao.infrastructure.web

import com.demodash.backend.modules.ativacao.application.port.AtivarContaUseCase
import com.demodash.backend.modules.ativacao.infrastructure.web.dto.AtivarContaRequest
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1/auth")
class AtivacaoController(
    private val ativarContaUseCase: AtivarContaUseCase,
) {
    @PostMapping("/ativar-conta")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun ativarConta(
        @Valid @RequestBody request: AtivarContaRequest,
    ) {
        ativarContaUseCase.executar(
            AtivarContaUseCase.AtivarContaCommand(
                token = request.token,
                senha = request.senha,
            ),
        )
    }
}
