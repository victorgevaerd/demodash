package com.demodash.backend.modules.usuario.infrastructure.security

import com.demodash.backend.common.security.AuthorizablePrincipal
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.userdetails.UserDetails
import java.util.UUID

class UsuarioPrincipal(
    val usuarioId: UUID,
    val usuarioUsername: String,
    val usuarioEmail: String,
    val superuser: Boolean,
    val bloqueado: Boolean,
    val pendenteAtivacao: Boolean,
    val deveAlterarSenha: Boolean,
    private val passwordHash: String,
    private val grantedAuthorities: Collection<GrantedAuthority>,
) : UserDetails,
    AuthorizablePrincipal {
    // Derivado, igual ao getter em Usuario.
    val ativo: Boolean get() = !bloqueado && !pendenteAtivacao

    override fun getAuthorities(): Collection<GrantedAuthority> = grantedAuthorities

    override fun getPassword(): String = passwordHash

    // Spring Security usa getUsername() como identificador de sessão — retorna o email,
    // que é o campo usado por UserDetailsServiceImpl.loadUserByUsername.
    override fun getUsername(): String = usuarioEmail

    // isEnabled() retorna ativo, fazendo o DaoAuthenticationProvider lançar DisabledException
    // automaticamente quando ativo=false, sem precisar de filtro adicional.
    override fun isEnabled(): Boolean = ativo

    override fun isAccountNonExpired(): Boolean = true

    override fun isCredentialsNonExpired(): Boolean = true

    override fun isAccountNonLocked(): Boolean = true

    // AuthorizablePrincipal — usado pelo @SensitiveField para filtragem de campos sensíveis
    override val principalId: UUID get() = usuarioId
    override val isSuperuser: Boolean get() = superuser
    override val authorityNames: Set<String> get() = grantedAuthorities.map { it.authority }.toSet()
}
