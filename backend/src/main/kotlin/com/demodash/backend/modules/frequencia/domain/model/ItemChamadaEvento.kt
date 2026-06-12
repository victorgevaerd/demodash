package com.demodash.backend.modules.frequencia.domain.model

import com.demodash.backend.modules.membro.domain.model.Membro
import java.util.UUID

/**
 * Item da chamada de um evento: o membro e, opcionalmente, se está presente.
 *
 * [presente] é `null` quando a chamada ainda não foi marcada para este membro neste evento.
 */
data class ItemChamadaEvento(
    val membroId: UUID,
    val membroNome: String,
    val presente: Boolean?,
) {
    companion object {
        fun de(
            membro: Membro,
            registro: RegistroPresenca?,
        ): ItemChamadaEvento =
            ItemChamadaEvento(
                membroId = membro.id,
                membroNome = membro.nome,
                presente = registro?.presente,
            )
    }
}
