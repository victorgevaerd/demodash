package com.demodash.backend.modules.usuario.application.impl

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.role.domain.exception.PermissaoSistemaRequerAdminException
import com.demodash.backend.modules.role.domain.model.Role
import com.demodash.backend.modules.role.domain.port.RoleRepository
import com.demodash.backend.modules.usuario.application.port.ValidarAtribuicaoRoleUseCase
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Component
@Transactional(readOnly = true)
class ValidarAtribuicaoRoleService(
    private val roleRepository: RoleRepository,
) : ValidarAtribuicaoRoleUseCase {
    /**
     * Valida a transição de roles inspecionando o **delta** (adicionadas ∪ removidas).
     *
     * Um não-superuser não pode conceder *nem remover* uma role que contenha permissão `sistema=true`.
     * Isso fecha o vetor de escalada (adicionar role sistema) e o de sabotagem (remover role sistema
     * de outro usuário) de forma simétrica nos dois eixos de atribuição.
     */
    override fun validar(
        rolesAtuais: Set<UUID>,
        rolesNovas: Set<UUID>,
        superuser: Boolean,
    ): List<Role> {
        if (rolesNovas.isEmpty() && rolesAtuais.isEmpty()) return emptyList()

        // Carrega todas as roles necessárias para validação (novas + removidas)
        val todosIds = rolesNovas + rolesAtuais
        val encontradas: Map<UUID, Role> = roleRepository.findAllByIdIn(todosIds).associateBy { it.id }

        // Not-found: somente sobre as roles que serão atribuídas (novas)
        val naoEncontradas = rolesNovas - encontradas.keys
        if (naoEncontradas.isNotEmpty()) {
            throw ResourceNotFoundException("Perfil", naoEncontradas.first().toString())
        }

        if (!superuser) {
            val adicionadas = rolesNovas - rolesAtuais
            val removidas = rolesAtuais - rolesNovas
            val delta = (adicionadas + removidas).mapNotNull { encontradas[it] }

            if (delta.any { role -> role.permissions.any { it.sistema } }) {
                throw PermissaoSistemaRequerAdminException()
            }
        }

        return rolesNovas.mapNotNull { encontradas[it] }
    }
}
