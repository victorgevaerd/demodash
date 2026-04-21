package com.demodash.backend.modules.usuario.infrastructure.security

import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.userdetails.UserDetails
import java.util.UUID

class UsuarioPrincipal(
    val usuarioId: UUID,
    val usuarioUsername: String,
    val usuarioEmail: String,
    val superuser: Boolean,
    val ativo: Boolean,
    val deveAlterarSenha: Boolean,
    private val passwordHash: String,
    private val grantedAuthorities: Collection<GrantedAuthority>,
) : UserDetails {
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
}
