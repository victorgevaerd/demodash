package com.demodash.backend.config.bootstrap

import com.demodash.backend.modules.role.domain.model.Role
import com.demodash.backend.modules.role.domain.port.RoleRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.boot.DefaultApplicationArguments
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import java.util.UUID

@ExtendWith(MockitoExtension::class)
@DisplayName("BootstrapRolesRunner")
class BootstrapRolesRunnerTest {
    @Mock
    private lateinit var roleRepository: RoleRepository

    private val clock = Clock.fixed(Instant.EPOCH, ZoneOffset.UTC)

    private fun runner() = BootstrapRolesRunner(roleRepository, clock)

    private fun roleStub(nome: String = "Membro"): Role =
        Role(
            id = UUID.randomUUID(),
            nome = nome,
            descricao = null,
            sistema = false,
            padrao = true,
            permissions = emptySet(),
            createdAt = Instant.EPOCH,
            updatedAt = Instant.EPOCH,
        )

    @Nested
    @DisplayName("Sistema sem roles (count == 0)")
    inner class SistemaSemRoles {
        @Test
        @DisplayName("Deve criar todas as sementes quando nenhuma role existe no banco")
        fun `deve criar todas as sementes quando nenhuma role existe`() {
            whenever(roleRepository.count()).thenReturn(0L)
            whenever(roleRepository.countPadrao()).thenReturn(0L)
            whenever(roleRepository.existsByNomeIgnoreCase(any())).thenReturn(false)
            whenever(roleRepository.save(any())).thenAnswer { it.arguments[0] as Role }

            runner().run(DefaultApplicationArguments())

            verify(roleRepository).save(any())
        }

        @Test
        @DisplayName("Deve pular semente cujo nome já existe mesmo quando count == 0 (defesa)")
        fun `deve pular semente cujo nome ja existe mesmo quando count e zero`() {
            whenever(roleRepository.count()).thenReturn(0L)
            whenever(roleRepository.countPadrao()).thenReturn(0L)
            whenever(roleRepository.existsByNomeIgnoreCase("Membro")).thenReturn(true)

            runner().run(DefaultApplicationArguments())

            verify(roleRepository, never()).save(any())
        }
    }

    @Nested
    @DisplayName("Roles existem mas nenhuma é padrão (countPadrao == 0)")
    inner class RolesExistemSemPadrao {
        @Test
        @DisplayName("Deve criar semente padrão quando nome ainda não existe")
        fun `deve criar semente padrao quando nome ainda nao existe`() {
            whenever(roleRepository.count()).thenReturn(1L)
            whenever(roleRepository.countPadrao()).thenReturn(0L)
            whenever(roleRepository.existsByNomeIgnoreCase("Membro")).thenReturn(false)
            whenever(roleRepository.save(any())).thenAnswer { it.arguments[0] as Role }

            runner().run(DefaultApplicationArguments())

            verify(roleRepository).save(any())
        }

        @Test
        @DisplayName("Deve pular semente padrão quando role com mesmo nome já existe")
        fun `deve pular semente padrao quando role com mesmo nome ja existe`() {
            whenever(roleRepository.count()).thenReturn(1L)
            whenever(roleRepository.countPadrao()).thenReturn(0L)
            whenever(roleRepository.existsByNomeIgnoreCase("Membro")).thenReturn(true)

            runner().run(DefaultApplicationArguments())

            verify(roleRepository, never()).save(any())
        }
    }

    @Nested
    @DisplayName("Role padrão já existe (countPadrao >= 1)")
    inner class RolePadraoJaExiste {
        @Test
        @DisplayName("Não deve criar nada nem consultar nomes quando invariante já satisfeita")
        fun `nao deve criar nada nem consultar nomes quando invariante ja satisfeita`() {
            whenever(roleRepository.count()).thenReturn(1L)
            whenever(roleRepository.countPadrao()).thenReturn(1L)

            runner().run(DefaultApplicationArguments())

            verify(roleRepository, never()).existsByNomeIgnoreCase(any())
            verify(roleRepository, never()).save(any())
        }
    }

    @Nested
    @DisplayName("Semente criada tem os atributos corretos")
    inner class AtributosDaSemente {
        @Test
        @DisplayName("Role criado deve ter padrao=true, sistema=false e nome 'Membro'")
        fun `role criado deve ter atributos corretos`() {
            whenever(roleRepository.count()).thenReturn(0L)
            whenever(roleRepository.countPadrao()).thenReturn(0L)
            whenever(roleRepository.existsByNomeIgnoreCase(any())).thenReturn(false)

            var roleSalvo: Role? = null
            whenever(roleRepository.save(any())).thenAnswer { invocation ->
                roleSalvo = invocation.arguments[0] as Role
                roleSalvo
            }

            runner().run(DefaultApplicationArguments())

            assertThat(roleSalvo).isNotNull
            assertThat(roleSalvo!!.nome).isEqualTo("Membro")
            assertThat(roleSalvo!!.padrao).isTrue()
            assertThat(roleSalvo!!.sistema).isFalse()
            assertThat(roleSalvo!!.permissions).isEmpty()
            assertThat(roleSalvo!!.createdAt).isEqualTo(Instant.EPOCH)
        }
    }
}
