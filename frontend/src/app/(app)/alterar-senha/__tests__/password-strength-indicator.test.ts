import { calcularForca } from '@/components/ui/password-strength-indicator'

describe('calcularForca', () => {
  it('retorna "fraca" para string vazia', () => {
    expect(calcularForca('')).toBe('fraca')
  })

  it('retorna "fraca" para senha curta sem letra nem dígito', () => {
    expect(calcularForca('!!!!')).toBe('fraca')
  })

  it('retorna "fraca" para senha com menos de 8 caracteres mesmo com letra e dígito', () => {
    expect(calcularForca('Abc1')).toBe('fraca')
  })

  it('retorna "media" para senha de 8 a 11 caracteres só com letras', () => {
    expect(calcularForca('abcdefgh')).toBe('media')
  })

  it('retorna "media" para senha de 8 a 11 caracteres só com dígitos', () => {
    expect(calcularForca('12345678')).toBe('media')
  })

  it('retorna "media" para senha de 11 caracteres com letra e dígito (abaixo do mínimo forte)', () => {
    expect(calcularForca('Abcdefgh12!')).toBe('media')
  })

  it('retorna "forte" para senha de exatamente 12 caracteres com letra e dígito', () => {
    expect(calcularForca('Abcdefgh1234')).toBe('forte')
  })

  it('retorna "forte" para senha longa com letra e dígito', () => {
    expect(calcularForca('MinhaSenh@Segura2025')).toBe('forte')
  })

  it('retorna "media" para senha de 12+ caracteres sem dígito', () => {
    expect(calcularForca('abcdefghijkl')).toBe('media')
  })

  it('retorna "media" para senha de 12+ caracteres sem letra', () => {
    expect(calcularForca('123456789012')).toBe('media')
  })
})
