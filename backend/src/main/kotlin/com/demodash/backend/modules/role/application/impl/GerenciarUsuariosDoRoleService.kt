package com.demodash.backend.modules.role.application.impl

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.role.application.port.GerenciarUsuariosDoRoleUseCase
import com.demodash.backend.modules.role.application.port.SessionInvalidacaoUseCase
import com.demodash.backend.modules.role.domain.port.RoleRepository
import com.demodash.backend.modules.usuario.application.port.AtribuirRoleUseCase
import com.demodash.backend.modules.usuario.application.port.ValidarAtribuicaoRoleUseCase
import com.demodash.backend.modules.usuario.domain.model.Usuario
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional(readOnly = true)
class GerenciarUsuariosDoRoleService(
    private val roleRepository: RoleRepository,
    private val usuarioRepository: UsuarioRepository,
    private val validarAtribuicaoRoleService: ValidarAtribuicaoRoleUseCase,
    private val atribuirRoleService: AtribuirRoleUseCase,
    private val sessionInvalidacaoService: SessionInvalidacaoUseCase,
) : GerenciarUsuariosDoRoleUseCase {
    override fun listarUsuarios(roleId: UUID): List<Usuario> {
        roleRepository.findById(roleId) ?: throw ResourceNotFoundException("Perfil", roleId.toString())
        return usuarioRepository.findActiveUsersByRoleId(roleId)
    }

    @Transactional
    override fun atualizarUsuarios(
        roleId: UUID,
        usuarioIds: Set<UUID>,
        callerSuperuser: Boolean,
        callerId: UUID,
    ) {
        validarAtribuicaoRoleService.validar(setOf(roleId), callerSuperuser)
        val afetados = atribuirRoleService.definirUsuariosDoRole(roleId, usuarioIds)
        if (afetados.isNotEmpty()) {
            sessionInvalidacaoService.invalidarSessoesDosUsuarios(usuarioRepository.findEmailsByIds(afetados))
        }
    }
}
