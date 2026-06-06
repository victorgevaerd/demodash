package com.demodash.backend.codegen

import com.demodash.backend.common.security.permissao.Permissao
import java.io.File

private const val OUTPUT_PATH = "../frontend/src/lib/auth/permissions.generated.ts"

private val HEADER =
    """
    // AUTO-GENERATED — não editar manualmente.
    // Para regenerar: ./mvnw exec:java@gen-permissions-ts
    // Fonte: backend enum Permissao
    """.trimIndent()

fun main(args: Array<String>) {
    val mode = args.firstOrNull() ?: "generate"
    val expected = buildContent()
    val out = File(OUTPUT_PATH)
    when (mode) {
        "generate" -> {
            out.parentFile.mkdirs()
            out.writeText(expected)
            println("Gerado: ${out.canonicalPath}")
        }
        "check" -> {
            val actual = if (out.exists()) out.readText() else ""
            if (actual != expected) {
                val msg =
                    "DRIFT: ${out.canonicalPath} está fora de sincronia com o enum Permissao.\n" +
                        "Execute ./mvnw exec:java@gen-permissions-ts e commit o arquivo gerado."
                System.err.println(msg)
                throw IllegalStateException(msg)
            }
            println("OK: permissions.generated.ts está em sincronia com o enum Permissao.")
        }
        else -> error("Modo desconhecido: $mode (use 'generate' ou 'check')")
    }
}

private fun buildContent(): String =
    buildString {
        appendLine(HEADER)
        appendLine()
        appendLine("export const Permissions = {")
        Permissao.entries.forEach { appendLine("  ${it.name}: '${it.codigo}',") }
        appendLine("} as const")
        appendLine()
        appendLine("export type Permission = (typeof Permissions)[keyof typeof Permissions]")
        appendLine()
        appendLine("export const PermissionModules: Record<Permission, string> = {")
        Permissao.entries.forEach { appendLine("  '${it.codigo}': '${it.modulo.name}',") }
        appendLine("}")
        appendLine()
        appendLine("export const PermissionModuleLabels: Record<string, string> = {")
        Permissao.entries.distinctBy { it.modulo }.forEach { appendLine("  ${it.modulo.name}: '${it.modulo.label}',") }
        appendLine("}")
        appendLine()
        appendLine("export const PermissionActionLabels: Record<Permission, string> = {")
        Permissao.entries.forEach { appendLine("  '${it.codigo}': '${it.acaoLabel}',") }
        appendLine("}")
        appendLine()
        appendLine("export const PermissionsByModule: Record<string, readonly Permission[]> = {")
        Permissao.entries.groupBy { it.modulo }.forEach { (modulo, permissoes) ->
            val entries = permissoes.joinToString(", ") { "'${it.codigo}'" }
            appendLine("  ${modulo.name}: [$entries],")
        }
        appendLine("}")
        appendLine()
        appendLine("export const SystemPermissions: ReadonlySet<Permission> = new Set([")
        Permissao.entries.filter { it.sistema }.forEach { appendLine("  '${it.codigo}',") }
        appendLine("])")
    }
