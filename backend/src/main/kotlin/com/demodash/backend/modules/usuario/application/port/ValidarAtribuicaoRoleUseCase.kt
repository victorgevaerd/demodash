package com.demodash.backend.modules.usuario.application.port

import com.demodash.backend.modules.role.domain.model.Role
import java.util.UUID

interface ValidarAtribuicaoRoleUseCase {
    /**
     * Valida a transição de roles de um usuário.
     *
     * Inspeciona o **delta** (roles adicionadas ∪ roles removidas) e garante que um não-superuser
     * não consiga conceder *nem remover* uma role que contenha permissão `sistema=true`.
     * Isso fecha tanto o vetor de escalada de privilégios (adicionar role sistema) quanto o de
     * sabotagem (remover role sistema de outro usuário).
     *
     * @param rolesAtuais conjunto de IDs de roles que o usuário possui hoje (pode ser vazio
     *   para criação ou quando o eixo de atribuição não conhece o estado atual).
     * @param rolesNovas conjunto de IDs de roles que o usuário deve ter após a operação.
     * @param superuser se `true`, qualquer transição é permitida.
     * @return lista de [Role] correspondentes a [rolesNovas] (usada para evitar consulta dupla
     *   ao banco nos callers que precisam dos dados da role).
     */
    fun validar(
        rolesAtuais: Set<UUID>,
        rolesNovas: Set<UUID>,
        superuser: Boolean,
    ): List<Role>

    /**
     * Atalho para criação de usuário, onde não há estado anterior (conjunto atual = vazio).
     * Equivalente a `validar(emptySet(), rolesNovas, superuser)`.
     */
    fun validar(
        rolesNovas: Set<UUID>,
        superuser: Boolean,
    ): List<Role> = validar(emptySet(), rolesNovas, superuser)
}
