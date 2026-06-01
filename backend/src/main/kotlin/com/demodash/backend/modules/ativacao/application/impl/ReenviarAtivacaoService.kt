package com.demodash.backend.modules.ativacao.application.impl

import com.demodash.backend.modules.ativacao.application.port.GerarTokenAtivacaoUseCase
import com.demodash.backend.modules.ativacao.application.port.ReenviarAtivacaoUseCase
import com.demodash.backend.modules.ativacao.domain.exception.ReenvioLimitExceededException
import com.demodash.backend.modules.ativacao.domain.exception.UsuarioJaAtivoException
import com.demodash.backend.modules.email.domain.port.EmailSender
import com.demodash.backend.modules.membro.domain.port.MembroRepository
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.support.TransactionSynchronization
import org.springframework.transaction.support.TransactionSynchronizationManager
import java.time.Clock
import java.time.Duration
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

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
    private val log = LoggerFactory.getLogger(ReenviarAtivacaoService::class.java)

    // See #52 — mapa sem eviction; UUIDs inativos nunca são purgados. Substituir por Caffeine Cache com expireAfterWrite.
    private val reenvioHistorico = ConcurrentHashMap<UUID, MutableList<java.time.Instant>>()

    override fun execute(username: String) {
        val usuario = usuarioRepository.findOneByUsername(username)

        if (usuario.ativo) throw UsuarioJaAtivoException()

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
                override fun afterCommit() {
                    try {
                        emailSender.send(email)
                    } catch (e: Exception) {
                        log.warn("Falha ao enviar email de ativação para usuário $username: ${e.message}", e)
                    }
                }
            },
        )
    }

    private fun verificarRateLimit(usuarioId: UUID) {
        val janela = Duration.ofMinutes(10)
        val limite = 3
        val agora = clock.instant()
        val entradas =
            reenvioHistorico.compute(usuarioId) { _, lista ->
                (lista ?: mutableListOf()).also { l ->
                    l.removeIf { it.isBefore(agora.minus(janela)) }
                }
            }!!
        if (entradas.size >= limite) throw ReenvioLimitExceededException()
        entradas.add(agora)
    }
}
