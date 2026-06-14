import type { z } from 'zod'

/**
 * Refinement zod compartilhado: valida que a data informada está no passado
 * (ex.: data de nascimento). Usar com `.refine(dataNoPassado.check, dataNoPassado.message)`.
 */
export const dataNoPassado = {
  check: (v: string) => new Date(v) < new Date(),
  message: 'A data de nascimento deve ser no passado.',
}

/** Aplica `dataNoPassado` a uma string schema zod. */
export function comDataNoPassado(schema: z.ZodString) {
  return schema.refine(dataNoPassado.check, dataNoPassado.message)
}
