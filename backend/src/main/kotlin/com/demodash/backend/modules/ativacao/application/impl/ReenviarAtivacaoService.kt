package com.demodash.backend.modules.ativacao.application.impl

import com.demodash.backend.modules.ativacao.application.port.GerarTokenAtivacaoUseCase
import com.demodash.backend.modules.ativacao.application.port.ReenviarAtivacaoUseCase
import com.demodash.backend.modules.ativacao.domain.exception.ReenvioLimitExceededException
import com.demodash.backend.modules.ativacao.domain.exception.UsuarioBloqueadoException
import com.demodash.backend.modules.ativacao.domain.exception.UsuarioJaAtivoException
import com.demodash.backend.modules.email.domain.port.EmailSender
import com.demodash.backend.modules.membro.domain.port.MembroRepository
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import com.github.benmanes.caffeine.cache.Cache
import com.github.benmanes.caffeine.cache.Caffeine
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.support.TransactionSynchronization
import org.springframework.transaction.support.TransactionSynchronizationManager
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.util.UUID

@Service
@Transactional
class ReenviarAtivacaoService(
    private val usuarioRepository: UsuarioRepository,
    private val membroRepository: MembroRepository,
    private val gerarTokenAtivacaoUseCase: GerarTokenAtivacaoUseCase,
    private val montarEmailAtivacaoService: MontarEmailAtivacaoService,
    private val emailSender: EmailSender,
    private val clock: Clock,
) : ReenviarAtivacaoUseCase {
    companion object {
        private val JANELA_REENVIO = Duration.ofMinutes(10)
        private const val LIMITE_REENVIO = 3
    }

    private val reenvioHistorico: Cache<UUID, MutableList<Instant>> by lazy {
        Caffeine
            .newBuilder()
            .expireAfterWrite(JANELA_REENVIO)
            .build()
    }

    override fun execute(username: String) {
        val usuario = usuarioRepository.findOneByUsername(username)

        // Contas bloqueadas por admin não podem receber reenvio — impede bypass de permissão.
        if (usuario.bloqueado) throw UsuarioBloqueadoException()
        // Apenas contas que ainda não completaram o setup inicial podem receber reenvio.
        if (!usuario.pendenteAtivacao) throw UsuarioJaAtivoException()

        verificarRateLimit(usuario.id)

        val nomeSaudacao =
            usuario.membroId?.let { membroRepository.findById(it)?.nome } ?: usuario.username

        val tokenClaro = gerarTokenAtivacaoUseCase.execute(usuario.id)
        val email =
            montarEmailAtivacaoService.montar(
                nomeMembro = nomeSaudacao,
                emailDestino = usuario.email,
                tokenClaro = tokenClaro,
            )

        TransactionSynchronizationManager.registerSynchronization(
            object : TransactionSynchronization {
                override fun beforeCommit(readOnly: Boolean) {
                    emailSender.send(email)
                }
            },
        )
    }

    private fun verificarRateLimit(usuarioId: UUID) {
        val agora = clock.instant()
        val entradas =
            reenvioHistorico.asMap().compute(usuarioId) { _, lista ->
                (lista ?: mutableListOf()).also { l ->
                    l.removeIf { it.isBefore(agora.minus(JANELA_REENVIO)) }
                }
            }!!
        if (entradas.size >= LIMITE_REENVIO) throw ReenvioLimitExceededException()
        entradas.add(agora)
    }
}
