import type { TotalPorCategoriaItem } from '../_types'
import {
  agruparDespesasParaGrafico,
  anoAnterior,
  CHART_CORES,
  COR_OUTRAS,
  formatarData,
  formatarDataHora,
  formatarDiaCurto,
  formatarIntervaloSemana,
  formatarMesCurto,
  formatarMesLabel,
  formatarPontoSerie,
  formatarValor,
  intervaloDaSemana,
  intervaloDoAno,
  intervaloDoMes,
  mesAnterior,
  mesAtual,
  mesValidoOuAtual,
  proximaSemana,
  proximoAno,
  proximoMes,
  semanaAnterior,
  ultimosMeses,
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

describe('formatarDataHora', () => {
  it('formata um timestamp ISO como data e hora pt-BR', () => {
    expect(formatarDataHora('2026-06-10T14:32:00Z')).toBe(
      new Date('2026-06-10T14:32:00Z').toLocaleString('pt-BR', {
        dateStyle: 'short',
        timeStyle: 'short',
      })
    )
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

describe('agruparDespesasParaGrafico', () => {
  it('retorna todas as categorias com total > 0 ordenadas e coloridas quando há até 5', () => {
    const totais: TotalPorCategoriaItem[] = [
      { categoria: 'MENSALIDADE', total: 100 },
      { categoria: 'EVENTO', total: 0 },
      { categoria: 'DOACAO', total: 300 },
      { categoria: 'MATERIAL', total: 200 },
    ]

    expect(agruparDespesasParaGrafico(totais)).toEqual([
      { id: 'DOACAO', label: 'Doação', total: 300, cor: CHART_CORES[0] },
      { id: 'MATERIAL', label: 'Material', total: 200, cor: CHART_CORES[1] },
      { id: 'MENSALIDADE', label: 'Mensalidade', total: 100, cor: CHART_CORES[2] },
    ])
  })

  it('agrupa categorias além da 5ª em "Outras categorias"', () => {
    const totais: TotalPorCategoriaItem[] = [
      { categoria: 'MENSALIDADE', total: 600 },
      { categoria: 'DOACAO', total: 500 },
      { categoria: 'EVENTO', total: 400 },
      { categoria: 'MATERIAL', total: 300 },
      { categoria: 'TAXA', total: 200 },
      { categoria: 'OUTROS', total: 100 },
    ]

    const segmentos = agruparDespesasParaGrafico(totais)

    expect(segmentos).toHaveLength(5)
    expect(segmentos.slice(0, 4)).toEqual([
      { id: 'MENSALIDADE', label: 'Mensalidade', total: 600, cor: CHART_CORES[0] },
      { id: 'DOACAO', label: 'Doação', total: 500, cor: CHART_CORES[1] },
      { id: 'EVENTO', label: 'Evento', total: 400, cor: CHART_CORES[2] },
      { id: 'MATERIAL', label: 'Material', total: 300, cor: CHART_CORES[3] },
    ])
    expect(segmentos[4]).toEqual({
      id: 'OUTRAS',
      label: 'Outras categorias',
      total: 300,
      cor: COR_OUTRAS,
    })
  })

  it('retorna lista vazia quando não há despesas', () => {
    const totais: TotalPorCategoriaItem[] = [
      { categoria: 'MENSALIDADE', total: 0 },
      { categoria: 'DOACAO', total: 0 },
    ]

    expect(agruparDespesasParaGrafico(totais)).toEqual([])
  })
})

describe('formatarMesCurto', () => {
  it('formata "YYYY-MM" como mês abreviado pt-BR sem ponto', () => {
    expect(formatarMesCurto('2026-06')).toBe('jun/26')
  })

  it('formata janeiro corretamente', () => {
    expect(formatarMesCurto('2025-01')).toBe('jan/25')
  })
})

describe('ultimosMeses', () => {
  it('retorna o intervalo dos últimos N meses, incluindo o mês informado', () => {
    expect(ultimosMeses('2026-06', 6)).toEqual({ inicio: '2026-01', fim: '2026-06' })
  })

  it('atravessa a virada de ano', () => {
    expect(ultimosMeses('2026-02', 6)).toEqual({ inicio: '2025-09', fim: '2026-02' })
  })

  it('com quantidade 1 retorna o próprio mês como início e fim', () => {
    expect(ultimosMeses('2026-06', 1)).toEqual({ inicio: '2026-06', fim: '2026-06' })
  })
})

describe('intervaloDaSemana', () => {
  it('retorna os 7 dias terminando na âncora, inclusive', () => {
    expect(intervaloDaSemana('2026-06-15')).toEqual({ inicio: '2026-06-09', fim: '2026-06-15' })
  })

  it('atravessa a virada de mês', () => {
    expect(intervaloDaSemana('2026-07-02')).toEqual({ inicio: '2026-06-26', fim: '2026-07-02' })
  })
})

describe('semanaAnterior e proximaSemana', () => {
  it('recua e avança 7 dias', () => {
    expect(semanaAnterior('2026-06-15')).toBe('2026-06-08')
    expect(proximaSemana('2026-06-15')).toBe('2026-06-22')
  })

  it('atravessam virada de ano', () => {
    expect(semanaAnterior('2026-01-03')).toBe('2025-12-27')
    expect(proximaSemana('2025-12-27')).toBe('2026-01-03')
  })
})

describe('intervaloDoAno', () => {
  it('retorna o primeiro e o último dia do ano informado', () => {
    expect(intervaloDoAno('2026')).toEqual({ inicio: '2026-01-01', fim: '2026-12-31' })
  })
})

describe('anoAnterior e proximoAno', () => {
  it('recua e avança um ano', () => {
    expect(anoAnterior('2026')).toBe('2025')
    expect(proximoAno('2026')).toBe('2027')
  })
})

describe('formatarDiaCurto', () => {
  it('formata "YYYY-MM-DD" como "dd/MM"', () => {
    expect(formatarDiaCurto('2026-06-15')).toBe('15/06')
  })
})

describe('formatarIntervaloSemana', () => {
  it('formata o intervalo como "dd/MM – dd/MM"', () => {
    expect(formatarIntervaloSemana('2026-06-09', '2026-06-15')).toBe('09/06 – 15/06')
  })
})

describe('formatarPontoSerie', () => {
  it('formata um ponto diário como "dd/MM"', () => {
    expect(formatarPontoSerie('2026-06-15', 'DIA')).toBe('15/06')
  })

  it('formata um ponto mensal como mês/ano abreviados', () => {
    expect(formatarPontoSerie('2026-06-01', 'MES')).toBe('jun/26')
  })
})
