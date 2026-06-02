package com.demodash.backend.modules.usuario.infrastructure.persistence.repository

import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.usuario.domain.model.Usuario
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import com.demodash.backend.modules.usuario.infrastructure.persistence.mapper.UsuarioPersistenceMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Repository("usuarioRepositoryImpl")
@Transactional
class UsuarioRepositoryImpl(
    private val jpaRepository: UsuarioJpaRepository,
    private val mapper: UsuarioPersistenceMapper,
) : UsuarioRepository {
    override fun save(usuario: Usuario): Usuario {
        val entity = mapper.toEntity(usuario)
        // saveAndFlush garante que o row está visível para JdbcTemplate (ex.: AtribuirRoleService)
        // na mesma transação — o flush lazy do JPA não propagaria a inserção para JDBC cru.
        val savedEntity = jpaRepository.saveAndFlush(entity)
        return mapper.toDomain(savedEntity)
    }

    override fun update(usuario: Usuario): Usuario {
        val entity = mapper.toEntity(usuario)
        val updatedEntity = jpaRepository.save(entity)
        return mapper.toDomain(updatedEntity)
    }

    override fun findAll(): List<Usuario> {
        val entities = jpaRepository.findAll()
        return entities.map { mapper.toDomain(it) }
    }

    override fun findAll(
        pageable: Pageable,
        incluirInativos: Boolean,
    ): Page<Usuario> {
        val page = if (incluirInativos) jpaRepository.findAll(pageable) else jpaRepository.findAllByAtivoTrue(pageable)
        return page.map { mapper.toDomain(it) }
    }

    override fun findByUsername(username: String): Usuario? {
        val entity = jpaRepository.findByUsernameIgnoreCase(username)
        return entity?.let { mapper.toDomain(it) }
    }

    override fun findOneByUsername(username: String): Usuario {
        val entity =
            jpaRepository.findByUsernameIgnoreCase(username) ?: throw ResourceNotFoundException(
                resourceName = "Usuário",
                resourceId = username,
            )
        return entity.let { mapper.toDomain(it) }
    }

    override fun findByEmail(email: String): Usuario? {
        val entity = jpaRepository.findByEmailIgnoreCase(email)
        return entity?.let { mapper.toDomain(it) }
    }

    override fun findOneByEmail(email: String): Usuario {
        val entity =
            jpaRepository.findByEmailIgnoreCase(email) ?: throw ResourceNotFoundException(
                resourceName = "Usuário",
                resourceId = email,
            )
        return entity.let { mapper.toDomain(it) }
    }

    override fun findOneById(id: UUID): Usuario {
        val entity =
            jpaRepository.findById(id).orElseThrow {
                ResourceNotFoundException(resourceName = "Usuário", resourceId = id.toString())
            }
        return mapper.toDomain(entity)
    }

    override fun existsBySuperuserTrue(): Boolean = jpaRepository.existsBySuperuserTrue()

    override fun countSuperusersAtivos(): Long = jpaRepository.countBySuperuserTrueAndAtivoTrue()

    override fun findPermissoesByEmail(email: String): Set<String> =
        jpaRepository.findPermissionNomesByEmailIgnoreCase(email).toSet()

    override fun findEmailsByRoleId(roleId: UUID): List<String> = jpaRepository.findEmailsByRoleId(roleId)

    override fun findEmailsByIds(ids: Collection<UUID>): List<String> =
        if (ids.isEmpty()) emptyList() else jpaRepository.findEmailsByIds(ids)

    override fun findActiveUsersByRoleId(roleId: UUID): List<Usuario> =
        jpaRepository.findActiveUsersByRoleId(roleId).map { mapper.toDomain(it) }
}
