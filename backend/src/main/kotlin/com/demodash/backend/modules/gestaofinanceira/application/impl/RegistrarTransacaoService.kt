package com.demodash.backend.modules.gestaofinanceira.application.impl

import com.demodash.backend.common.exception.domain.ApiException
import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.common.exception.domain.ValidacaoException
import com.demodash.backend.common.security.permissao.Permissao
import com.demodash.backend.modules.gestaofinanceira.application.port.RegistrarTransacaoUseCase
import com.demodash.backend.modules.gestaofinanceira.domain.model.TipoTransacao
import com.demodash.backend.modules.gestaofinanceira.domain.model.Transacao
import com.demodash.backend.modules.gestaofinanceira.domain.port.CategoriaFinanceiraRepository
import com.demodash.backend.modules.gestaofinanceira.domain.port.TransacaoRepository
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock

@Service
@Transactional
class RegistrarTransacaoService(
    private val transacaoRepository: TransacaoRepository,
    private val categoriaFinanceiraRepository: CategoriaFinanceiraRepository,
    private val clock: Clock,
) : RegistrarTransacaoUseCase {
    override fun execute(command: RegistrarTransacaoUseCase.RegistrarTransacaoCommand): Transacao {
        val permissaoNecessaria =
            when (command.tipo) {
                TipoTransacao.ENTRADA -> Permissao.FINANCEIRO_REGISTRAR_ENTRADA.codigo
                TipoTransacao.SAIDA -> Permissao.FINANCEIRO_REGISTRAR_SAIDA.codigo
            }

        if (!command.callerSuperuser && permissaoNecessaria !in command.callerAuthorities) {
            throw TipoTransacaoNaoAutorizadoException(command.tipo)
        }

        val categoria =
            categoriaFinanceiraRepository.findById(command.categoriaId)
                ?: throw ResourceNotFoundException("Categoria", command.categoriaId)

        if (categoria.tipo != command.tipo) {
            throw ValidacaoException(
                message = "A categoria '${categoria.nome}' não pertence ao tipo '${command.tipo.name}'.",
                details = mapOf("categoriaId" to "Categoria incompatível com o tipo da transação."),
            )
        }

        val transacao =
            Transacao.create(
                tipo = command.tipo,
                categoria = categoria,
                valor = command.valor,
                descricao = command.descricao,
                data = command.data,
                comprovanteUrl = command.comprovanteUrl,
                registradoPorId = command.registradoPorId,
                clock = clock,
            )

        return transacaoRepository.salvar(transacao)
    }
}

class TipoTransacaoNaoAutorizadoException(
    tipo: TipoTransacao,
) : ApiException(
        message = "Usuário não possui permissão para registrar transações do tipo '${tipo.name}'.",
        httpStatus = HttpStatus.FORBIDDEN,
        errorCode = "TIPO_TRANSACAO_NAO_AUTORIZADO",
        userAction = "Você não tem permissão para registrar esse tipo de transação.",
    )
