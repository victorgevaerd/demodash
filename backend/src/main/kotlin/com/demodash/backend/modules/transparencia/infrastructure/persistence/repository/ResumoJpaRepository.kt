package com.demodash.backend.modules.transparencia.infrastructure.persistence.repository

import com.demodash.backend.modules.gestaofinanceira.infrastructure.persistence.entity.TransacaoEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

// Repositório read-only para o módulo de transparência.
// Sem queries customizadas: a agregação e os filtros são aplicados em Kotlin
// para evitar problemas de type-binding de LocalDate em Hibernate 6 JPQL.
interface ResumoJpaRepository : JpaRepository<TransacaoEntity, UUID>
