package com.demodash.backend.modules.usuario.application.impl

import com.demodash.backend.modules.role.application.port.SessionInvalidacaoUseCase
import com.demodash.backend.modules.role.domain.exception.AutoAtribuicaoRoleException
import com.demodash.backend.modules.role.domain.model.Role
import com.demodash.backend.modules.role.domain.port.RoleRepository
import com.demodash.backend.modules.usuario.application.port.AtribuirRoleUseCase
import com.demodash.backend.modules.usuario.application.port.GerenciarRolesUsuarioUseCase
import com.demodash.backend.modules.usuario.application.port.ValidarAtribuicaoRoleUseCase
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional(readOnly = true)
class GerenciarRolesUsuarioService(
    private val usuarioRepository: UsuarioRepository,
    private val roleRepository: RoleRepository,
    private val validarAtribuicaoRoleService: ValidarAtribuicaoRoleUseCase,
    private val atribuirRoleService: AtribuirRoleUseCase,
    private val sessionInvalidacaoService: SessionInvalidacaoUseCase,
) : GerenciarRolesUsuarioUseCase {
    override fun listarRoles(username: String): List<Role> {
        val usuario = usuarioRepository.findOneByUsername(username)
        if (usuario.roleIds.isEmpty()) return emptyList()
        return roleRepository.findAllByIdIn(usuario.roleIds)
    }

    @Transactional
    override fun atualizarRoles(
        username: String,
        roleIds: Set<UUID>,
        callerSuperuser: Boolean,
        callerId: UUID,
    ) {
        val usuario = usuarioRepository.findOneByUsername(username)

        // Guard de auto-elevação: nenhum caller (nem superuser) altera os próprios perfis.
        // Separação de deveres — outro admin deve fazê-lo.
        if (callerId == usuario.id && usuario.roleIds != roleIds) {
            throw AutoAtribuicaoRoleException()
        }

        validarAtribuicaoRoleService.validar(usuario.roleIds, roleIds, callerSuperuser)
        if (atribuirRoleService.atribuirRoles(usuario.id, roleIds)) {
            sessionInvalidacaoService.invalidarSessoesDosUsuarios(listOf(usuario.email))
        }
    }
}
