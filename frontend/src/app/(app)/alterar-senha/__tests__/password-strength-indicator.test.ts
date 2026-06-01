import { calcularForca } from '@/components/ui/password-strength-indicator'

describe('calcularForca', () => {
  it('retorna "fraca" para string vazia', () => {
    expect(calcularForca('')).toBe('fraca')
  })

  it('retorna "fraca" para senha com menos de 12 caracteres', () => {
    expect(calcularForca('Abc1234')).toBe('fraca')
  })

  it('retorna "fraca" para senha de 12+ caracteres sem dígito', () => {
    expect(calcularForca('abcdefghijkl')).toBe('fraca')
  })

  it('retorna "fraca" para senha de 12+ caracteres sem letra', () => {
    expect(calcularForca('123456789012')).toBe('fraca')
  })

  it('retorna "media" para senha que atende mínimo mas com apenas 2 categorias', () => {
    // lowercase + digit = 2 categorias
    expect(calcularForca('minhasenha12')).toBe('media')
  })

  it('retorna "forte" para senha com 3+ categorias e mínimo atendido', () => {
    // uppercase + lowercase + digit = 3 categorias
    expect(calcularForca('Abcdefgh1234')).toBe('forte')
  })

  it('retorna "forte" para senha longa com todas as categorias', () => {
    // uppercase + lowercase + digit + symbol = 4 categorias
    expect(calcularForca('MinhaSenh@Segura2025')).toBe('forte')
  })
})
