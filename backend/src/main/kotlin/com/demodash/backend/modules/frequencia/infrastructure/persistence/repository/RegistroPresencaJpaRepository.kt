package com.demodash.backend.modules.frequencia.infrastructure.persistence.repository

import com.demodash.backend.modules.frequencia.infrastructure.persistence.entity.RegistroPresencaEntity
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface RegistroPresencaJpaRepository : JpaRepository<RegistroPresencaEntity, UUID> {
    fun findByEventoId(eventoId: UUID): List<RegistroPresencaEntity>

    fun findByMembroId(membroId: UUID): List<RegistroPresencaEntity>

    fun findByEventoIdAndMembroId(
        eventoId: UUID,
        membroId: UUID,
    ): RegistroPresencaEntity?

    fun countByMembroIdAndPresenteTrue(membroId: UUID): Long

    fun countByMembroId(membroId: UUID): Long

    /**
     * Agrega contagens de presença por membro.
     *
     * Retorna projeção [MembroFrequenciaAgregado] com campos:
     * - membroId, totalRegistros, totalPresencas
     */
    @Query(
        """
        SELECT r.membroId as membroId,
               COUNT(r) as totalRegistros,
               SUM(CASE WHEN r.presente = true THEN 1 ELSE 0 END) as totalPresencas
        FROM RegistroPresencaEntity r
        GROUP BY r.membroId
        """,
    )
    fun agregarFrequenciaPorMembro(pageable: Pageable): Page<MembroFrequenciaAgregado>
}

/** Projeção JPQL para a query de agregação por membro. */
interface MembroFrequenciaAgregado {
    val membroId: UUID
    val totalRegistros: Long
    val totalPresencas: Long
}
