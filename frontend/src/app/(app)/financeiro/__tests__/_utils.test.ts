import type { TotalPorCategoriaItem } from '../_types'
import {
  agruparDespesasParaGrafico,
  anoAnterior,
  anoAtual,
  anoValidoOuAtual,
  CHART_CORES,
  COR_OUTRAS,
  datasetColunaValidoOuPadrao,
  datasetLinhaValidoOuPadrao,
  dataValidaOuHoje,
  formatarData,
  formatarDataHora,
  formatarDiaCurto,
  formatarIntervaloSemana,
  formatarMesCurto,
  formatarMesLabel,
  formatarPontoSerie,
  formatarValor,
  hojeISO,
  intervaloDaSemana,
  intervaloDoAno,
  intervaloDoMes,
  mesAnterior,
  mesAtual,
  mesValidoOuAtual,
  proximaSemana,
  proximoAno,
  proximoMes,
  resolverGraficosParams,
  resolverIntervaloColuna,
  resolverParametrosLinha,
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
      { categoria_id: 'id-mensalidade', categoria_nome: 'Mensalidade', total: 100 },
      { categoria_id: 'id-evento', categoria_nome: 'Evento', total: 0 },
      { categoria_id: 'id-doacao', categoria_nome: 'Doação', total: 300 },
      { categoria_id: 'id-material', categoria_nome: 'Material', total: 200 },
    ]

    expect(agruparDespesasParaGrafico(totais)).toEqual([
      { id: 'id-doacao', label: 'Doação', total: 300, cor: CHART_CORES[0] },
      { id: 'id-material', label: 'Material', total: 200, cor: CHART_CORES[1] },
      { id: 'id-mensalidade', label: 'Mensalidade', total: 100, cor: CHART_CORES[2] },
    ])
  })

  it('agrupa categorias além da 5ª em "Outras categorias"', () => {
    const totais: TotalPorCategoriaItem[] = [
      { categoria_id: 'id-mensalidade', categoria_nome: 'Mensalidade', total: 600 },
      { categoria_id: 'id-doacao', categoria_nome: 'Doação', total: 500 },
      { categoria_id: 'id-evento', categoria_nome: 'Evento', total: 400 },
      { categoria_id: 'id-material', categoria_nome: 'Material', total: 300 },
      { categoria_id: 'id-taxa', categoria_nome: 'Taxa', total: 200 },
      { categoria_id: 'id-outros', categoria_nome: 'Outros', total: 100 },
    ]

    const segmentos = agruparDespesasParaGrafico(totais)

    expect(segmentos).toHaveLength(5)
    expect(segmentos.slice(0, 4)).toEqual([
      { id: 'id-mensalidade', label: 'Mensalidade', total: 600, cor: CHART_CORES[0] },
      { id: 'id-doacao', label: 'Doação', total: 500, cor: CHART_CORES[1] },
      { id: 'id-evento', label: 'Evento', total: 400, cor: CHART_CORES[2] },
      { id: 'id-material', label: 'Material', total: 300, cor: CHART_CORES[3] },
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
      { categoria_id: 'id-mensalidade', categoria_nome: 'Mensalidade', total: 0 },
      { categoria_id: 'id-doacao', categoria_nome: 'Doação', total: 0 },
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

describe('datasetLinhaValidoOuPadrao', () => {
  it('aceita "semana", "mes" e "ano"', () => {
    expect(datasetLinhaValidoOuPadrao('semana')).toBe('semana')
    expect(datasetLinhaValidoOuPadrao('mes')).toBe('mes')
    expect(datasetLinhaValidoOuPadrao('ano')).toBe('ano')
  })

  it('retorna "semana" quando ausente ou inválido', () => {
    expect(datasetLinhaValidoOuPadrao(undefined)).toBe('semana')
    expect(datasetLinhaValidoOuPadrao('invalido')).toBe('semana')
  })
})

describe('datasetColunaValidoOuPadrao', () => {
  it('aceita "balanco" e "fluxo"', () => {
    expect(datasetColunaValidoOuPadrao('balanco')).toBe('balanco')
    expect(datasetColunaValidoOuPadrao('fluxo')).toBe('fluxo')
  })

  it('retorna "balanco" quando ausente ou inválido', () => {
    expect(datasetColunaValidoOuPadrao(undefined)).toBe('balanco')
    expect(datasetColunaValidoOuPadrao('invalido')).toBe('balanco')
  })
})

describe('dataValidaOuHoje', () => {
  it('retorna a data informada quando válida', () => {
    expect(dataValidaOuHoje('2026-06-15')).toBe('2026-06-15')
  })

  it('retorna hoje quando ausente ou em formato inválido', () => {
    expect(dataValidaOuHoje(undefined)).toBe(hojeISO())
    expect(dataValidaOuHoje('2026-13-01')).toBe(hojeISO())
    expect(dataValidaOuHoje('data-invalida')).toBe(hojeISO())
  })
})

describe('anoValidoOuAtual', () => {
  it('retorna o ano informado quando válido', () => {
    expect(anoValidoOuAtual('2025')).toBe('2025')
  })

  it('retorna o ano atual quando ausente ou em formato inválido', () => {
    expect(anoValidoOuAtual(undefined)).toBe(anoAtual())
    expect(anoValidoOuAtual('25')).toBe(anoAtual())
    expect(anoValidoOuAtual('ano-invalido')).toBe(anoAtual())
  })
})

describe('resolverGraficosParams', () => {
  it('aplica os defaults quando nenhum param é informado', () => {
    expect(resolverGraficosParams({})).toEqual({
      tab: 'rosca',
      roscaDataset: 'despesas',
      roscaMes: mesAtual(),
      linhaDataset: 'semana',
      linhaSemana: hojeISO(),
      linhaMes: mesAtual(),
      linhaAno: anoAtual(),
      colunaDataset: 'balanco',
      colunaMesInicio: mesAtual(),
      colunaMesFim: mesAtual(),
      colunaMesFluxo: mesAtual(),
    })
  })

  it('preserva valores válidos informados', () => {
    expect(
      resolverGraficosParams({
        tab: 'coluna',
        roscaDataset: 'receitas',
        roscaMes: '2025-06',
        linhaDataset: 'ano',
        linhaSemana: '2026-06-15',
        linhaMes: '2025-12',
        linhaAno: '2024',
        colunaDataset: 'fluxo',
        colunaMesInicio: '2025-01',
        colunaMesFim: '2025-06',
        colunaMesFluxo: '2025-12',
      })
    ).toEqual({
      tab: 'coluna',
      roscaDataset: 'receitas',
      roscaMes: '2025-06',
      linhaDataset: 'ano',
      linhaSemana: '2026-06-15',
      linhaMes: '2025-12',
      linhaAno: '2024',
      colunaDataset: 'fluxo',
      colunaMesInicio: '2025-01',
      colunaMesFim: '2025-06',
      colunaMesFluxo: '2025-12',
    })
  })
})

describe('resolverParametrosLinha', () => {
  it('dataset "semana": retorna granularidade DIA e rótulo do intervalo', () => {
    expect(resolverParametrosLinha('semana', { semana: '2026-06-15', mes: '', ano: '' })).toEqual({
      inicio: '2026-06-09',
      fim: '2026-06-15',
      granularidade: 'DIA',
      rotulo: '09/06 – 15/06',
    })
  })

  it('dataset "mes": retorna granularidade DIA e rótulo do mês', () => {
    expect(
      resolverParametrosLinha('mes', { semana: '', mes: `${anoAtual()}-06`, ano: '' })
    ).toEqual({
      inicio: `${anoAtual()}-06-01`,
      fim: `${anoAtual()}-06-30`,
      granularidade: 'DIA',
      rotulo: 'Junho',
    })
  })

  it('dataset "ano": retorna granularidade MES e rótulo do ano', () => {
    expect(resolverParametrosLinha('ano', { semana: '', mes: '', ano: '2026' })).toEqual({
      inicio: '2026-01-01',
      fim: '2026-12-31',
      granularidade: 'MES',
      rotulo: '2026',
    })
  })
})

describe('resolverIntervaloColuna', () => {
  it('dataset "balanco" com intervalo válido', () => {
    expect(
      resolverIntervaloColuna('balanco', {
        mesInicio: '2025-01',
        mesFim: '2025-06',
        mesFluxo: '2025-06',
      })
    ).toEqual({ intervalo: { inicio: '2025-01', fim: '2025-06' }, invalido: false })
  })

  it('dataset "balanco" com início > fim marca inválido e usa o fim como início', () => {
    expect(
      resolverIntervaloColuna('balanco', {
        mesInicio: '2025-06',
        mesFim: '2025-01',
        mesFluxo: '2025-06',
      })
    ).toEqual({ intervalo: { inicio: '2025-01', fim: '2025-01' }, invalido: true })
  })

  it('dataset "fluxo" retorna os últimos 6 meses a partir de mesFluxo', () => {
    expect(
      resolverIntervaloColuna('fluxo', {
        mesInicio: '2025-01',
        mesFim: '2025-06',
        mesFluxo: '2026-06',
      })
    ).toEqual({ intervalo: { inicio: '2026-01', fim: '2026-06' }, invalido: false })
  })
})
