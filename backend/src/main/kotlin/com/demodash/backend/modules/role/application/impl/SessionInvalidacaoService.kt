package com.demodash.backend.modules.role.application.impl

import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.slf4j.LoggerFactory
import org.springframework.session.FindByIndexNameSessionRepository
import org.springframework.session.Session
import org.springframework.stereotype.Component
import java.util.UUID

@Component
class SessionInvalidacaoService(
    private val sessionRepository: FindByIndexNameSessionRepository<out Session>,
    private val usuarioRepository: UsuarioRepository,
) {
    private val log = LoggerFactory.getLogger(SessionInvalidacaoService::class.java)

    fun invalidarSessoesDoUsuariosComRole(roleId: UUID) {
        val emails = usuarioRepository.findEmailsByRoleId(roleId)
        if (emails.isEmpty()) return

        for (email in emails) {
            try {
                val sessions = sessionRepository.findByPrincipalName(email)
                sessions.forEach { (sessionId, _) ->
                    sessionRepository.deleteById(sessionId)
                }
                if (sessions.isNotEmpty()) {
                    log.info("Invalidadas ${sessions.size} sessão(ões) do usuário <$email> após alteração de perfil.")
                }
            } catch (ex: Exception) {
                log.warn("Falha ao invalidar sessões do usuário <$email>: ${ex.message}", ex)
            }
        }
    }
}
