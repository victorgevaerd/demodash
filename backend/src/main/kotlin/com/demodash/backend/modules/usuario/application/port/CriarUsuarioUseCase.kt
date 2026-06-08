package com.demodash.backend.modules.usuario.application.port

import com.demodash.backend.modules.usuario.domain.model.Usuario
import java.time.LocalDate
import java.util.UUID

fun interface CriarUsuarioUseCase {
    fun execute(command: CriarUsuarioCommand): Usuario

    data class CriarUsuarioCommand(
        val username: String,
        val email: String,
        val nome: String,
        val idDeMolay: String,
        val dataNascimento: LocalDate,
        val dataIniciacao: LocalDate,
        val dataElevacao: LocalDate?,
        val roleIds: Set<UUID>,
        val callerSuperuser: Boolean,
        /** Indica se o caller possui USUARIO:ATRIBUIR_ROLE (ou é superuser). Quando false, o backend
         *  ignora [roleIds] e atribui apenas as roles padrão do sistema. */
        val callerPodeAtribuirRole: Boolean,
    )
}
