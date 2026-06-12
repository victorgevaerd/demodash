package com.demodash.backend.modules.frequencia.infrastructure.web.mapper

import com.demodash.backend.modules.frequencia.domain.model.HistoricoFrequenciaMembro
import com.demodash.backend.modules.frequencia.domain.model.ItemChamadaEvento
import com.demodash.backend.modules.frequencia.domain.model.ItemHistoricoFrequencia
import com.demodash.backend.modules.frequencia.domain.model.ResumoFrequenciaMembro
import com.demodash.backend.modules.frequencia.infrastructure.web.dto.HistoricoFrequenciaMembroResponse
import com.demodash.backend.modules.frequencia.infrastructure.web.dto.ItemChamadaEventoResponse
import com.demodash.backend.modules.frequencia.infrastructure.web.dto.ItemHistoricoFrequenciaResponse
import com.demodash.backend.modules.frequencia.infrastructure.web.dto.ResumoFrequenciaMembroResponse
import org.mapstruct.Mapper

@Mapper(componentModel = "spring")
interface FrequenciaWebMapper {
    fun toItemChamadaResponse(item: ItemChamadaEvento): ItemChamadaEventoResponse

    fun toItemHistoricoResponse(item: ItemHistoricoFrequencia): ItemHistoricoFrequenciaResponse

    fun toHistoricoResponse(historico: HistoricoFrequenciaMembro): HistoricoFrequenciaMembroResponse

    fun toResumoResponse(resumo: ResumoFrequenciaMembro): ResumoFrequenciaMembroResponse
}
