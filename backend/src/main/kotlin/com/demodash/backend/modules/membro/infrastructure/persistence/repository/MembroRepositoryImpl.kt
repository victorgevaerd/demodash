package com.demodash.backend.modules.membro.infrastructure.persistence.repository

import com.demodash.backend.modules.membro.domain.model.Membro
import com.demodash.backend.modules.membro.domain.port.MembroRepository
import com.demodash.backend.modules.membro.infrastructure.persistence.mapper.MembroPersistenceMapper
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository("membroRepositoryImpl")
class MembroRepositoryImpl(
    private val jpaRepository: MembroJpaRepository,
    private val mapper: MembroPersistenceMapper,
) : MembroRepository {
    override fun save(membro: Membro): Membro = mapper.toDomain(jpaRepository.save(mapper.toEntity(membro)))

    override fun findById(id: UUID): Membro? =
        jpaRepository
            .findById(id)
            .orElse(null)
            ?.let { mapper.toDomain(it) }

    override fun findByEmail(email: String): Membro? =
        jpaRepository.findByEmailIgnoreCase(email)?.let { mapper.toDomain(it) }

    override fun findByIdDeMolay(idDeMolay: String): Membro? =
        jpaRepository.findByIdDeMolay(idDeMolay)?.let { mapper.toDomain(it) }

    override fun listarTodos(): List<Membro> = jpaRepository.findAll().map(mapper::toDomain)

    override fun findAllByIds(ids: Collection<UUID>): List<Membro> =
        jpaRepository.findAllById(ids).map(mapper::toDomain)

    override fun existsByEmail(email: String): Boolean = jpaRepository.existsByEmailIgnoreCase(email)

    override fun existsByIdDeMolay(idDeMolay: String): Boolean = jpaRepository.existsByIdDeMolay(idDeMolay)
}
