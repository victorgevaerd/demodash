package com.demodash.backend.common.security.serialization

import com.demodash.backend.common.security.AuthorizablePrincipal
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.util.UUID

class SensitiveFieldAccessCheckerTest {
    private fun annotation(
        authority: String = "",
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
            assertThat(SensitiveFieldAccessChecker.canRead(annotation(authority = "X:Y"), null, null)).isFalse()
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
            assertThat(SensitiveFieldAccessChecker.canRead(annotation(authority = "X:Y"), null, superuser)).isTrue()
        }
    }

    @Nested
    @DisplayName("superuserOnly=true")
    inner class SuperuserOnly {
        private val nonSuperuser = principal(authorityNames = setOf("X:Y"))

        @Test
        fun `retorna false para nao-superuser mesmo com authority`() {
            assertThat(
                SensitiveFieldAccessChecker.canRead(
                    annotation(superuserOnly = true, authority = "X:Y"),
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
            val p = principal(authorityNames = setOf("A:B", "C:D"))
            assertThat(SensitiveFieldAccessChecker.canRead(annotation(authority = "C:D"), null, p)).isTrue()
        }

        @Test
        fun `retorna false quando authority nao confere`() {
            val p = principal(authorityNames = setOf("A:B"))
            assertThat(SensitiveFieldAccessChecker.canRead(annotation(authority = "X:Y"), null, p)).isFalse()
        }

        @Test
        fun `retorna false quando authority em branco e nao superuser`() {
            val p = principal(authorityNames = setOf("A:B"))
            assertThat(SensitiveFieldAccessChecker.canRead(annotation(authority = ""), null, p)).isFalse()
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
                SensitiveFieldAccessChecker.canRead(annotation(authority = "X:Y", allowOwner = true), bean, p),
            ).isTrue()
        }

        @Test
        fun `authority OR owner — authority basta mesmo sem ser owner`() {
            val p = principal(principalId = otherId, authorityNames = setOf("X:Y"))
            val bean =
                object : OwnedResource {
                    override val ownerId = fixedId
                }
            assertThat(
                SensitiveFieldAccessChecker.canRead(annotation(authority = "X:Y", allowOwner = true), bean, p),
            ).isTrue()
        }
    }
}
