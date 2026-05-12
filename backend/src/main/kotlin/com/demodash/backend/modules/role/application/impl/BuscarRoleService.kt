package com.demodash.backend.modules.role.application.impl

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.role.application.port.BuscarRoleUseCase
import com.demodash.backend.modules.role.domain.model.Role
import com.demodash.backend.modules.role.domain.port.RoleRepository
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class BuscarRoleService(
    private val roleRepository: RoleRepository,
) : BuscarRoleUseCase {
    override fun execute(
        id: UUID,
        superuser: Boolean,
    ): Role =
        roleRepository.findById(id)
            ?: throw ResourceNotFoundException("Perfil", id.toString())
}
