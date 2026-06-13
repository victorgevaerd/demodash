import { normalizarTexto } from '../texto'

describe('normalizarTexto', () => {
  it('remove acentos e converte para minúsculas', () => {
    expect(normalizarTexto('Doação')).toBe('doacao')
    expect(normalizarTexto('São Paulo')).toBe('sao paulo')
  })

  it('permite que uma busca sem acento encontre um termo acentuado', () => {
    expect(normalizarTexto('Doação').includes(normalizarTexto('cao'))).toBe(true)
  })

  it('não altera strings sem acentos', () => {
    expect(normalizarTexto('Mensalidade')).toBe('mensalidade')
  })
})
