import { z } from 'zod'

const schema = z.object({
  email: z.email('Email inválido.'),
  nome: z.string().min(2, 'Mínimo 2 caracteres.').max(120, 'Máximo 120 caracteres.'),
  dataNascimento: z
    .string()
    .regex(/^\d{4}-\d{2}-\d{2}$/, 'Data inválida.')
    .refine(v => new Date(v) < new Date(), 'A data de nascimento deve ser no passado.'),
})

const valid = {
  email: 'joao@test.com',
  nome: 'João da Silva',
  dataNascimento: '2000-06-15',
}

describe('schema perfil-form', () => {
  it('aceita payload válido', () => {
    expect(schema.safeParse(valid).success).toBe(true)
  })

  it('rejeita email inválido', () => {
    const parsed = schema.safeParse({ ...valid, email: 'nao-e-um-email' })
    expect(parsed.success).toBe(false)
    if (parsed.success) return
    expect(parsed.error.issues.some(i => i.path[0] === 'email')).toBe(true)
  })

  it('rejeita nome com menos de 2 caracteres', () => {
    const parsed = schema.safeParse({ ...valid, nome: 'X' })
    expect(parsed.success).toBe(false)
    if (parsed.success) return
    expect(
      parsed.error.issues.some(i => i.path[0] === 'nome' && i.message.includes('2 caracteres'))
    ).toBe(true)
  })

  it('rejeita nome com mais de 120 caracteres', () => {
    const parsed = schema.safeParse({ ...valid, nome: 'A'.repeat(121) })
    expect(parsed.success).toBe(false)
    if (parsed.success) return
    expect(
      parsed.error.issues.some(i => i.path[0] === 'nome' && i.message.includes('120 caracteres'))
    ).toBe(true)
  })

  it('rejeita dataNascimento fora do formato yyyy-MM-dd', () => {
    const parsed = schema.safeParse({ ...valid, dataNascimento: '15/06/2000' })
    expect(parsed.success).toBe(false)
    if (parsed.success) return
    expect(
      parsed.error.issues.some(
        i => i.path[0] === 'dataNascimento' && i.message.includes('Data inválida')
      )
    ).toBe(true)
  })

  it('rejeita dataNascimento no futuro', () => {
    const futuro = new Date()
    futuro.setFullYear(futuro.getFullYear() + 1)
    const yyyy = futuro.getFullYear()
    const mm = String(futuro.getMonth() + 1).padStart(2, '0')
    const dd = String(futuro.getDate()).padStart(2, '0')
    const parsed = schema.safeParse({ ...valid, dataNascimento: `${yyyy}-${mm}-${dd}` })
    expect(parsed.success).toBe(false)
    if (parsed.success) return
    expect(
      parsed.error.issues.some(
        i => i.path[0] === 'dataNascimento' && i.message.includes('passado')
      )
    ).toBe(true)
  })
})
