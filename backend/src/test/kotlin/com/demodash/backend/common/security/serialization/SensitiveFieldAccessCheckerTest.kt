package com.demodash.backend.common.security.serialization

import com.demodash.backend.common.security.AuthorizablePrincipal
import com.demodash.backend.common.security.permissao.Permissao
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.util.UUID

class SensitiveFieldAccessCheckerTest {
    private fun annotation(
        authority: Array<Permissao> = emptyArray(),
        superuserOnly: Boolean = false,
        allowOwner: Boolean = false,
    ): SensitiveField =
        java.lang.reflect.Proxy.newProxyInstance(
            SensitiveField::class.java.classLoader,
            arrayOf(SensitiveField::class.java),
        ) { _, method, _ ->
            when (method.name) {
                "authority" -> authority
                "superuserOnly" -> superuserOnly
                "allowOwner" -> allowOwner
                "annotationType" -> SensitiveField::class.java
                else -> null
            }
        } as SensitiveField

    private fun principal(
        isSuperuser: Boolean = false,
        authorityNames: Set<String> = emptySet(),
        principalId: UUID = UUID.randomUUID(),
    ): AuthorizablePrincipal =
        object : AuthorizablePrincipal {
            override val principalId = principalId
            override val isSuperuser = isSuperuser
            override val authorityNames = authorityNames
        }

    private val fixedId = UUID.fromString("00000000-0000-0000-0000-000000000001")
    private val otherId = UUID.fromString("00000000-0000-0000-0000-000000000002")

    @Nested
    @DisplayName("Principal nulo (anônimo)")
    inner class PrincipalNulo {
        @Test
        fun `retorna false para qualquer anotacao`() {
            assertThat(SensitiveFieldAccessChecker.canRead(annotation(), null, null)).isFalse()
            assertThat(SensitiveFieldAccessChecker.canRead(annotation(superuserOnly = true), null, null)).isFalse()
            assertThat(
                SensitiveFieldAccessChecker.canRead(
                    annotation(authority = arrayOf(Permissao.USUARIO_LISTAR)),
                    null,
                    null,
                ),
            ).isFalse()
            assertThat(SensitiveFieldAccessChecker.canRead(annotation(allowOwner = true), null, null)).isFalse()
        }
    }

    @Nested
    @DisplayName("Superuser")
    inner class Superuser {
        private val superuser = principal(isSuperuser = true)

        @Test
        fun `retorna true independente da anotacao`() {
            assertThat(SensitiveFieldAccessChecker.canRead(annotation(), null, superuser)).isTrue()
            assertThat(SensitiveFieldAccessChecker.canRead(annotation(superuserOnly = true), null, superuser)).isTrue()
            assertThat(
                SensitiveFieldAccessChecker.canRead(
                    annotation(authority = arrayOf(Permissao.USUARIO_LISTAR)),
                    null,
                    superuser,
                ),
            ).isTrue()
        }
    }

    @Nested
    @DisplayName("superuserOnly=true")
    inner class SuperuserOnly {
        private val nonSuperuser = principal(authorityNames = setOf(Permissao.USUARIO_LISTAR.codigo))

        @Test
        fun `retorna false para nao-superuser mesmo com authority`() {
            assertThat(
                SensitiveFieldAccessChecker.canRead(
                    annotation(superuserOnly = true, authority = arrayOf(Permissao.USUARIO_LISTAR)),
                    null,
                    nonSuperuser,
                ),
            ).isFalse()
        }
    }

    @Nested
    @DisplayName("allowOwner")
    inner class AllowOwner {
        @Test
        fun `retorna true quando bean implementa OwnedResource e id bate`() {
            val p = principal(principalId = fixedId)
            val bean =
                object : OwnedResource {
                    override val ownerId = fixedId
                }
            assertThat(SensitiveFieldAccessChecker.canRead(annotation(allowOwner = true), bean, p)).isTrue()
        }

        @Test
        fun `retorna false quando id nao bate`() {
            val p = principal(principalId = fixedId)
            val bean =
                object : OwnedResource {
                    override val ownerId = otherId
                }
            assertThat(SensitiveFieldAccessChecker.canRead(annotation(allowOwner = true), bean, p)).isFalse()
        }

        @Test
        fun `retorna false quando bean nao implementa OwnedResource`() {
            val p = principal(principalId = fixedId)
            assertThat(
                SensitiveFieldAccessChecker.canRead(annotation(allowOwner = true), "string-nao-owned", p),
            ).isFalse()
        }

        @Test
        fun `retorna false quando ownerId e null`() {
            val p = principal(principalId = fixedId)
            val bean =
                object : OwnedResource {
                    override val ownerId: UUID? = null
                }
            assertThat(SensitiveFieldAccessChecker.canRead(annotation(allowOwner = true), bean, p)).isFalse()
        }

        @Test
        fun `retorna false quando bean e null`() {
            val p = principal(principalId = fixedId)
            assertThat(SensitiveFieldAccessChecker.canRead(annotation(allowOwner = true), null, p)).isFalse()
        }
    }

    @Nested
    @DisplayName("authority")
    inner class Authority {
        @Test
        fun `retorna true quando authority confere`() {
            val p = principal(authorityNames = setOf(Permissao.USUARIO_LISTAR.codigo, Permissao.ROLE_LISTAR.codigo))
            assertThat(
                SensitiveFieldAccessChecker.canRead(annotation(authority = arrayOf(Permissao.ROLE_LISTAR)), null, p),
            ).isTrue()
        }

        @Test
        fun `retorna false quando authority nao confere`() {
            val p = principal(authorityNames = setOf(Permissao.USUARIO_LISTAR.codigo))
            assertThat(
                SensitiveFieldAccessChecker.canRead(annotation(authority = arrayOf(Permissao.ROLE_DELETAR)), null, p),
            ).isFalse()
        }

        @Test
        fun `retorna false quando authority vazia e nao superuser`() {
            val p = principal(authorityNames = setOf(Permissao.USUARIO_LISTAR.codigo))
            assertThat(SensitiveFieldAccessChecker.canRead(annotation(authority = emptyArray()), null, p)).isFalse()
        }
    }

    @Nested
    @DisplayName("combinacoes OR")
    inner class Combinacoes {
        @Test
        fun `authority OR owner — owner basta mesmo sem authority`() {
            val p = principal(principalId = fixedId, authorityNames = emptySet())
            val bean =
                object : OwnedResource {
                    override val ownerId = fixedId
                }
            assertThat(
                SensitiveFieldAccessChecker.canRead(
                    annotation(authority = arrayOf(Permissao.ROLE_DELETAR), allowOwner = true),
                    bean,
                    p,
                ),
            ).isTrue()
        }

        @Test
        fun `authority OR owner — authority basta mesmo sem ser owner`() {
            val p = principal(principalId = otherId, authorityNames = setOf(Permissao.ROLE_DELETAR.codigo))
            val bean =
                object : OwnedResource {
                    override val ownerId = fixedId
                }
            assertThat(
                SensitiveFieldAccessChecker.canRead(
                    annotation(authority = arrayOf(Permissao.ROLE_DELETAR), allowOwner = true),
                    bean,
                    p,
                ),
            ).isTrue()
        }
    }
}
