package com.demodash.backend.modules.frequencia.domain.port

import com.demodash.backend.modules.frequencia.domain.model.RegistroPresenca
import com.demodash.backend.modules.frequencia.domain.model.ResumoFrequenciaMembro
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import java.util.UUID

interface RegistroPresencaRepository {
    /** Persiste (insere ou atualiza) todos os registros da lista. */
    fun salvarTodos(registros: List<RegistroPresenca>): List<RegistroPresenca>

    /** Retorna todos os registros de presença de um evento. */
    fun buscarPorEvento(eventoId: UUID): List<RegistroPresenca>

    /** Retorna todos os registros de presença de um membro. */
    fun buscarPorMembro(membroId: UUID): List<RegistroPresenca>

    /**
     * Retorna resumo agregado de frequência (totais + percentual) por membro, paginado.
     * Apenas membros com ao menos um registro aparecem na lista.
     */
    fun listarResumoPorMembro(pageable: Pageable): Page<ResumoFrequenciaMembro>

    /** Conta quantos registros de um membro tiveram [presente] = true. */
    fun contarPresencasPorMembro(membroId: UUID): Long

    /** Conta quantos registros existem para um membro (total de eventos com chamada feita). */
    fun contarRegistrosPorMembro(membroId: UUID): Long
}
