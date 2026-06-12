import { z } from 'zod'

export const eventoSchema = z
  .object({
    titulo: z
      .string()
      .min(1, 'O título é obrigatório.')
      .max(150, 'O título deve ter no máximo 150 caracteres.'),
    descricao: z.string().max(500, 'A descrição deve ter no máximo 500 caracteres.').nullable(),
    tipo: z.enum(['SESSAO', 'REUNIAO', 'SOCIAL', 'EXTERNO', 'OUTRO'] as const, {
      message: 'Selecione um tipo de evento.',
    }),
    dataInicio: z.string().min(1, 'A data de início é obrigatória.'),
    dataFim: z.string().nullable(),
    diaInteiro: z.boolean(),
    local: z.string().max(255, 'O local deve ter no máximo 255 caracteres.').nullable(),
    participantesIds: z.array(z.string()),
  })
  .refine(
    data => {
      if (data.diaInteiro || !data.dataFim) return true
      return data.dataFim >= data.dataInicio
    },
    {
      message: 'A data de término deve ser igual ou posterior à data de início.',
      path: ['dataFim'],
    }
  )

export type EventoFormValues = z.infer<typeof eventoSchema>
