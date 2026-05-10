package com.demodash.backend.modules.role.domain.model

/**
 * Catálogo de permissões do sistema. Fonte única de verdade para:
 * - DB (via [com.demodash.backend.config.bootstrap.PermissionsBootstrapRunner])
 * - Frontend (via codegen Maven `gen-permissions-ts`)
 *
 * TODO: quando vier o 2º enum cross-stack (ex.: StatusMembro, TipoTransacao), refatorar
 * para framework genérico Tier 2 com annotation @SharedWithFrontend(path = "..."). Ver CLAUDE.md.
 */
enum class Permissao(
    val codigo: String,
    val sistema: Boolean,
    val labelPt: String,
) {
    USUARIO_CRIAR("USUARIO:CRIAR", false, "Usuário > Criar"),
    USUARIO_LISTAR("USUARIO:LISTAR", false, "Usuário > Listar"),
    USUARIO_EDITAR("USUARIO:EDITAR", false, "Usuário > Editar"),
    USUARIO_DESATIVAR("USUARIO:DESATIVAR", false, "Usuário > Desativar"),
    ROLE_CRIAR("ROLE:CRIAR", true, "Perfil > Criar"),
    ROLE_LISTAR("ROLE:LISTAR", false, "Perfil > Listar"),
    ROLE_EDITAR("ROLE:EDITAR", true, "Perfil > Editar"),
    ROLE_DELETAR("ROLE:DELETAR", true, "Perfil > Excluir"),
    PERMISSION_LISTAR("PERMISSION:LISTAR", false, "Permissão > Listar"),
    ;

    companion object {
        fun byCodigo(codigo: String): Permissao? = entries.firstOrNull { it.codigo == codigo }
    }
}
