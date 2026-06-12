package com.demodash.backend.modules.membro.domain.port

import com.demodash.backend.modules.membro.domain.model.Membro
import java.util.UUID

interface MembroRepository {
    fun save(membro: Membro): Membro

    fun findById(id: UUID): Membro?

    fun findByEmail(email: String): Membro?

    fun findByIdDeMolay(idDeMolay: String): Membro?

    fun listarTodos(): List<Membro>

    fun findAllByIds(ids: Collection<UUID>): List<Membro>

    fun existsByEmail(email: String): Boolean

    fun existsByIdDeMolay(idDeMolay: String): Boolean
}
