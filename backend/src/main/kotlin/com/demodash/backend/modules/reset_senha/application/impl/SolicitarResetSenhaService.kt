package com.demodash.backend.modules.reset_senha.application.impl

import com.demodash.backend.modules.email.domain.port.EmailSender
import com.demodash.backend.modules.reset_senha.application.port.SolicitarResetSenhaUseCase
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class SolicitarResetSenhaService(
    private val usuarioRepository: UsuarioRepository,
    private val gerarTokenResetSenhaService: GerarTokenResetSenhaService,
    private val montarEmailResetSenhaService: MontarEmailResetSenhaService,
    private val emailSender: EmailSender,
) : SolicitarResetSenhaUseCase {
    private val log = LoggerFactory.getLogger(SolicitarResetSenhaService::class.java)

    // Resposta sempre 204: não expõe ao admin se o usuário existe ou está ativo.
    override fun executar(username: String) {
        val usuario =
            try {
                usuarioRepository.findOneByUsername(username)
            } catch (e: Exception) {
                return
            }

        if (!usuario.ativo) return

        val tokenClaro = gerarTokenResetSenhaService.executar(usuario.id)
        val email =
            montarEmailResetSenhaService.montar(
                nomeUsuario = usuario.username,
                emailDestino = usuario.email,
                tokenClaro = tokenClaro,
            )
        try {
            emailSender.send(email)
        } catch (e: Exception) {
            log.warn("Falha ao enviar email de reset de senha para usuário $username: ${e.message}", e)
        }
    }
}
