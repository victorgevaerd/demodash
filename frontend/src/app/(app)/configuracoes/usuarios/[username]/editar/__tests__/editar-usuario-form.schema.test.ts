import type { ZodError } from 'zod'

import { editarUsuarioSchema as schema } from '../_components/editar-usuario-form.schema'

const valid = {
  nome: 'João da Silva',
  idDeMolay: 'DM0001',
  dataNascimento: '2000-06-15',
  dataIniciacao: '2018-03-10',
  dataElevacao: null,
}

function firstIssue(error: ZodError, campo: string) {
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
