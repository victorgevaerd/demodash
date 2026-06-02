import { z } from 'zod'

const schema = z
  .object({
    nome: z.string().min(2, 'Mínimo 2 caracteres.').max(120, 'Máximo 120 caracteres.'),
    idDeMolay: z.string().min(1, 'Obrigatório.').max(20, 'Máximo 20 caracteres.'),
    dataNascimento: z
      .string()
      .min(1, 'Obrigatório.')
      .refine(v => new Date(v) < new Date(), 'A data de nascimento deve ser no passado.'),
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

const valid = {
  nome: 'João da Silva',
  idDeMolay: 'DM0001',
  dataNascimento: '2000-06-15',
  dataIniciacao: '2018-03-10',
  dataElevacao: null,
}

function firstIssue(error: z.ZodError, campo: string) {
  return error.issues.find(i => i.path[0] === campo)?.message
}

describe('schema editar-usuario-form', () => {
  it('aceita payload válido sem elevação', () => {
    expect(schema.safeParse(valid).success).toBe(true)
  })

  it('aceita payload válido com elevação posterior à iniciação', () => {
    const parsed = schema.safeParse({ ...valid, dataElevacao: '2020-05-20' })
    expect(parsed.success).toBe(true)
  })

  it('rejeita nome com menos de 2 caracteres', () => {
    const parsed = schema.safeParse({ ...valid, nome: 'X' })
    expect(parsed.success).toBe(false)
    if (parsed.success) return
    expect(firstIssue(parsed.error, 'nome')).toContain('2 caracteres')
  })

  it('rejeita nome com mais de 120 caracteres', () => {
    const parsed = schema.safeParse({ ...valid, nome: 'A'.repeat(121) })
    expect(parsed.success).toBe(false)
    if (parsed.success) return
    expect(firstIssue(parsed.error, 'nome')).toContain('120 caracteres')
  })

  it('rejeita idDeMolay vazio', () => {
    const parsed = schema.safeParse({ ...valid, idDeMolay: '' })
    expect(parsed.success).toBe(false)
    if (parsed.success) return
    expect(firstIssue(parsed.error, 'idDeMolay')).toContain('Obrigatório')
  })

  it('rejeita idDeMolay com mais de 20 caracteres', () => {
    const parsed = schema.safeParse({ ...valid, idDeMolay: 'A'.repeat(21) })
    expect(parsed.success).toBe(false)
    if (parsed.success) return
    expect(firstIssue(parsed.error, 'idDeMolay')).toContain('20 caracteres')
  })

  it('rejeita dataNascimento no futuro', () => {
    const futuro = new Date()
    futuro.setFullYear(futuro.getFullYear() + 1)
    const yyyy = String(futuro.getFullYear())
    const mm = String(futuro.getMonth() + 1).padStart(2, '0')
    const dd = String(futuro.getDate()).padStart(2, '0')
    const parsed = schema.safeParse({ ...valid, dataNascimento: `${yyyy}-${mm}-${dd}` })
    expect(parsed.success).toBe(false)
    if (parsed.success) return
    expect(firstIssue(parsed.error, 'dataNascimento')).toContain('passado')
  })

  it('rejeita dataIniciacao futura', () => {
    const futuro = new Date()
    futuro.setFullYear(futuro.getFullYear() + 1)
    const yyyy = String(futuro.getFullYear())
    const mm = String(futuro.getMonth() + 1).padStart(2, '0')
    const dd = String(futuro.getDate()).padStart(2, '0')
    const parsed = schema.safeParse({ ...valid, dataIniciacao: `${yyyy}-${mm}-${dd}` })
    expect(parsed.success).toBe(false)
    if (parsed.success) return
    expect(firstIssue(parsed.error, 'dataIniciacao')).toContain('futura')
  })

  it('rejeita dataElevacao anterior à dataIniciacao', () => {
    const parsed = schema.safeParse({
      ...valid,
      dataIniciacao: '2020-01-01',
      dataElevacao: '2019-12-31',
    })
    expect(parsed.success).toBe(false)
    if (parsed.success) return
    expect(firstIssue(parsed.error, 'dataElevacao')).toContain('anterior')
  })
})
