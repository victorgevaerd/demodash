package com.demodash.backend.modules.usuario.domain.port

import com.demodash.backend.modules.usuario.domain.model.Usuario
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import java.util.UUID

interface UsuarioRepository {
    fun save(usuario: Usuario): Usuario

    fun update(usuario: Usuario): Usuario

    fun findAll(): List<Usuario>

    fun findAll(
        pageable: Pageable,
        incluirInativos: Boolean,
    ): Page<Usuario>

    fun findByUsername(username: String): Usuario?

    fun findOneByUsername(username: String): Usuario

    fun findByEmail(email: String): Usuario?

    fun findOneByEmail(email: String): Usuario

    fun findById(id: UUID): Usuario?

    fun findOneById(id: UUID): Usuario

    fun existsBySuperuserTrue(): Boolean

    fun countSuperusersAtivos(): Long

    fun findPermissoesByEmail(email: String): Set<String>

    fun findEmailsByRoleId(roleId: UUID): List<String>

    fun findEmailsByIds(ids: Collection<UUID>): List<String>

    fun findActiveUsersByRoleId(roleId: UUID): List<Usuario>
}
