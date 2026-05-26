import { z } from 'zod'

const schema = z
  .object({
    senhaAtual: z.string().min(1, 'A senha atual é obrigatória.'),
    senhaNova: z
      .string()
      .min(12, 'A nova senha deve ter no mínimo 12 caracteres.')
      .regex(/[a-zA-Z]/, 'A nova senha deve conter pelo menos uma letra.')
      .regex(/\d/, 'A nova senha deve conter pelo menos um dígito.'),
    confirmarSenhaNova: z.string().min(1, 'Confirme a nova senha.'),
  })
  .refine(data => data.senhaNova === data.confirmarSenhaNova, {
    message: 'As senhas não coincidem.',
    path: ['confirmarSenhaNova'],
  })
  .refine(data => data.senhaNova !== data.senhaAtual, {
    message: 'A nova senha deve ser diferente da senha atual.',
    path: ['senhaNova'],
  })

const valid = {
  senhaAtual: 'senhaAtual1',
  senhaNova: 'novaSenha12345',
  confirmarSenhaNova: 'novaSenha12345',
}

describe('schema alterar-senha', () => {
  it('aceita payload válido', () => {
    expect(schema.safeParse(valid).success).toBe(true)
  })

  it('rejeita senha nova com menos de 12 caracteres', () => {
    const parsed = schema.safeParse({ ...valid, senhaNova: 'Abc123', confirmarSenhaNova: 'Abc123' })
    expect(parsed.success).toBe(false)
    if (parsed.success) return
    expect(
      parsed.error.issues.some(
        i => i.path[0] === 'senhaNova' && i.message.includes('12 caracteres')
      )
    ).toBe(true)
  })

  it('rejeita senha nova sem letra', () => {
    const parsed = schema.safeParse({
      ...valid,
      senhaNova: '123456789012',
      confirmarSenhaNova: '123456789012',
    })
    expect(parsed.success).toBe(false)
    if (parsed.success) return
    expect(
      parsed.error.issues.some(i => i.path[0] === 'senhaNova' && i.message.includes('letra'))
    ).toBe(true)
  })

  it('rejeita senha nova sem dígito', () => {
    const parsed = schema.safeParse({
      ...valid,
      senhaNova: 'abcdefghijkl',
      confirmarSenhaNova: 'abcdefghijkl',
    })
    expect(parsed.success).toBe(false)
    if (parsed.success) return
    expect(
      parsed.error.issues.some(i => i.path[0] === 'senhaNova' && i.message.includes('dígito'))
    ).toBe(true)
  })

  it('rejeita quando confirmarSenhaNova é diferente de senhaNova', () => {
    const parsed = schema.safeParse({ ...valid, confirmarSenhaNova: 'outraSenha123' })
    expect(parsed.success).toBe(false)
    if (parsed.success) return
    expect(
      parsed.error.issues.some(
        i => i.path[0] === 'confirmarSenhaNova' && i.message.includes('coincidem')
      )
    ).toBe(true)
  })

  it('rejeita quando senhaNova é igual à senhaAtual', () => {
    const parsed = schema.safeParse({
      senhaAtual: 'mesmasenha12',
      senhaNova: 'mesmasenha12',
      confirmarSenhaNova: 'mesmasenha12',
    })
    expect(parsed.success).toBe(false)
    if (parsed.success) return
    expect(
      parsed.error.issues.some(i => i.path[0] === 'senhaNova' && i.message.includes('diferente'))
    ).toBe(true)
  })
})
