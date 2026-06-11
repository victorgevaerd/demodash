import {
  formatarData,
  formatarMesLabel,
  formatarValor,
  intervaloDoMes,
  mesAnterior,
  mesAtual,
  mesValidoOuAtual,
  proximoMes,
} from '../_utils'

describe('formatarValor', () => {
  it('formata número como moeda BRL', () => {
    expect(formatarValor(1234.5)).toBe('R$ 1.234,50')
  })

  it('formata zero corretamente', () => {
    expect(formatarValor(0)).toBe('R$ 0,00')
  })
})

describe('formatarData', () => {
  it('formata "YYYY-MM-DD" como data pt-BR', () => {
    expect(formatarData('2026-06-10')).toBe('10/06/2026')
  })
})

describe('mesAtual', () => {
  it('retorna o mês atual no formato YYYY-MM', () => {
    const agora = new Date()
    const esperado = `${String(agora.getFullYear())}-${String(agora.getMonth() + 1).padStart(2, '0')}`
    expect(mesAtual()).toBe(esperado)
  })
})

describe('mesValidoOuAtual', () => {
  it('retorna o mês informado quando válido', () => {
    expect(mesValidoOuAtual('2025-06')).toBe('2025-06')
  })

  it('retorna o mês atual quando ausente', () => {
    expect(mesValidoOuAtual(undefined)).toBe(mesAtual())
  })

  it('retorna o mês atual quando formato inválido', () => {
    expect(mesValidoOuAtual('2025-13')).toBe(mesAtual())
    expect(mesValidoOuAtual('mes-invalido')).toBe(mesAtual())
  })
})

describe('intervaloDoMes', () => {
  it('retorna o primeiro e o último dia de um mês de 30 dias', () => {
    expect(intervaloDoMes('2025-06')).toEqual({ inicio: '2025-06-01', fim: '2025-06-30' })
  })

  it('retorna o primeiro e o último dia de um mês de 31 dias', () => {
    expect(intervaloDoMes('2025-01')).toEqual({ inicio: '2025-01-01', fim: '2025-01-31' })
  })

  it('considera ano bissexto em fevereiro', () => {
    expect(intervaloDoMes('2024-02')).toEqual({ inicio: '2024-02-01', fim: '2024-02-29' })
  })
})

describe('formatarMesLabel', () => {
  it('mostra apenas o nome do mês capitalizado para o ano atual', () => {
    const anoAtual = new Date().getFullYear()
    expect(formatarMesLabel(`${String(anoAtual)}-06`)).toBe('Junho')
  })

  it('mostra o mês abreviado e o ano para anos diferentes do atual', () => {
    const anoAnterior = new Date().getFullYear() - 1
    expect(formatarMesLabel(`${String(anoAnterior)}-06`)).toBe(`jun. ${String(anoAnterior)}`)
  })
})

describe('proximoMes', () => {
  it('avança um mês dentro do mesmo ano', () => {
    expect(proximoMes('2025-06')).toBe('2025-07')
  })

  it('avança de dezembro para janeiro do ano seguinte', () => {
    expect(proximoMes('2025-12')).toBe('2026-01')
  })
})

describe('mesAnterior', () => {
  it('recua um mês dentro do mesmo ano', () => {
    expect(mesAnterior('2025-06')).toBe('2025-05')
  })

  it('recua de janeiro para dezembro do ano anterior', () => {
    expect(mesAnterior('2025-01')).toBe('2024-12')
  })
})
