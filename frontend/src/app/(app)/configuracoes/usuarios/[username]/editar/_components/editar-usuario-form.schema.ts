import { z } from 'zod'

import { comDataNoPassado } from '@/lib/validation/datas'

export const editarUsuarioSchema = z
  .object({
    nome: z.string().min(2, 'Mínimo 2 caracteres.').max(120, 'Máximo 120 caracteres.'),
    idDeMolay: z.string().min(1, 'Obrigatório.').max(20, 'Máximo 20 caracteres.'),
    dataNascimento: comDataNoPassado(z.string().min(1, 'Obrigatório.')),
    dataIniciacao: z
      .string()
      .min(1, 'Obrigatório.')
      .refine(v => new Date(v) <= new Date(), 'A data de iniciação não pode ser futura.'),
    dataElevacao: z.string().nullable(),
  })
  .refine(
    data => {
      if (!data.dataElevacao) return true
      return new Date(data.dataElevacao) >= new Date(data.dataIniciacao)
    },
    { message: 'A data de elevação não pode ser anterior à iniciação.', path: ['dataElevacao'] }
  )
