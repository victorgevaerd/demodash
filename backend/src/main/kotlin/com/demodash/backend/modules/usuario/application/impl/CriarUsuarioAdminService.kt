package com.demodash.backend.modules.usuario.application.impl

import com.demodash.backend.common.application.port.PasswordEncoderPort
import com.demodash.backend.modules.usuario.application.port.CriarUsuarioAdminUseCase
import com.demodash.backend.modules.usuario.domain.model.Usuario
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock

@Service
@Transactional
class CriarUsuarioAdminService(
    private val usuarioRepository: UsuarioRepository,
    private val passwordEncoderPort: PasswordEncoderPort,
    private val clock: Clock,
) : CriarUsuarioAdminUseCase {
    override fun execute(command: CriarUsuarioAdminUseCase.CriarAdminCommand): Usuario {
        val passwordHash = passwordEncoderPort.encode(command.password)
        val admin =
            Usuario.create(
                username = command.username,
                email = command.email,
                passwordHash = passwordHash,
                clock = clock,
                superuser = true,
                bloqueado = false,
                pendenteAtivacao = false,
                deveAlterarSenha = true,
            )
        return usuarioRepository.save(admin)
    }
}
