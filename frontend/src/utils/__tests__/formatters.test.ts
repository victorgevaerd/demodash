import { aplicarMascaraMonetaria, formatarMoeda } from '../formatters'

describe('formatarMoeda', () => {
  it('formata número como moeda BRL', () => {
    expect(formatarMoeda(1234.5)).toBe('R$ 1.234,50')
  })

  it('formata zero corretamente', () => {
    expect(formatarMoeda(0)).toBe('R$ 0,00')
  })

  it('formata valores negativos', () => {
    expect(formatarMoeda(-50)).toBe('-R$ 50,00')
  })
})

describe('aplicarMascaraMonetaria', () => {
  it('preenche da direita: cada dígito digitado entra como centavo', () => {
    expect(aplicarMascaraMonetaria('1')).toBe('0.01')
    expect(aplicarMascaraMonetaria('12')).toBe('0.12')
    expect(aplicarMascaraMonetaria('123')).toBe('1.23')
    expect(aplicarMascaraMonetaria('1234')).toBe('12.34')
    expect(aplicarMascaraMonetaria('1234567')).toBe('12345.67')
  })

  it('retorna "" quando não há dígitos', () => {
    expect(aplicarMascaraMonetaria('')).toBe('')
    expect(aplicarMascaraMonetaria('R$ ')).toBe('')
  })

  it('ignora caracteres de formatação (R$, ponto, vírgula)', () => {
    expect(aplicarMascaraMonetaria('R$ 1.234,56')).toBe('1234.56')
  })

  it('descarta zeros à esquerda sem efeito', () => {
    expect(aplicarMascaraMonetaria('01')).toBe('0.01')
    expect(aplicarMascaraMonetaria('001234')).toBe('12.34')
  })

  it('"0" isolado retorna "0.00"', () => {
    expect(aplicarMascaraMonetaria('0')).toBe('0.00')
    expect(aplicarMascaraMonetaria('00')).toBe('0.00')
  })
})
