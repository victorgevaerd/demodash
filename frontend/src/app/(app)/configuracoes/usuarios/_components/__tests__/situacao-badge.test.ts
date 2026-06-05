import { resolveSituacao } from '../situacao-badge'

describe('resolveSituacao', () => {
  it('retorna "Inativo" quando bloqueado=true independente de pendente_ativacao', () => {
    expect(resolveSituacao(true, false).label).toBe('Inativo')
    expect(resolveSituacao(true, true).label).toBe('Inativo')
  })

  it('retorna "Pendente" quando pendente_ativacao=true e bloqueado=false', () => {
    expect(resolveSituacao(false, true).label).toBe('Pendente')
  })

  it('retorna "Ativo" quando ambos os flags são false', () => {
    expect(resolveSituacao(false, false).label).toBe('Ativo')
  })

  it('retorna className vermelho para Inativo', () => {
    expect(resolveSituacao(true, false).className).toContain('red')
  })

  it('retorna className amarelo para Pendente', () => {
    expect(resolveSituacao(false, true).className).toContain('yellow')
  })

  it('retorna className verde para Ativo', () => {
    expect(resolveSituacao(false, false).className).toContain('green')
  })
})
