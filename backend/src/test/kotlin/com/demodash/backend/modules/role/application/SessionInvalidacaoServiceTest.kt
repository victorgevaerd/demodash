package com.demodash.backend.modules.role.application

import com.demodash.backend.modules.role.application.impl.SessionInvalidacaoService
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.session.FindByIndexNameSessionRepository
import org.springframework.session.Session

@ExtendWith(MockitoExtension::class)
@DisplayName("SessionInvalidacaoService")
class SessionInvalidacaoServiceTest {
    @Mock private lateinit var sessionRepository: FindByIndexNameSessionRepository<Session>

    @Mock private lateinit var usuarioRepository: UsuarioRepository

    private lateinit var service: SessionInvalidacaoService

    @BeforeEach
    fun setUp() {
        service = SessionInvalidacaoService(sessionRepository, usuarioRepository)
    }

    @Test
    @DisplayName("Não deve acessar sessionRepository quando lista de e-mails é vazia")
    fun `nao acessa session repository com lista vazia`() {
        service.invalidarSessoesDosUsuarios(emptyList())

        verify(sessionRepository, never()).findByPrincipalName(any())
    }

    @Test
    @DisplayName("Deve deletar sessões de cada e-mail único")
    fun `deleta sessoes de cada email unico`() {
        val sessionId = "session-abc"
        val mockSession = org.mockito.Mockito.mock(Session::class.java)
        whenever(sessionRepository.findByPrincipalName(any()))
            .thenReturn(mapOf(sessionId to mockSession))

        service.invalidarSessoesDosUsuarios(listOf("a@ex.com", "b@ex.com"))

        verify(sessionRepository, times(2)).findByPrincipalName(any())
        verify(sessionRepository, times(2)).deleteById(sessionId)
    }

    @Test
    @DisplayName("Deve deduplicar e-mails e invalidar apenas uma vez por e-mail")
    fun `deduplica emails antes de invalidar`() {
        val sessionId = "session-xyz"
        val mockSession = org.mockito.Mockito.mock(Session::class.java)
        whenever(sessionRepository.findByPrincipalName("a@ex.com"))
            .thenReturn(mapOf(sessionId to mockSession))

        service.invalidarSessoesDosUsuarios(listOf("a@ex.com", "a@ex.com"))

        verify(sessionRepository, times(1)).findByPrincipalName("a@ex.com")
        verify(sessionRepository, times(1)).deleteById(sessionId)
    }

    @Test
    @DisplayName("Deve continuar invalidando demais usuários quando um falha")
    fun `continua apos falha em um email`() {
        whenever(sessionRepository.findByPrincipalName("a@ex.com"))
            .thenThrow(RuntimeException("erro"))
        val mockSession = org.mockito.Mockito.mock(Session::class.java)
        whenever(sessionRepository.findByPrincipalName("b@ex.com"))
            .thenReturn(mapOf("sid" to mockSession))

        service.invalidarSessoesDosUsuarios(listOf("a@ex.com", "b@ex.com"))

        verify(sessionRepository).findByPrincipalName("b@ex.com")
        verify(sessionRepository).deleteById("sid")
    }
}
