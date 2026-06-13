package com.demodash.backend.modules.calendario.domain.port

import com.demodash.backend.modules.calendario.domain.model.Evento
import com.demodash.backend.modules.calendario.domain.model.TipoEvento
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import java.time.LocalDate
import java.util.UUID

data class EventoFiltros(
    val de: LocalDate? = null,
    val ate: LocalDate? = null,
    val tipo: TipoEvento? = null,
)

interface EventoRepository {
    fun salvar(evento: Evento): Evento

    fun buscarPorId(id: UUID): Evento?

    fun buscarPorIds(ids: Collection<UUID>): List<Evento>

    fun listar(
        filtros: EventoFiltros,
        pageable: Pageable,
    ): Page<Evento>

    fun atualizar(evento: Evento): Evento

    fun deletar(id: UUID)
}
