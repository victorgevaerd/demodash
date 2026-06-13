import { formatarMoeda } from '../formatters'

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
