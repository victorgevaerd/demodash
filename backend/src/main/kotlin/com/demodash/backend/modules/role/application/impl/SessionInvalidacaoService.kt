package com.demodash.backend.modules.role.application.impl

import com.demodash.backend.modules.role.application.port.SessionInvalidacaoUseCase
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
) : SessionInvalidacaoUseCase {
    private val log = LoggerFactory.getLogger(SessionInvalidacaoService::class.java)

    override fun invalidarSessoesDosUsuarios(emails: Collection<String>) {
        if (emails.isEmpty()) return

        val unique = emails.distinct()
        var invalidadas = 0
        val falhas = mutableListOf<String>()
        for (email in unique) {
            try {
                val sessions = sessionRepository.findByPrincipalName(email)
                sessions.forEach { (sessionId, _) -> sessionRepository.deleteById(sessionId) }
                invalidadas += sessions.size
            } catch (ex: Exception) {
                falhas += email
                log.warn("Falha ao invalidar sessões do usuário <$email>: ${ex.message}", ex)
            }
        }
        log.info("Invalidação de sessões concluída: $invalidadas sessão(ões), ${falhas.size} falha(s).")
    }

    override fun invalidarSessoesDosUsuariosComRole(roleId: UUID) =
        invalidarSessoesDosUsuarios(usuarioRepository.findEmailsByRoleId(roleId))
}
