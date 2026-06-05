import {
  agruparPorDia,
  CABECALHO_SEMANA,
  chaveDiaLocal,
  diasNoMes,
  formatarDataLocal,
  mesAnterior,
  nomeMes,
  offsetPrimeiroDia,
  primeiroDiaDoMes,
  proximoMes,
  ultimoDiaDoMes,
} from '../calendario-datas'

describe('diasNoMes', () => {
  it('retorna 31 para janeiro', () => {
    expect(diasNoMes(2026, 0)).toBe(31)
  })
  it('retorna 28 para fevereiro de 2025 (não bissexto)', () => {
    expect(diasNoMes(2025, 1)).toBe(28)
  })
  it('retorna 29 para fevereiro de 2024 (bissexto)', () => {
    expect(diasNoMes(2024, 1)).toBe(29)
  })
  it('retorna 30 para junho', () => {
    expect(diasNoMes(2026, 5)).toBe(30)
  })
  it('retorna 31 para dezembro', () => {
    expect(diasNoMes(2026, 11)).toBe(31)
  })
})

describe('offsetPrimeiroDia', () => {
  // 2026-01-01 = quinta-feira (4)
  it('2026-01-01 é quinta (offset 4)', () => {
    expect(offsetPrimeiroDia(2026, 0)).toBe(4)
  })
  // 2026-02-01 = domingo (0)
  it('2026-02-01 é domingo (offset 0)', () => {
    expect(offsetPrimeiroDia(2026, 1)).toBe(0)
  })
  // 2026-08-01 = sábado (6)
  it('2026-08-01 é sábado (offset 6)', () => {
    expect(offsetPrimeiroDia(2026, 7)).toBe(6)
  })
})

describe('primeiroDiaDoMes / ultimoDiaDoMes', () => {
  it('primeiro dia de junho de 2026', () => {
    expect(primeiroDiaDoMes(2026, 5)).toBe('2026-06-01')
  })
  it('último dia de junho de 2026', () => {
    expect(ultimoDiaDoMes(2026, 5)).toBe('2026-06-30')
  })
  it('último dia de fevereiro de 2024 (bissexto)', () => {
    expect(ultimoDiaDoMes(2024, 1)).toBe('2024-02-29')
  })
  it('último dia de dezembro', () => {
    expect(ultimoDiaDoMes(2026, 11)).toBe('2026-12-31')
  })
})

describe('formatarDataLocal', () => {
  it('formata corretamente', () => {
    expect(formatarDataLocal(new Date(2026, 5, 15))).toBe('2026-06-15')
  })
  it('padeia mês e dia com zero', () => {
    expect(formatarDataLocal(new Date(2026, 0, 5))).toBe('2026-01-05')
  })
})

describe('proximoMes / mesAnterior', () => {
  it('avança de dezembro para janeiro do ano seguinte', () => {
    expect(proximoMes(2026, 11)).toEqual({ ano: 2027, mes: 0 })
  })
  it('avança normalmente dentro do ano', () => {
    expect(proximoMes(2026, 5)).toEqual({ ano: 2026, mes: 6 })
  })
  it('recua de janeiro para dezembro do ano anterior', () => {
    expect(mesAnterior(2026, 0)).toEqual({ ano: 2025, mes: 11 })
  })
  it('recua normalmente dentro do ano', () => {
    expect(mesAnterior(2026, 6)).toEqual({ ano: 2026, mes: 5 })
  })
})

describe('nomeMes', () => {
  it('retorna nome em pt-BR', () => {
    expect(nomeMes(2026, 5)).toMatch(/junho/i)
    expect(nomeMes(2026, 11)).toMatch(/dezembro/i)
  })
})

describe('CABECALHO_SEMANA', () => {
  it('tem 7 entradas começando em Dom', () => {
    expect(CABECALHO_SEMANA).toHaveLength(7)
    expect(CABECALHO_SEMANA[0]).toBe('Dom')
    expect(CABECALHO_SEMANA[6]).toBe('Sáb')
  })
})

describe('agruparPorDia', () => {
  it('agrupa eventos pela chave de dia local', () => {
    const eventos = [
      { id: '1', data_inicio: '2026-06-15T10:00:00Z' },
      { id: '2', data_inicio: '2026-06-15T18:00:00Z' },
      { id: '3', data_inicio: '2026-06-16T10:00:00Z' },
    ]
    const mapa = agruparPorDia(eventos)
    const chave15 = chaveDiaLocal('2026-06-15T10:00:00Z')
    const chave16 = chaveDiaLocal('2026-06-16T10:00:00Z')
    expect(mapa.get(chave15)).toHaveLength(2)
    expect(mapa.get(chave16)).toHaveLength(1)
  })

  it('retorna mapa vazio para lista vazia', () => {
    expect(agruparPorDia([])).toEqual(new Map())
  })
})
