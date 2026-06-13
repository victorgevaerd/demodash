import type { BarraSemana } from '../calendario-datas'
import {
  adicionarDias,
  agruparPorDia,
  CABECALHO_SEMANA,
  calcularBarrasSemana,
  chaveDiaLocal,
  diasNoMes,
  ehMultiDia,
  eventosNoDia,
  formatarDataLocal,
  mesAnterior,
  mesDaChave,
  nomeMes,
  offsetPrimeiroDia,
  primeiroDiaDoMes,
  proximoMes,
  rotuloDiaCompleto,
  ultimoDiaDoMes,
} from '../calendario-datas'

/** Extrai barra do mapa e lança se ausente — evita non-null assertion. */
function getBarra(barras: Map<string, BarraSemana>, id: string): BarraSemana {
  const barra = barras.get(id)
  if (!barra) throw new Error(`barra '${id}' não encontrada no mapa`)
  return barra
}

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

describe('ehMultiDia', () => {
  it('retorna false quando data_fim é null', () => {
    expect(ehMultiDia({ data_inicio: '2026-06-15T10:00:00Z', data_fim: null })).toBe(false)
  })

  it('retorna false quando data_fim cai no mesmo dia que data_inicio', () => {
    expect(
      ehMultiDia({ data_inicio: '2026-06-15T10:00:00Z', data_fim: '2026-06-15T22:00:00Z' })
    ).toBe(false)
  })

  it('retorna true quando data_fim cai em dia diferente de data_inicio', () => {
    expect(
      ehMultiDia({ data_inicio: '2026-06-15T10:00:00Z', data_fim: '2026-06-17T10:00:00Z' })
    ).toBe(true)
  })
})

describe('calcularBarrasSemana', () => {
  // Semana: Dom 14 a Sáb 20 de junho de 2026
  const semana = [
    '2026-06-14',
    '2026-06-15',
    '2026-06-16',
    '2026-06-17',
    '2026-06-18',
    '2026-06-19',
    '2026-06-20',
  ]

  it('posiciona evento que começa e termina na semana', () => {
    const evento = {
      id: 'e1',
      data_inicio: '2026-06-15T10:00:00Z',
      data_fim: '2026-06-17T18:00:00Z',
    }
    const chaveInicio = chaveDiaLocal(evento.data_inicio) // ex.: '2026-06-15'
    const chaveFim = chaveDiaLocal(evento.data_fim) // ex.: '2026-06-17'
    const barras = calcularBarrasSemana(semana, [{ ...evento, data_fim: evento.data_fim }])
    const barra = getBarra(barras, 'e1')
    expect(barra.comecaNaSemana).toBe(true)
    expect(barra.terminaNaSemana).toBe(true)
    expect(barra.colInicio).toBe(semana.indexOf(chaveInicio))
    expect(barra.colFim).toBe(semana.indexOf(chaveFim))
    expect(barra.lane).toBe(0)
  })

  it('evento que começa antes da semana tem comecaNaSemana=false e colInicio=0', () => {
    const evento = {
      id: 'e2',
      data_inicio: '2026-06-10T10:00:00Z',
      data_fim: '2026-06-16T10:00:00Z',
    }
    const barras = calcularBarrasSemana(semana, [{ ...evento, data_fim: evento.data_fim }])
    const barra = getBarra(barras, 'e2')
    expect(barra.comecaNaSemana).toBe(false)
    expect(barra.colInicio).toBe(0)
  })

  it('evento que termina depois da semana tem terminaNaSemana=false e colFim=6', () => {
    const evento = {
      id: 'e3',
      data_inicio: '2026-06-18T10:00:00Z',
      data_fim: '2026-06-25T10:00:00Z',
    }
    const barras = calcularBarrasSemana(semana, [{ ...evento, data_fim: evento.data_fim }])
    const barra = getBarra(barras, 'e3')
    expect(barra.terminaNaSemana).toBe(false)
    expect(barra.colFim).toBe(6)
  })

  it('dois eventos sobrepostos vão para lanes distintas', () => {
    const e1 = { id: 'e1', data_inicio: '2026-06-14T10:00:00Z', data_fim: '2026-06-16T10:00:00Z' }
    const e2 = { id: 'e2', data_inicio: '2026-06-15T10:00:00Z', data_fim: '2026-06-17T10:00:00Z' }
    const barras = calcularBarrasSemana(semana, [
      { ...e1, data_fim: e1.data_fim },
      { ...e2, data_fim: e2.data_fim },
    ])
    expect(getBarra(barras, 'e1').lane).not.toBe(getBarra(barras, 'e2').lane)
  })

  it('retorna mapa vazio quando nenhum evento sobrepõe a semana', () => {
    const evento = {
      id: 'e4',
      data_inicio: '2026-06-01T10:00:00Z',
      data_fim: '2026-06-03T10:00:00Z',
    }
    const barras = calcularBarrasSemana(semana, [{ ...evento, data_fim: evento.data_fim }])
    expect(barras.size).toBe(0)
  })
})

describe('adicionarDias', () => {
  it('avança um dia dentro do mesmo mês', () => {
    expect(adicionarDias('2026-06-15', 1)).toBe('2026-06-16')
  })

  it('recua um dia dentro do mesmo mês', () => {
    expect(adicionarDias('2026-06-15', -1)).toBe('2026-06-14')
  })

  it('avança na virada de mês', () => {
    expect(adicionarDias('2026-06-30', 1)).toBe('2026-07-01')
  })

  it('recua na virada de mês', () => {
    expect(adicionarDias('2026-07-01', -1)).toBe('2026-06-30')
  })

  it('avança na virada de ano', () => {
    expect(adicionarDias('2026-12-31', 1)).toBe('2027-01-01')
  })

  it('recua na virada de ano', () => {
    expect(adicionarDias('2027-01-01', -1)).toBe('2026-12-31')
  })

  it('avança vários dias cruzando mês', () => {
    expect(adicionarDias('2026-06-28', 5)).toBe('2026-07-03')
  })
})

describe('mesDaChave', () => {
  it('extrai ano e mês (0-11) de uma chave', () => {
    expect(mesDaChave('2026-06-15')).toEqual({ ano: 2026, mes: 5 })
  })

  it('extrai janeiro (mes=0)', () => {
    expect(mesDaChave('2026-01-01')).toEqual({ ano: 2026, mes: 0 })
  })

  it('extrai dezembro (mes=11)', () => {
    expect(mesDaChave('2026-12-31')).toEqual({ ano: 2026, mes: 11 })
  })
})

describe('rotuloDiaCompleto', () => {
  it('retorna rótulo em pt-BR com dia da semana, dia e mês', () => {
    const rotulo = rotuloDiaCompleto('2026-06-12')
    // Sexta-feira, 12 de junho
    expect(rotulo).toMatch(/junho/i)
    expect(rotulo).toMatch(/12/)
  })

  it('inclui o dia da semana', () => {
    // 2026-06-12 = sexta-feira
    const rotulo = rotuloDiaCompleto('2026-06-12')
    expect(rotulo).toMatch(/sexta/i)
  })
})

describe('eventosNoDia', () => {
  const eventos = [
    // Evento de dia único em 2026-06-15
    { id: 'a', data_inicio: '2026-06-15T10:00:00Z', data_fim: null },
    // Evento de dia único em 2026-06-16
    { id: 'b', data_inicio: '2026-06-16T10:00:00Z', data_fim: null },
    // Evento multi-dia: 14 ao 17
    { id: 'c', data_inicio: '2026-06-14T10:00:00Z', data_fim: '2026-06-17T10:00:00Z' },
    // Evento de outro mês
    { id: 'd', data_inicio: '2026-07-01T10:00:00Z', data_fim: null },
  ]

  const dia15 = chaveDiaLocal('2026-06-15T10:00:00Z')
  const dia16 = chaveDiaLocal('2026-06-16T10:00:00Z')

  it('retorna evento de dia único no dia exato', () => {
    const resultado = eventosNoDia(eventos, dia15)
    const ids = resultado.map(e => e.id)
    expect(ids).toContain('a')
  })

  it('retorna evento multi-dia que cobre o dia', () => {
    const resultado = eventosNoDia(eventos, dia15)
    const ids = resultado.map(e => e.id)
    expect(ids).toContain('c')
  })

  it('não retorna evento de outro dia', () => {
    const resultado = eventosNoDia(eventos, dia15)
    const ids = resultado.map(e => e.id)
    expect(ids).not.toContain('b')
    expect(ids).not.toContain('d')
  })

  it('retorna evento multi-dia no dia de início', () => {
    const diaInicio = chaveDiaLocal('2026-06-14T10:00:00Z')
    const resultado = eventosNoDia(eventos, diaInicio)
    const ids = resultado.map(e => e.id)
    expect(ids).toContain('c')
  })

  it('retorna evento multi-dia no dia de término', () => {
    const diaFim = chaveDiaLocal('2026-06-17T10:00:00Z')
    const resultado = eventosNoDia(eventos, diaFim)
    const ids = resultado.map(e => e.id)
    expect(ids).toContain('c')
  })

  it('não retorna evento multi-dia fora do intervalo', () => {
    const diaFora = chaveDiaLocal('2026-06-18T10:00:00Z')
    const resultado = eventosNoDia(eventos, diaFora)
    const ids = resultado.map(e => e.id)
    expect(ids).not.toContain('c')
  })

  it('retorna lista vazia quando não há eventos no dia', () => {
    const diaVazio = '2026-06-20'
    expect(eventosNoDia(eventos, diaVazio)).toHaveLength(0)
  })

  it('retorna lista vazia para input vazio', () => {
    expect(eventosNoDia([], dia16)).toHaveLength(0)
  })
})
