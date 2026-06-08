package com.demodash.backend.modules.calendario.infrastructure.persistence.repository

import com.demodash.backend.modules.calendario.infrastructure.persistence.entity.EventoEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import java.util.UUID

interface EventoJpaRepository :
    JpaRepository<EventoEntity, UUID>,
    JpaSpecificationExecutor<EventoEntity>
