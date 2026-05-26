package com.demodash.backend.modules.role.application.impl

import com.demodash.backend.modules.role.application.port.ListarRolesUseCase
import com.demodash.backend.modules.role.domain.model.Role
import com.demodash.backend.modules.role.domain.port.RoleRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service

@Service
class ListarRolesService(
    private val roleRepository: RoleRepository,
) : ListarRolesUseCase {
    override fun execute(
        superuser: Boolean,
        pageable: Pageable,
    ): Page<Role> =
        if (superuser) {
            roleRepository.findAll(pageable)
        } else {
            roleRepository.findAllBySistema(false, pageable)
        }
}
