package com.demodash.backend.modules.usuario.application.impl

import com.demodash.backend.modules.role.domain.model.Role
import com.demodash.backend.modules.role.domain.port.RoleRepository
import com.demodash.backend.modules.usuario.application.port.GerenciarRolesUsuarioUseCase
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class GerenciarRolesUsuarioService(
    private val usuarioRepository: UsuarioRepository,
    private val roleRepository: RoleRepository,
    private val validarAtribuicaoRoleService: ValidarAtribuicaoRoleService,
    private val atribuirRoleService: AtribuirRoleService,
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
    ) {
        val usuario = usuarioRepository.findOneByUsername(username)
        validarAtribuicaoRoleService.validar(roleIds, callerSuperuser)
        atribuirRoleService.atribuirRoles(usuario.id, roleIds)
    }
}
