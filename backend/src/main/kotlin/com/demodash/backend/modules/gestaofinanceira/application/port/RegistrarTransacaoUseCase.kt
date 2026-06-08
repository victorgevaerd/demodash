package com.demodash.backend.modules.gestaofinanceira.application.port

import com.demodash.backend.modules.gestaofinanceira.domain.model.CategoriaTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.model.Transacao
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

fun interface RegistrarTransacaoUseCase {
    fun execute(command: RegistrarTransacaoCommand): Transacao

    data class RegistrarTransacaoCommand(
        val tipo: TipoTransacao,
        val categoria: CategoriaTransacao,
        val valor: BigDecimal,
        val descricao: String,
        val data: LocalDate,
        val comprovanteUrl: String?,
        val gestaoId: UUID?,
        val registradoPorId: UUID,
        val callerAuthorities: Collection<String>,
        val callerSuperuser: Boolean,
    )
}
