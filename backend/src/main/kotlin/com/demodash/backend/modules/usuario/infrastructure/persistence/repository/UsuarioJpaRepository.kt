package com.demodash.backend.modules.usuario.infrastructure.persistence.repository

import com.demodash.backend.modules.usuario.infrastructure.persistence.entity.UsuarioEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface UsuarioJpaRepository : JpaRepository<UsuarioEntity, UUID> {
    fun findByUsernameIgnoreCase(username: String): UsuarioEntity?

    fun findByEmailIgnoreCase(email: String): UsuarioEntity?

    fun existsBySuperuserTrue(): Boolean
}
