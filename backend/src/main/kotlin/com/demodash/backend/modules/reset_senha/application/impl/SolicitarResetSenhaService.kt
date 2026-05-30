package com.demodash.backend.modules.reset_senha.application.impl

import com.demodash.backend.modules.email.domain.port.EmailSender
import com.demodash.backend.modules.reset_senha.application.port.SolicitarResetSenhaUseCase
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.support.TransactionSynchronization
import org.springframework.transaction.support.TransactionSynchronizationManager

@Service
@Transactional
class SolicitarResetSenhaService(
    private val usuarioRepository: UsuarioRepository,
    private val gerarTokenResetSenhaService: GerarTokenResetSenhaService,
    private val montarEmailResetSenhaService: MontarEmailResetSenhaService,
    private val emailSender: EmailSender,
) : SolicitarResetSenhaUseCase {
    private val log = LoggerFactory.getLogger(SolicitarResetSenhaService::class.java)

    // Resposta sempre 204: não expõe ao admin se o usuário existe ou está ativo.
    override fun execute(username: String) {
        // findByUsername retorna null (em vez de lançar) para evitar que a exceção da camada
        // de repositório marque a transação como rollback-only antes do catch ser atingido.
        val usuario = usuarioRepository.findByUsername(username) ?: return

        if (!usuario.ativo) return

        val tokenClaro = gerarTokenResetSenhaService.execute(usuario.id)
        val email =
            montarEmailResetSenhaService.montar(
                nomeUsuario = usuario.username,
                emailDestino = usuario.email,
                tokenClaro = tokenClaro,
            )

        TransactionSynchronizationManager.registerSynchronization(
            object : TransactionSynchronization {
                override fun afterCommit() {
                    try {
                        emailSender.send(email)
                    } catch (e: Exception) {
                        log.warn("Falha ao enviar email de reset de senha para usuário $username: ${e.message}", e)
                    }
                }
            },
        )
    }
}
