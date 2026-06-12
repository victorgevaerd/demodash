package com.demodash.backend.modules.usuario.infrastructure.security

import com.demodash.backend.common.security.AuthorizablePrincipal
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.userdetails.UserDetails
import java.util.UUID

class UsuarioPrincipal(
    val usuarioId: UUID,
    val usuarioUsername: String,
    val usuarioEmail: String,
    val membroId: UUID?,
    val superuser: Boolean,
    val bloqueado: Boolean,
    val pendenteAtivacao: Boolean,
    val deveAlterarSenha: Boolean,
    private val passwordHash: String,
    private val grantedAuthorities: Collection<GrantedAuthority>,
) : UserDetails,
    AuthorizablePrincipal {
    override fun getAuthorities(): Collection<GrantedAuthority> = grantedAuthorities

    override fun getPassword(): String = passwordHash

    // Spring Security usa getUsername() como identificador de sessão — retorna o email,
    // que é o campo usado por UserDetailsServiceImpl.loadUserByUsername.
    override fun getUsername(): String = usuarioEmail

    // pendenteAtivacao=true → conta ainda não configurada → DisabledException no login.
    override fun isEnabled(): Boolean = !pendenteAtivacao

    // bloqueado=true → ban por admin → LockedException no login.
    override fun isAccountNonLocked(): Boolean = !bloqueado

    override fun isAccountNonExpired(): Boolean = true

    override fun isCredentialsNonExpired(): Boolean = true

    // AuthorizablePrincipal — usado pelo @SensitiveField para filtragem de campos sensíveis
    override val principalId: UUID get() = usuarioId
    override val isSuperuser: Boolean get() = superuser
    override val authorityNames: Set<String> get() = grantedAuthorities.map { it.authority }.toSet()
}
