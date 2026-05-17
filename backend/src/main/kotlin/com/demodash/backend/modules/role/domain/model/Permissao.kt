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
    val modulo: String,
    val moduloLabel: String,
    val acaoLabel: String,
) {
    USUARIO_CRIAR("USUARIO:CRIAR", true, "USUARIO", "Usuários", "Criar"),
    USUARIO_LISTAR("USUARIO:LISTAR", false, "USUARIO", "Usuários", "Listar"),
    USUARIO_EDITAR("USUARIO:EDITAR", true, "USUARIO", "Usuários", "Editar"),
    USUARIO_DESATIVAR("USUARIO:DESATIVAR", false, "USUARIO", "Usuários", "Desativar"),
    USUARIO_REENVIAR_ATIVACAO("USUARIO:REENVIAR_ATIVACAO", false, "USUARIO", "Usuários", "Reenviar ativação"),
    USUARIO_RESETAR_SENHA("USUARIO:RESETAR_SENHA", true, "USUARIO", "Usuários", "Resetar senha"),
    USUARIO_LER_COMPLETO("USUARIO:LER_COMPLETO", false, "USUARIO", "Usuários", "Ler informações completas"),
    ROLE_CRIAR("ROLE:CRIAR", true, "ROLE", "Perfis", "Criar"),
    ROLE_LISTAR("ROLE:LISTAR", false, "ROLE", "Perfis", "Listar"),
    ROLE_EDITAR("ROLE:EDITAR", true, "ROLE", "Perfis", "Editar"),
    ROLE_DELETAR("ROLE:DELETAR", true, "ROLE", "Perfis", "Excluir"),
    PERMISSION_LISTAR("PERMISSION:LISTAR", false, "PERMISSION", "Permissões", "Listar"),
    ;

    companion object {
        fun byCodigo(codigo: String): Permissao? = entries.firstOrNull { it.codigo == codigo }
    }
}
