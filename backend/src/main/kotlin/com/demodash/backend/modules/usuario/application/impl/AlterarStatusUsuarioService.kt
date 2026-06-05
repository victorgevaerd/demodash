package com.demodash.backend.modules.usuario.application.impl

import com.demodash.backend.common.exception.domain.OperacaoInvalidaException
import com.demodash.backend.modules.usuario.application.port.AlterarStatusUsuarioUseCase
import com.demodash.backend.modules.usuario.domain.model.Usuario
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.util.UUID

@Service
@Transactional
class AlterarStatusUsuarioService(
    private val usuarioRepository: UsuarioRepository,
    private val clock: Clock,
) : AlterarStatusUsuarioUseCase {
    override fun desativar(
        username: String,
        callerId: UUID,
    ): Usuario {
        val usuario = usuarioRepository.findOneByUsername(username)

        if (usuario.id == callerId) {
            throw OperacaoInvalidaException(
                message = "Não é possível desativar a própria conta.",
                userAction = "Você não pode desativar a sua própria conta.",
            )
        }

        if (usuario.superuser && usuario.ativo && usuarioRepository.countSuperusersAtivos() <= 1) {
            throw OperacaoInvalidaException(
                message = "Não é possível desativar o último superusuário ativo.",
                userAction = "O sistema requer pelo menos um superusuário ativo.",
                errorCode = "ULTIMO_SUPERUSER",
            )
        }

        return usuarioRepository.update(usuario.copy(bloqueado = true, updatedAt = clock.instant()))
    }

    override fun reativar(username: String): Usuario {
        val usuario = usuarioRepository.findOneByUsername(username)
        // Levanta apenas o bloqueio; preserva pendenteAtivacao (um pendente+banido volta a pendente).
        if (!usuario.bloqueado) return usuario
        return usuarioRepository.update(usuario.copy(bloqueado = false, updatedAt = clock.instant()))
    }
}
